package com.example.cookbook.persistence.constants;

public class PersistenceExceptionStrings {
    private PersistenceExceptionStrings() {
        // Constants class
    }

    // Recipe
    public static final String RECIPE_NOT_FOUND         = "Recipe not found.";
    public static final String RECIPE_NOT_FOUND_ID      = "Recipe not found with ID: %d";

    public static final String INVALID_RECIPE_ID        = "Invalid recipe ID.";
    public static final String NULL_RECIPE              = "Recipe cannot be null.";
    public static final String DATABASE_ERROR           = "An error occurred while accessing the database.";

    // RecipeTag
    public static final String TAG_NOT_FOUND            = "Tag not found.";
    public static final String TAG_NOT_FOUND_ID         = "Tag not found with ID: %d";
    public static final String TAG_NOT_FOUND_NAME       = "Tag not found with name: %s";
    public static final String INVALID_TAG_ID           = "Invalid tag ID.";
    public static final String NULL_TAG                 = "Tag cannot be null.";
    public static final String DUPLICATE_TAG_NAME       = "A tag with this name already exists.";
}
