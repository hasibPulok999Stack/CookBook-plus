package com.example.cookbook.business.constants;

public class BusinessExceptionStrings {
    private BusinessExceptionStrings() {
        // Constants class
    }

    // General
    public static final String NULL_DATA_ACCESS             = "Data access object cannot be null.";
    public static final String NULL_RECIPE                  = "Recipe cannot be null.";
    public static final String INVALID_ID                   = "ID must be greater than 0.";

    // Recipe
    public static final String EMPTY_NAME                   = "Recipe name cannot be empty.";
    public static final String DUPLICATE_RECIPE_NAME        = "A recipe with this name already exists.";
    public static final String RECIPE_LIMIT_REACHED         = "You have reached the maximum capacity of 500 recipes." ;
    public static final String INVALID_INTEGER_FORMAT = "%s must be a valid number.";
    public static final String INVALID_QUANTITY_FORMAT = "Invalid quantity for: %s. Please enter a valid number.";
    public static final String FIELD_PREP_TIME = "Preparation time";
    public static final String FIELD_SERVINGS = "Servings";
    // Ingredients
    public static final String NULL_INGREDIENT              = "Ingredient object cannot be null.";
    public static final String EMPTY_INGREDIENTS            = "Recipe must have at least one ingredient.";
    public static final String EMPTY_INGREDIENT_NAME        = "Ingredient name cannot be empty.";
    public static final String INVALID_INGREDIENT_QUANTITY  = "All ingredient quantities must be greater than 0.";
    public static final String DUPLICATE_INGREDIENT         = "Multiple ingredients found with the name: '%s'. Please combine them.";
    public static final String NULL_UNIT                    = "Ingredient unit must be specified.";
    public static final String INCONSISTENT_SERVINGS        = "A recipe with many ingredients should likely serve more than one person.";
    public static final String INSTRUCTIONS_TOO_SHORT       = "Instructions are too short to be a valid recipe.";

    // Instructions
    public static final String EMPTY_INSTRUCTIONS           = "Recipe instructions cannot be empty.";

    // Cooking time — must be between 1 and 720 minutes (12 hours)
    public static final String INVALID_COOKING_TIME         = "Cooking time must be between 1 and 720 minutes.";
    public static final String INCONSISTENT_QUICK_MEAL      = "Recipes tagged as 'Quick Meal' must be 30 minutes or less.";

    // Servings — must be between 1 and 99
    public static final String INVALID_SERVINGS             = "Servings must be between 1 and 99.";

    // Search
    public static final String SEARCH_NAME_NULL_OR_EMPTY    = "Search term cannot be null or empty.";
    public static final String SEARCH_TERM_TOO_LONG         = "Search term must not exceed %d characters.";

    // Favorite
    public static final String FAVORITE_LIMIT_REACHED       = "Favorite limit of %d reached. Please remove some favorites before adding more.";

    // Tags — name
    public static final String NULL_TAG                     = "Tag cannot be null.";
    public static final String EMPTY_TAG_NAME               = "Tag name cannot be empty.";
    public static final String TAG_NAME_TOO_LONG            = "Tag name must not exceed 30 characters.";
    public static final String TAG_NAME_INVALID_FORMAT      = "Tag name must contain at least one letter.";
    public static final String DUPLICATE_TAG_NAME           = "A tag with this name already exists.";
    public static final String INVALID_TAG_ID               = "Tag ID must be greater than 0.";



    // Tags — limits
    public static final String TOO_MANY_TAGS                = "A recipe cannot have more than 10 tags.";
    public static final String TAG_LIMIT_REACHED            = "The system cannot have more than 50 tags.";

    // Filter
    public static final String NULL_TAG_LIST                = "Tag list cannot be null.";
    public static final String MAX_TAGS_EXCEEDED            = "Cannot filter by more than %d tags at once.";
    public static final String NULL_ID_IN_LIST              = "Filter list contains a null ID.";
    public static final String DUPLICATE_TAGS_DETECTED      = "Duplicate tags detected in filter request.";
}