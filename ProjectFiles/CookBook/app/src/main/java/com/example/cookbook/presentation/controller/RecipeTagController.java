package com.example.cookbook.presentation.controller;

import androidx.annotation.NonNull;

import com.example.cookbook.business.RecipeManager;
import com.example.cookbook.exceptions.BusinessRuleException;
import com.example.cookbook.exceptions.DataAccessException;
import com.example.cookbook.exceptions.InvalidInputException;
import com.example.cookbook.exceptions.RecipeTagNotFoundException;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.presentation.InputValidation.RecipeTagInputValidator;
import com.example.cookbook.presentation.constants.ViewConstants;
import com.example.cookbook.presentation.model.RecipeViewModel;

import java.util.List;

public class RecipeTagController {
    private final RecipeManager recipeManager;
    private final RecipeViewModel viewModel;

    public RecipeTagController(@NonNull RecipeManager recipeManager, @NonNull RecipeViewModel viewModel) {
        this.recipeManager = recipeManager;
        this.viewModel = viewModel;
    }

    public void refreshTags() {
        try {
            List<RecipeTag> freshTags = recipeManager.getAvailableTags();
            viewModel.setAvailableTags(freshTags);
        } catch (DataAccessException e) {
            viewModel.setErrorMessage(e.getMessage());
        } catch (Exception e) {
            viewModel.setErrorMessage(ViewConstants.ERROR_LOAD_TAGS);
        }
    }

    public void createNewTag(String name) {
        try {
            RecipeTagInputValidator.validate(name);
            recipeManager.createNewTag(name);
            refreshTags();
            viewModel.setErrorMessage(null);
        } catch (InvalidInputException | IllegalArgumentException | BusinessRuleException | DataAccessException e) {
            viewModel.setErrorMessage(e.getMessage());
        } catch (Exception e) {
            viewModel.setErrorMessage(ViewConstants.ERROR_CREATE_TAG_UNEXPECTED);
        }
    }

    public void deleteTag(int tagId) {
        try {
            recipeManager.deleteTag(tagId);
            refreshTags();
            viewModel.setErrorMessage(null);
        } catch (RecipeTagNotFoundException | DataAccessException | IllegalArgumentException | BusinessRuleException e) {
            viewModel.setErrorMessage(e.getMessage());
        } catch (Exception e) {
            viewModel.setErrorMessage(ViewConstants.ERROR_DELETE_TAG_UNEXPECTED);
        }
    }
}
