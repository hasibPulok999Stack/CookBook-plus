package com.example.cookbook.application;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.cookbook.business.RecipeServices;
import com.example.cookbook.business.SortCriteria;
import com.example.cookbook.models.Recipe;

import java.util.List;

public class RecipeViewModel extends ViewModel {

    private final RecipeServices recipeServices;
    private final MutableLiveData<List<Recipe>> recipes = new MutableLiveData<>();
    private final MutableLiveData<Recipe> selectedRecipe = new MutableLiveData<>();

    public RecipeViewModel(RecipeServices recipeServices) {
        this.recipeServices = recipeServices;
    }

    public LiveData<List<Recipe>> getRecipes() {
        return recipes;
    }

    public LiveData<Recipe> getSelectedRecipe() {
        return selectedRecipe;
    }

    public void loadAllRecipes() {
        recipes.setValue(recipeServices.getAllRecipes());
    }

    public void loadFavoriteRecipes() {
        recipes.setValue(recipeServices.getFavoriteRecipes());
    }

    public void loadRecipesSorted(SortCriteria criteria) {
        recipes.setValue(recipeServices.getSortedRecipes(criteria));
    }

    public void loadRecipeById(int id) {
        selectedRecipe.setValue(recipeServices.getRecipeById(id));
    }

    public void addRecipe(Recipe recipe) {
        recipeServices.createRecipe(recipe);
        loadAllRecipes(); // Refresh the list so the new recipe appears
    }

    public void deleteRecipe(int id) {
        recipeServices.deleteRecipe(id);
    }

    public void toggleFavorite(int id) {
        recipeServices.toggleFavorite(id);
        loadRecipeById(id);
    }
}
