package com.example.cookbook.presentation.constants;

public final class ValidationMessages {
    // Recipe Errors
    public static final String RECIPE_NAME_REQUIRED = "Recipe name is required.";
    public static final String INSTRUCTIONS_REQUIRED = "Please provide cooking instructions.";
    public static final String PREP_TIME_NEGATIVE = "Preparation time cannot be negative.";
    public static final String SERVINGS_MIN = "Servings must be at least 1.";
    public static final String NUMERIC_REQUIRED = "Preparation time and servings must be valid whole numbers.";
    public static final String INGREDIENT_REQUIRED = "A recipe must have at least one ingredient.";

    // Ingredient Errors
    public static final String INGREDIENT_NAME_EMPTY = "Ingredient name cannot be empty.";
    public static final String SELECT_UNIT_PROMPT = "Select Unit";
    public static final String UNIT_REQUIRED = "Please select a unit for %s"; // Uses %s for the name
    public static final String QTY_POSITIVE = "Quantity for %s must be greater than zero.";
    public static final int MAX_DECIMAL_PLACES = 2;
    public static final String QTY_DECIMALS = "Quantity for %s can only have up to 2 decimal places.";
    public static final String QTY_INVALID = "Quantity for %s must be a valid number (e.g., 1.5).";

    // Tag Errors
    public static final String TAG_EMPTY = "Tag name cannot be empty.";
    public static final String TAG_TOO_LONG = "Tag name is too long (max 20 chars).";
    public static final String REGEX_ALPHA_NUMERIC_SPACE = "^[a-zA-Z0-9 ]*$";
    public static final String TAG_INVALID_CHARS = "Tags can only contain letters and numbers.";

    private ValidationMessages() {} // Prevent instantiation
}
