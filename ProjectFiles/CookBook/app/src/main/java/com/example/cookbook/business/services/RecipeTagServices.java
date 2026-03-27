package com.example.cookbook.business.services;

import com.example.cookbook.business.constants.BusinessExceptionStrings;
import com.example.cookbook.business.validation.RecipeTagValidator;
import com.example.cookbook.business.validation.RecipeValidator;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.persistence.interfaces.RecipeTagDataAccess;

import java.util.List;

/**
 * Handles all business logic for recipe tag management.
 */
public class RecipeTagServices {

    private final RecipeTagDataAccess recipeTagDataAccess;

    public RecipeTagServices(RecipeTagDataAccess recipeTagDataAccess) {
        if (recipeTagDataAccess == null) {
            throw new IllegalArgumentException(BusinessExceptionStrings.NULL_DATA_ACCESS);
        }
        this.recipeTagDataAccess = recipeTagDataAccess;
    }

    /**
     * Returns all available tags.
     */
    public List<RecipeTag> getAllTags() {
        return recipeTagDataAccess.getAllTags();
    }

    /**
     * Returns a tag by its ID.
     *
     * @param id must be > 0
     */
    public RecipeTag getTagById(int id) {
        RecipeValidator.validateId(id);
        return recipeTagDataAccess.getTagById(id);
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
     * In the real DB, ON DELETE CASCADE removes it from all recipes automatically.
     * In the stub, the caller is responsible for removing it from affected recipes.
     *
     * @param id must be > 0
     * @return the deleted tag
     */
    public RecipeTag deleteTag(int id) {
        RecipeValidator.validateId(id);
        RecipeTag existing = recipeTagDataAccess.getTagById(id);
        return recipeTagDataAccess.deleteTag(existing);
    }
}
