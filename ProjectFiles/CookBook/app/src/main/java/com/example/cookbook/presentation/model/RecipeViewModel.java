package com.example.cookbook.presentation.model;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.DataTransferObject.RawIngredientData;


import java.util.ArrayList;
import java.util.List;

public class RecipeViewModel extends ViewModel {

    private final MutableLiveData<List<Recipe>> recipes = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Recipe> selectedRecipe = new MutableLiveData<>();
    private final MutableLiveData<List<RawIngredientData>> currentIngredients = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<RecipeTag>> availableTags = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> saveSuccess = new MutableLiveData<>(false);

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String message) {
        errorMessage.setValue(message);
    }

    public void clearError() {
        errorMessage.setValue(null);
    }
    public LiveData<Boolean> getSaveSuccess() { return saveSuccess; }
    public void setSaveSuccess(boolean status) { saveSuccess.setValue(status); }
    public LiveData<List<RecipeTag>> getAvailableTags() {
        return availableTags;
    }

    public void setAvailableTags(List<RecipeTag> tags) {
        availableTags.setValue(tags);
    }

    public LiveData<List<Recipe>> getRecipes() { return recipes; }
    public LiveData<Recipe> getSelectedRecipe() { return selectedRecipe; }

    public LiveData<List<RawIngredientData>> getIngredients() { return currentIngredients; }


    public void setRecipes(List<Recipe> list) {
        recipes.setValue(list);
    }

    public void setSelectedRecipe(Recipe recipe) {
        selectedRecipe.setValue(recipe);
    }

    public void addIngredient(RawIngredientData data) {
        List<RawIngredientData> current = currentIngredients.getValue();
        List<RawIngredientData> updated = (current == null) ? new ArrayList<>() : new ArrayList<>(current);
        updated.add(data);
        currentIngredients.setValue(updated);
    }

    public void removeIngredient(int position) {
        List<RawIngredientData> current = currentIngredients.getValue();
        if (current != null && position >= 0 && position < current.size()) {
            List<RawIngredientData> updated = new ArrayList<>(current);
            updated.remove(position);
            currentIngredients.setValue(updated);
        }
    }

    public void clearDraft() {
        currentIngredients.setValue(new ArrayList<>());
        saveSuccess.setValue(false);
    }
}
