package com.example.cookbook.business.constants;

public class BusinessExceptionStrings {
    private BusinessExceptionStrings() {
        // Constants class
    }

    public static final String NULL_RECIPE = "Recipe cannot be null.";
    public static final String EMPTY_NAME = "Recipe name cannot be empty.";
    public static final String EMPTY_INGREDIENTS = "Recipe must have at least one ingredient.";
    public static final String EMPTY_INSTRUCTIONS = "Recipe instructions cannot be empty.";
    public static final String INVALID_COOKING_TIME = "Cooking time must be greater than 0.";
    public static final String INVALID_SERVINGS = "Servings must be greater than 0.";
    public static final String INVALID_ID = "Invalid recipe ID.";
    public static final String NULL_DATA_ACCESS = "RecipeDataAccess cannot be null.";
    public static final String SEARCH_NAME_NULL_OR_EMPTY = "Please enter a recipe name to search.";
}
