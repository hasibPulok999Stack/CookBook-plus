package com.example.cookbook.presentation.model;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.cookbook.business.SortCriteria;
import com.example.cookbook.models.Recipe;

import java.util.List;

public class RecipeViewModel extends ViewModel {

    private final MutableLiveData<List<Recipe>> recipes = new MutableLiveData<>();
    private final MutableLiveData<Recipe> selectedRecipe = new MutableLiveData<>();

    // LiveData Getters
    public LiveData<List<Recipe>> getRecipes() {
        return recipes;
    }

    public LiveData<Recipe> getSelectedRecipe() {
        return selectedRecipe;
    }

    // Setters for Controller to update
    public void setRecipes(List<Recipe> list) {
        recipes.setValue(list);
    }

    public void setSelectedRecipe(Recipe recipe) {
        selectedRecipe.setValue(recipe);
    }

    public void addRecipeToList(Recipe recipe) {
        List<Recipe> current = recipes.getValue();
        if (current != null) {
            current.add(recipe);
            recipes.setValue(current);
        }
    }

    public void removeRecipeFromList(Recipe recipe) {
        List<Recipe> current = recipes.getValue();
        if (current != null) {
            current.remove(recipe);
            recipes.setValue(current);
        }
    }
}
