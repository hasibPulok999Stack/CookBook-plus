package com.example.cookbook.presentation.controller;

import com.example.cookbook.DataTransferObject.RawIngredientData;
import com.example.cookbook.presentation.model.RecipeViewModel;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.presentation.InputValidation.RecipeInputValidator;
import com.example.cookbook.exceptions.InvalidInputException;
import com.example.cookbook.business.RecipeManager;


import java.util.List;

public class AddOrEditRecipeController {
    private final RecipeManager manager;
    private final RecipeViewModel viewModel;
    private int currentRecipeId = 0;

    public AddOrEditRecipeController(RecipeManager manager, RecipeViewModel viewModel) {
        this.manager = manager;
        this.viewModel = viewModel;
    }


    /**
     * The Master "Save" method.
     * Returns the error message if failed, or null if successful.
     */
    public String handleSave(String name, List<RawIngredientData> ingredients,
                             String instructions, String prepTime, String servings, List<Integer> selectedTagIds) {
        try {

            RecipeInputValidator.validate(name, ingredients, instructions, prepTime, servings);

            if (currentRecipeId == 0) {
                manager.createRecipeWithTags(name, ingredients, instructions, prepTime, servings, selectedTagIds);
            } else {
                manager.updateRecipeWithTags(currentRecipeId, name, ingredients, instructions, prepTime, servings, selectedTagIds);
            }
            return null;
        } catch (InvalidInputException e) {

            return e.getMessage();

        } catch (Exception e) {

            return "An unexpected error occurred: " + e.getMessage();
        }
    }

    public List<RecipeTag> getAvailableTags() {
        return manager.getAvailableTags();
    }
}
