package com.example.cookbook.presentation.model;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.cookbook.models.Recipe;
import com.example.cookbook.DataTransferObject.RawIngredientData;


import java.util.ArrayList;
import java.util.List;

public class RecipeViewModel extends ViewModel {

    private final MutableLiveData<List<Recipe>> recipes = new MutableLiveData<>();
    private final MutableLiveData<Recipe> selectedRecipe = new MutableLiveData<>();
    private final List<RawIngredientData> currentIngredients = new ArrayList<>();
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

    // NEW: Getter for the draft ingredients list
    public List<RawIngredientData> getIngredients() {
        return currentIngredients;
    }

    public void clearDraft() {
        currentIngredients.clear();
    }

}
