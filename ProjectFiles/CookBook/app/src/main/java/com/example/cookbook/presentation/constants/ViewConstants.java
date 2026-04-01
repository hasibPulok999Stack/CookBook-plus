package com.example.cookbook.presentation.constants;

public final class ViewConstants {

    private ViewConstants() {
        // Private constructor to prevent instantiation
    }

    // List Headers
    public static final String HEADER_FAVORITES = "Favorites";
    public static final String HEADER_ALL_RECIPES = "All Recipes";

    // Empty Messages

    public static final String MESSAGE_NO_RECIPE_SELECTED = "No recipe selected.";
    public static final String MESSAGE_NO_MATCHING_RECIPES = "No recipes match your search/filters.";
    public static final String MESSAGE_COOKBOOK_EMPTY = "Your cookbook is empty!";
    public static final String MESSAGE_NO_FAVORITES_YET = "No favorite recipes yet.";

    // Error Titles/Prefixes
    public static final String ERROR_LOAD_TAGS = "Failed to load tags.";
    public static final String ERROR_CREATE_TAG_UNEXPECTED = "An unexpected error occurred while creating the tag.";
    public static final String ERROR_DELETE_TAG_UNEXPECTED = "An unexpected error occurred while deleting the tag.";
    public static final String ERROR_LOAD_TAG_NAMES = "Failed to load tag names.";
    public static final String ERROR_UPDATE_TAG_FILTERS = "An unexpected error occurred while updating tag filters.";
    public static final String ERROR_SEARCH_UNEXPECTED = "Search failed due to an unexpected error.";
    public static final String ERROR_LOAD_ALL_RECIPES = "Failed to load all recipes.";
    public static final String ERROR_LOAD_RECIPE_DETAIL = "Failed to load recipe details.";
    public static final String ERROR_DELETE_RECIPE_UNEXPECTED = "An unexpected error occurred while deleting the recipe.";
    public static final String ERROR_UPDATE_FAVORITE = "Failed to update favorite status.";
    public static final String ERROR_LOAD_RECIPE_PREFIX = "Could not load recipe: ";
    public static final String ERROR_LOAD_RECIPE_UNEXPECTED = "An unexpected error occurred while loading the recipe.";
    public static final String ERROR_SAVE_UNEXPECTED_PREFIX = "An unexpected error occurred: ";
    public static final String ERROR_SAVE_UNEXPECTED_GENERIC = "An unexpected error occurred during save.";
    public static final String ERROR_LOAD_AVAILABLE_TAGS = "Failed to load available tags.";
    public static final String ERROR_INVALID_RECIPE_ID = "Error: Invalid Recipe ID";

    // Intent Extras
    public static final String EXTRA_RECIPE_ID = "RECIPE_ID";

    // Dialog Strings
    public static final String DIALOG_TITLE_FILTER_TAGS = "Filter by Tags";
    public static final String DIALOG_BUTTON_APPLY = "Apply";
    public static final String DIALOG_BUTTON_CLEAR_ALL = "Clear All";

    // Toast Messages
    public static final String TOAST_NO_TAGS_AVAILABLE = "No tags available";
    public static final String TOAST_RECIPE_SAVED_SUCCESS = "Recipe Saved Successfully!";

    // Spinner Prompts
    public static final String PROMPT_SELECT_UNIT = "Select Unit";

    // Colors (if used as Strings)
    public static final String COLOR_ACTIVE_FILTER = "#98D8B9";

}
