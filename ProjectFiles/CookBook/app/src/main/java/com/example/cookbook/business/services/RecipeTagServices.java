package com.example.cookbook.business.services;

import com.example.cookbook.business.constants.BusinessExceptionStrings;
import com.example.cookbook.business.validation.BaseValidator;
import com.example.cookbook.business.validation.RecipeTagValidator;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;
import com.example.cookbook.persistence.interfaces.RecipeTagDataAccess;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles all business logic for recipe tag management.
 */
public class RecipeTagServices {

    private final RecipeDataAccess recipeDataAccess;
    private final RecipeTagDataAccess recipeTagDataAccess;

    public RecipeTagServices(RecipeDataAccess recipeDataAccess, RecipeTagDataAccess recipeTagDataAccess) {
        if (recipeDataAccess == null || recipeTagDataAccess == null) {
            throw new IllegalArgumentException(BusinessExceptionStrings.NULL_DATA_ACCESS);
        }
        this.recipeDataAccess = recipeDataAccess;
        this.recipeTagDataAccess = recipeTagDataAccess;
    }

    /**
     * Returns all available tags.
     */
    public List<RecipeTag> getAllTags() {
        return recipeTagDataAccess.getAllTags();
    }

    public List<RecipeTag> getTagsByIds(List<Integer> ids) {
        List<RecipeTag> tags = new ArrayList<>();
        if (ids != null) {
            for (Integer id : ids) {
                RecipeTag tag = getTagById(id);
                if (tag != null) tags.add(tag);
            }
        }
        return tags;
    }

    /**
     * Returns a tag by its ID.
     *
     * @param id must be > 0
     */
    public RecipeTag getTagById(int id) {
        BaseValidator.validateId(id);
        return recipeTagDataAccess.getTagById(id);
    }
    /**
     * Maps a list of tag names to their corresponding database IDs.
     * * @param names The list of tag names from the UI
     * @return A list of unique IDs matching those names
     */
    public List<Integer> getIdsFromNames(List<String> names) {
        List<Integer> selectedIds = new ArrayList<>();

        // 1. Return early if input is empty to save a database call
        if (names == null || names.isEmpty()) {
            return selectedIds;
        }

        // 2. Fetch all tags (your existing method)
        List<RecipeTag> allTags = getAllTags();

        // 3. Match names to IDs (Case-Insensitive for robustness)
        if (allTags != null) {
            for (RecipeTag tag : allTags) {
                for (String searchName : names) {
                    if (tag.getTagName().equalsIgnoreCase(searchName.trim())) {
                        selectedIds.add(tag.getTagId());
                        break; // Found the match for this specific tag, move to next
                    }
                }
            }
        }

        return selectedIds;
    }

    /**
     * Creates a new tag.
     * Validates:
     * - name is not blank, not too long, contains at least one letter
     * - no duplicate name exists (case-insensitive)
     * - system has not reached the max tag limit (50)
     *
     * @param name tag name
     * @return the created tag with its assigned ID
     */
    public RecipeTag createTag(String name) {
        List<RecipeTag> allTags = recipeTagDataAccess.getAllTags();
        RecipeTagValidator.validateTagName(name);
        RecipeTagValidator.validateNoDuplicate(name, allTags);
        RecipeTagValidator.validateSystemTagLimit(allTags);
        return recipeTagDataAccess.addTag(new RecipeTag(0, name.trim()));
    }

    /**
     * Deletes a tag by ID.
     * If the tag is used in any recipe, removes it from all recipes automatically.
     *
     * @param id must be > 0
     * @return the deleted tag
     */
    public RecipeTag deleteTag(int id) {
        RecipeTag existing = recipeTagDataAccess.getTagById(id);

        List<Recipe> allRecipes = recipeDataAccess.getAllRecipes();
        for (Recipe recipe : allRecipes) {
            List<RecipeTag> tags = recipe.getRecipeTags();
            if (tags.remove(existing)) {
                // Re-create the recipe with the updated tag list
                Recipe updated = new Recipe(
                        recipe.getId(),
                        recipe.getName(),
                        recipe.getIngredients(),
                        recipe.getInstructions(),
                        recipe.getCookingTime(),
                        recipe.getServings(),
                        tags,
                        recipe.isFavorite()
                );
                recipeDataAccess.updateRecipe(updated);
            }
        }
        return recipeTagDataAccess.deleteTag(existing);
    }
}
