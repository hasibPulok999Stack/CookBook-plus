package com.example.cookbook.presentation.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.cookbook.R;
import com.example.cookbook.application.Services;
import com.example.cookbook.models.Ingredient;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.presentation.constants.ViewConstants;
import com.example.cookbook.presentation.controller.RecipeController;
import com.example.cookbook.presentation.model.RecipeViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

/**
 * Activity for displaying the full details of a specific recipe.
 * Allows users to mark as favorite, edit, or delete the recipe.
 */
public class RecipeDetailActivity extends AppCompatActivity {

    private RecipeViewModel viewModel;
    private RecipeController controller;
    private int recipeId = -1;

    // UI References
    private ImageButton favoriteBtn;
    private TextView nameText, ingredientsText, instructionsText;
    private ChipGroup tagsGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        hideActionBar();
        initializeDependencies();
        initViews();
        setupObservers();

        recipeId = getIntent().getIntExtra(ViewConstants.EXTRA_RECIPE_ID, -1);
        if (recipeId != -1) {
            setupActionListeners();
        } else {
            handleInvalidRecipe();
        }
    }

    private void hideActionBar() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
    }

    private void initializeDependencies() {
        viewModel = new ViewModelProvider(this).get(RecipeViewModel.class);
        controller = Services.getRecipeController(this, viewModel);
    }

    private void initViews() {
        favoriteBtn = findViewById(R.id.btn_favorite);
        nameText = findViewById(R.id.detailRecipeName);
        ingredientsText = findViewById(R.id.detailIngredients);
        instructionsText = findViewById(R.id.detailInstructions);
        tagsGroup = findViewById(R.id.cg_detail_tags);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void setupActionListeners() {
        findViewById(R.id.btn_edit).setOnClickListener(v -> {
            Intent intent = new Intent(this, AddOrEditRecipeActivity.class);
            intent.putExtra(ViewConstants.EXTRA_RECIPE_ID, recipeId);
            startActivity(intent);
        });

        favoriteBtn.setOnClickListener(v -> controller.toggleFavorite(recipeId));

        findViewById(R.id.btn_delete).setOnClickListener(v -> showDeleteConfirmation());
    }

    private void showDeleteConfirmation() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle(R.string.delete_recipe_title)
                .setMessage(R.string.delete_recipe_confirmation)
                .setPositiveButton(R.string.yes, (dialog, which) -> controller.deleteRecipe(recipeId))
                .setNegativeButton(R.string.no, null)
                .show();
    }

    private void handleInvalidRecipe() {
        Toast.makeText(this, ViewConstants.MESSAGE_NO_RECIPE_SELECTED, Toast.LENGTH_SHORT).show();
        finish();
    }

    private void setupObservers() {
        viewModel.getSelectedRecipe().observe(this, this::populateRecipeDetails);

        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                viewModel.clearError();
            }
        });

        viewModel.getSaveSuccess().observe(this, success -> {
            if (success) {
                viewModel.setSaveSuccess(false);
                Toast.makeText(this, R.string.recipe_deleted, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void populateRecipeDetails(Recipe recipe) {
        if (recipe == null) return;

        nameText.setText(recipe.getName());
        instructionsText.setText(recipe.getInstructions());
        favoriteBtn.setColorFilter(recipe.isFavorite() ? 0xFFE87666 : 0xFFFFFFFF);

        displayIngredients(recipe.getIngredients());
        displayTags(recipe.getRecipeTags());
    }

    private void displayIngredients(List<Ingredient> ingredients) {
        if (ingredients == null) return;
        StringBuilder sb = new StringBuilder();
        for (Ingredient ing : ingredients) {
            sb.append(ing.toString()).append("\n");
        }
        ingredientsText.setText(sb.toString().trim());
    }

    private void displayTags(List<RecipeTag> tags) {
        tagsGroup.removeAllViews();
        if (tags == null) return;
        for (RecipeTag tag : tags) {
            Chip chip = new Chip(this);
            chip.setText(tag.getTagName());
            chip.setClickable(false);
            tagsGroup.addView(chip);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Boolean isFinishing = viewModel.getSaveSuccess().getValue();
        if (recipeId != -1 && (isFinishing == null || !isFinishing)) {
            controller.loadRecipeById(recipeId);
        }
    }
}
