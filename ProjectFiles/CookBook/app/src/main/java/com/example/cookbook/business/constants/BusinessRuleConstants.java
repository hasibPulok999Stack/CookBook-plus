package com.example.cookbook.business.constants;

public final class BusinessRuleConstants {

    private BusinessRuleConstants() {
        // Prevent instantiation of utility class
    }

    //  Recipe Constraints
    public static final int NEW_RECIPE_ID              = -1;
    public static final int MIN_COOKING_TIME_MINUTES   = 0;   // Allows for "No-Cook" recipes
    public static final int MAX_COOKING_TIME_MINUTES   = 720; // 12 hours
    public static final int MIN_SERVINGS               = 1;
    public static final int MAX_SERVINGS               = 99;
    public static final int QUICK_MEAL_THRESHOLD       = 30;  // Minutes
    public static final String QUICK_MEAL_TAG_NAME     = "Quick Meal";

    //  Ingredient Constraints
    public static final double MIN_INGREDIENT_QUANTITY = 0.01;
    public static final double MAX_INGREDIENT_QUANTITY = 10000.0;

    //  Tag Constraints
    public static final int MAX_TAG_NAME_LENGTH        = 30;
    public static final int MAX_TAGS_PER_RECIPE        = 10;
    public static final int MAX_SYSTEM_TAGS            = 50;

    //  Search & Filter Constraints
    public static final int MAX_SEARCH_LENGTH          = 100;
    public static final int MAX_TAGS_PER_FILTER        = 5;

    //  User Preference Constraints
    public static final int MAX_FAVORITES_COUNT        = 50;

}