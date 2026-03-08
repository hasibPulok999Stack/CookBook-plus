package com.example.cookbook.application;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.cookbook.business.Handler;
import com.example.cookbook.models.Recipe;
import java.util.List;

public class RecipeViewModel extends ViewModel {
    private final MutableLiveData<List<Recipe>> recipes = new MutableLiveData<>();

    // Method for the Detail View
    private final MutableLiveData<Recipe> selectedRecipe = new MutableLiveData<>();

    private final Handler handler;

    public RecipeViewModel(Handler handler) {
        this.handler = handler;
    }

    public LiveData<List<Recipe>> getRecipes() {
        return recipes;
    }

    // Getter
    public LiveData<Recipe> getSelectedRecipe() {
        return selectedRecipe;
    }

    public void loadAllRecipes() {
        List<Recipe> recipeList = handler.getAllRecipes();
        recipes.setValue(recipeList);
    }

    // Method for the Detail View
    public void loadRecipeById(int id) {
        try {
            Recipe recipe = handler.getRecipeById(id);
            selectedRecipe.setValue(recipe);
        } catch (Exception e) {
            selectedRecipe.setValue(null);
        }
    }
}