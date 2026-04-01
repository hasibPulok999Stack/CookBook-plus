package com.example.cookbook.presentation.controller;

import com.example.cookbook.DataTransferObject.RawIngredientData;
import com.example.cookbook.exceptions.BusinessRuleException;
import com.example.cookbook.exceptions.DataAccessException;
import com.example.cookbook.presentation.model.RecipeViewModel;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.Ingredient;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.presentation.InputValidation.RecipeInputValidator;
import com.example.cookbook.exceptions.InvalidInputException;
import com.example.cookbook.business.RecipeManager;


import java.util.List;
import java.util.Locale;

public class AddOrEditRecipeController {
    private final RecipeManager manager;
    private final RecipeViewModel viewModel;
    private int currentRecipeId = 0;

    public AddOrEditRecipeController(RecipeManager manager, RecipeViewModel viewModel) {
        this.manager = manager;
        this.viewModel = viewModel;
    }

    /**
     * Called when the Activity starts with an ID.
     * It fetches the recipe and populates the ViewModel so the UI autofill.
     */
    public void loadRecipeForEditing(int recipeId) {
        this.currentRecipeId = recipeId;

        // 1. Fetch the domain object
        Recipe recipe = manager.getRecipeById(recipeId);

        try {
            if (recipe != null) {
                // 2. Clear the "Draft" ingredients in the ViewModel
                viewModel.clearDraft();

                // 3. Map Domain Ingredients -> RawIngredientData (DTOs)
                // This allows the UI's RecyclerView to display existing ingredients
                for (Ingredient ing : recipe.getIngredients()) {
                    double qty = ing.getQuantity();
                    String qtyStr = (qty == (long) qty) ? String.format(Locale.US, "%d", (long) qty) : String.valueOf(qty);
                    viewModel.addIngredient(new RawIngredientData(
                            ing.getName(),
                            qtyStr,
                            ing.getUnit()
                    ));
                }

                // 4. Update the selected recipe so the Activity's observer can fill the EditTexts
                viewModel.setSelectedRecipe(recipe);
            }
        } catch (DataAccessException e) {
            viewModel.setErrorMessage("Could not load recipe: " + e.getMessage());
        }
    }

    /**
     * The Master "Save" method.
     * Returns the error message if failed, or null if successful.
     */
    public void handleSave(String name, List<RawIngredientData> ingredients,
                             String instructions, String prepTime, String servings, List<Integer> selectedTagIds) {
        try {

            RecipeInputValidator.validate(name, ingredients, instructions, prepTime, servings);

            if (currentRecipeId == 0) {
                manager.createRecipeWithTags(name, ingredients, instructions, prepTime, servings, selectedTagIds);
            } else {
                manager.updateRecipeWithTags(currentRecipeId, name, ingredients, instructions, prepTime, servings, selectedTagIds);
            }
            viewModel.setErrorMessage(null);
            viewModel.setSaveSuccess(true);
        } catch (InvalidInputException | IllegalArgumentException |
                 BusinessRuleException | DataAccessException e) {

            viewModel.setErrorMessage(e.getMessage());
            viewModel.setSaveSuccess(false);

        } catch (Exception e) {
            viewModel.setErrorMessage("An unexpected error occurred: " + e.getMessage());
            viewModel.setSaveSuccess(false);
        }
    }

    public List<RecipeTag> getAvailableTags() {
        return manager.getAvailableTags();
    }
}
