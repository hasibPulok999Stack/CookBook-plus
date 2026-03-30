package com.example.cookbook.business.services;

import com.example.cookbook.business.constants.BusinessExceptionStrings;
import com.example.cookbook.business.validation.BaseValidator;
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
        BaseValidator.validateId(id);
        return recipeTagDataAccess.getTagById(id);
    }

    /**
     * Finds a tag by its name.
     * Delegates to the persistence layer for an efficient DB lookup.
     *
     * @param name The name to search for.
     * @return The found RecipeTag.
     * @throws RecipeTagNotFoundException if no tag with that name exists.
     */
    public RecipeTag getTagByName(String name) {
        // Basic business validation before hitting the DB
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(BusinessExceptionStrings.TAG_NAME_INVALID_FORMAT);
        }

        // Delegate to the SQLite persistence implementation you just shared
        return recipeTagDataAccess.getTagByName(name);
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
        BaseValidator.validateId(id);
        RecipeTag existing = recipeTagDataAccess.getTagById(id);
        return recipeTagDataAccess.deleteTag(existing);
    }
}
