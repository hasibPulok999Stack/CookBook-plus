package com.example.cookbook.presentation.model;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.cookbook.models.Recipe;
import com.example.cookbook.DataTransferObject.RawIngredientData;


import java.util.ArrayList;
import java.util.List;

public class RecipeViewModel extends ViewModel {

    private final MutableLiveData<List<Recipe>> recipes = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Recipe> selectedRecipe = new MutableLiveData<>();

    // CHANGED: Use LiveData for the draft ingredients so the UI can observe additions/removals
    private final MutableLiveData<List<RawIngredientData>> currentIngredients = new MutableLiveData<>(new ArrayList<>());

    // --- Getters ---
    public LiveData<List<Recipe>> getRecipes() { return recipes; }
    public LiveData<Recipe> getSelectedRecipe() { return selectedRecipe; }

    // UI observers will watch this to update the ingredient list in real-time
    public LiveData<List<RawIngredientData>> getIngredients() { return currentIngredients; }

    // --- Setters / Actions ---

    public void setRecipes(List<Recipe> list) {
        recipes.setValue(list);
    }

    public void setSelectedRecipe(Recipe recipe) {
        selectedRecipe.setValue(recipe);
    }

    // NEW: Proper way to add an ingredient and notify the UI
    public void addIngredient(RawIngredientData data) {
        List<RawIngredientData> current = currentIngredients.getValue();
        if (current != null) {
            // Create a new list copy to ensure LiveData triggers the observer
            List<RawIngredientData> updated = new ArrayList<>(current);
            updated.add(data);
            currentIngredients.setValue(updated);
        }
    }

    public void removeIngredient(int position) {
        List<RawIngredientData> current = currentIngredients.getValue();
        if (current != null && position < current.size()) {
            List<RawIngredientData> updated = new ArrayList<>(current);
            updated.remove(position);
            currentIngredients.setValue(updated);
        }
    }

    public void clearDraft() {
        currentIngredients.setValue(new ArrayList<>());
    }
}
