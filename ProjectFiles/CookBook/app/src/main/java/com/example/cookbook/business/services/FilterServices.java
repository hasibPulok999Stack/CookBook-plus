package com.example.cookbook.business.services;

import com.example.cookbook.business.constants.BusinessExceptionStrings;
import com.example.cookbook.business.validation.FilterValidator;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;
import com.example.cookbook.persistence.interfaces.RecipeTagDataAccess;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles filtering recipes by tags.
 * Coordinates between RecipeDataAccess and RecipeTagDataAccess
 * to validate tags exist before filtering.
 */
public class FilterServices {

    private final RecipeDataAccess    recipeDataAccess;
    private final RecipeTagDataAccess recipeTagDataAccess;

    public FilterServices(RecipeDataAccess recipeDataAccess,
                          RecipeTagDataAccess recipeTagDataAccess) {
        if (recipeDataAccess == null || recipeTagDataAccess == null) {
            throw new IllegalArgumentException(BusinessExceptionStrings.NULL_DATA_ACCESS);
        }
        this.recipeDataAccess    = recipeDataAccess;
        this.recipeTagDataAccess = recipeTagDataAccess;
    }

    /**
     * Returns all recipes that match ALL  the given tag IDs.
     * Validates each tag ID exists before querying recipes.
     *
     * @param tagIds list of tag IDs to filter by; must not be null
     * @return list of matching recipes, or all recipes if tagIds is empty
     */
    public List<Recipe> getRecipesByTagIds(List<Integer> tagIds) {
        // 1. Step 1: Validate the "Shape" and "Rules" of the request
        FilterValidator.validateFilterIds(tagIds);

        // 2. Step 2: Handle the empty case immediately (Fail-fast)
        if (tagIds.isEmpty()) {
            return recipeDataAccess.getAllRecipes();
        }

        // 3. Step 3: Check Referential Integrity (The "Deep" DB check)
        List<RecipeTag> tags = new ArrayList<>();
        for (int tagId : tagIds) {
            // This will throw RecipeTagNotFoundException if a "phantom" ID is passed
            RecipeTag tag = recipeTagDataAccess.getTagById(tagId);
            tags.add(tag);
        }

        // 4. Step 4: Execute the coordinated query
        return recipeDataAccess.getRecipesByTags(tags);
    }

    /**
     * Returns all recipes that match ALL  the given tags directly.
     *
     * @param tags list of RecipeTag objects; must not be null
     * @return list of matching recipes, or all recipes if tags is empty
     */
    public List<Recipe> getRecipesByTags(List<RecipeTag> tags) {
        if (tags == null) {
            throw new IllegalArgumentException(BusinessExceptionStrings.NULL_TAG_LIST);
        }

        if (tags.isEmpty()) {
            return recipeDataAccess.getAllRecipes();
        }

        for (RecipeTag tag : tags) {
            if (tag == null) {
                throw new IllegalArgumentException(BusinessExceptionStrings.NULL_TAG);
            }
        }

        return recipeDataAccess.getRecipesByTags(tags);
    }
}
