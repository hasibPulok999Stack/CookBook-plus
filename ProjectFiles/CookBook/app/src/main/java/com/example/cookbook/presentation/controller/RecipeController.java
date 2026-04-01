package com.example.cookbook.presentation.controller;

import androidx.annotation.NonNull;

import com.example.cookbook.business.RecipeManager;
import com.example.cookbook.exceptions.BusinessRuleException;
import com.example.cookbook.exceptions.DataAccessException;
import com.example.cookbook.exceptions.RecipeNotFoundException;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.presentation.constants.ViewConstants;
import com.example.cookbook.presentation.model.RecipeViewModel;

import java.util.ArrayList;
import java.util.List;

public class RecipeController {

    private final RecipeManager recipeManager;
    private final RecipeViewModel viewModel;
    private String currentQuery = "";
    private boolean isShowingFavorites = false;
    private List<Integer> currentSelectedTagIds = new ArrayList<>();
    private List<RecipeTag> cachedTags;

    public RecipeController(@NonNull RecipeManager recipeManager, @NonNull RecipeViewModel viewModel) {
        this.recipeManager = recipeManager;
        this.viewModel = viewModel;
    }

    public List<String> getAvailableTagNames() {
        try {
            cachedTags = recipeManager.getAvailableTags();
            List<String> names = new ArrayList<>();
            for (RecipeTag tag : cachedTags) {
                names.add(tag.getTagName());
            }
            return names;
        } catch (DataAccessException e) {
            viewModel.setErrorMessage(e.getMessage());
            return new ArrayList<>();
        } catch (Exception e) {
            viewModel.setErrorMessage(ViewConstants.ERROR_LOAD_TAG_NAMES);
            return new ArrayList<>();
        }
    }

    public List<String> getCurrentSelectedTagNames() {
        List<String> names = new ArrayList<>();
        if (cachedTags != null) {
            for (RecipeTag tag : cachedTags) {
                if (currentSelectedTagIds.contains(tag.getTagId())) {
                    names.add(tag.getTagName());
                }
            }
        }
        return names;
    }

    public void updateTagFiltersByNames(List<String> names) {
        try {
            // 1. Convert names to IDs using the Manager/Database
            List<Integer> ids = recipeManager.getTagIdsFromNames(names);

            // 2. Update the local selectedTags list
            this.currentSelectedTagIds = ids;

            // 3. Trigger the search automatically
            search(currentQuery, isShowingFavorites, currentSelectedTagIds);
        } catch (DataAccessException e) {
            viewModel.setErrorMessage(e.getMessage());
        } catch (Exception e) {
            viewModel.setErrorMessage(ViewConstants.ERROR_UPDATE_TAG_FILTERS);
        }
    }

    public void search(String query, boolean favoritesOnly, List<Integer> tags) {
        // Update the Controller's memory so it knows the latest state
        this.currentQuery = (query != null) ? query : "";
        this.isShowingFavorites = favoritesOnly;
        if (tags != null) {
            this.currentSelectedTagIds = tags;
        }
        performSearch();
    }

    private void performSearch() {
        try {
            List<Recipe> filteredRecipes = recipeManager.getFilteredResults(
                    currentQuery,
                    currentSelectedTagIds,
                    isShowingFavorites
            );
            viewModel.setRecipes(filteredRecipes);
        } catch (DataAccessException e) {
            viewModel.setErrorMessage(e.getMessage());
        } catch (Exception e) {
            viewModel.setErrorMessage(ViewConstants.ERROR_SEARCH_UNEXPECTED);
        }
    }

    public void loadAllRecipes() {
        try {
            List<Recipe> recipes = recipeManager.getAllRecipes();
            viewModel.setRecipes(recipes);
        } catch (DataAccessException e) {
            viewModel.setErrorMessage(e.getMessage());
        } catch (Exception e) {
            viewModel.setErrorMessage(ViewConstants.ERROR_LOAD_ALL_RECIPES);
        }
    }

    public void loadRecipeById(int id) {
        try {
            Recipe recipe = recipeManager.getRecipeById(id);
            viewModel.setSelectedRecipe(recipe);
        } catch (RecipeNotFoundException | DataAccessException | IllegalArgumentException e) {
            viewModel.setErrorMessage(e.getMessage());
        } catch (Exception e) {
            viewModel.setErrorMessage(ViewConstants.ERROR_LOAD_RECIPE_DETAIL);
        }
    }

    public void deleteRecipe(int id) {
        try {
            recipeManager.deleteRecipe(id);
            loadAllRecipes();
        } catch (RecipeNotFoundException | DataAccessException | IllegalArgumentException e) {
            viewModel.setErrorMessage(e.getMessage());
        } catch (Exception e) {
            viewModel.setErrorMessage(ViewConstants.ERROR_DELETE_RECIPE_UNEXPECTED);
        }
    }

    public void toggleFavorite(int id) {
        try {
            recipeManager.toggleFavorite(id);
            loadRecipeById(id);
        } catch (RecipeNotFoundException | DataAccessException | BusinessRuleException | IllegalArgumentException e) {
            viewModel.setErrorMessage(e.getMessage());
        } catch (Exception e) {
            viewModel.setErrorMessage(ViewConstants.ERROR_UPDATE_FAVORITE);
        }
    }
}
