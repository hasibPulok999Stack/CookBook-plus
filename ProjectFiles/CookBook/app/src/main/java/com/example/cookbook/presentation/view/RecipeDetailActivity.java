package com.example.cookbook.presentation.view;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.cookbook.R;
import com.example.cookbook.presentation.controller.RecipeController;
import com.example.cookbook.presentation.model.RecipeViewModel;
import com.example.cookbook.models.Ingredient;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.application.Services;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

public class RecipeDetailActivity extends AppCompatActivity {

    private RecipeViewModel viewModel;
    private RecipeController controller;
    private int recipeId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        viewModel = new ViewModelProvider(this).get(RecipeViewModel.class);
        controller = Services.getRecipeController(this, viewModel);

        // UI references
        ImageButton backBtn = findViewById(R.id.btn_back);
        ImageButton favoriteBtn = findViewById(R.id.btn_favorite);
        ImageButton editBtn = findViewById(R.id.btn_edit);
        ImageButton deleteBtn = findViewById(R.id.btn_delete);
        TextView nameText = findViewById(R.id.detailRecipeName);
        TextView ingredientsText = findViewById(R.id.detailIngredients);
        TextView instructionsText = findViewById(R.id.detailInstructions);
        ChipGroup tagsGroup = findViewById(R.id.cg_detail_tags);
        setupObservers();
        backBtn.setOnClickListener(v -> finish());

        // Get ID from Intent
        recipeId = getIntent().getIntExtra("RECIPE_ID", -1);

        if (recipeId != -1) {
            // 1. EDIT BUTTON LOGIC
            editBtn.setOnClickListener(v -> {
                Intent intent = new Intent(this, AddOrEditRecipeActivity.class);
                intent.putExtra("RECIPE_ID", recipeId); // Pass the ID to signal "Edit Mode"
                startActivity(intent);
            });

            favoriteBtn.setOnClickListener(v ->
                controller.toggleFavorite(recipeId));

            deleteBtn.setOnClickListener(v -> {
                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle(R.string.delete_recipe_title)
                        .setMessage(R.string.delete_recipe_confirmation)
                        .setPositiveButton(R.string.yes, (dialog, which) -> {
                            // Just call the controller.
                            // The observer will handle the finish() if successful.
                            controller.deleteRecipe(recipeId);
                        })
                        .setNegativeButton(R.string.no, null)
                        .show();
            });
        } else {
            Toast.makeText(this, "Error: Invalid Recipe ID", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Observe selected recipe
        viewModel.getSelectedRecipe().observe(this, recipe -> {
            if (recipe != null) {
                nameText.setText(recipe.getName());
                if (recipe.getIngredients() != null) {
                    StringBuilder sb = new StringBuilder();
                    for (Ingredient ing : recipe.getIngredients()) {
                        sb.append(ing.toString()).append("\n"); // This uses your Ingredient.toString()
                    }
                    ingredientsText.setText(sb.toString().trim());
                }
                instructionsText.setText(recipe.getInstructions());
                favoriteBtn.setColorFilter(recipe.isFavorite() ? 0xFFE87666 : 0xFFFFFFFF);

                // Populate Tags
                tagsGroup.removeAllViews();
                if (recipe.getRecipeTags() != null) {
                    for (RecipeTag tag : recipe.getRecipeTags()) {
                        Chip chip = new Chip(this);
                        chip.setText(tag.getTagName());
                        chip.setClickable(false);
                        tagsGroup.addView(chip);
                    }
                }
            }
        });
    }

    private void setupObservers() {
        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                viewModel.clearError();
            }
        });

        // 2. The Success Signal
        viewModel.getSaveSuccess().observe(this, success -> {
            if (success) {
                viewModel.setSaveSuccess(false); // Reset the signal
                Toast.makeText(this, R.string.recipe_deleted, Toast.LENGTH_SHORT).show();
                finish(); // Close the detail view and return to the list
            }
        });
    }

    // 2. REFRESH LOGIC
    @Override
    protected void onResume() {
        super.onResume();
        Boolean isFinishing = viewModel.getSaveSuccess().getValue();
        if (recipeId != -1 && (isFinishing == null || !isFinishing)) {
            controller.loadRecipeById(recipeId);
        }
    }
}
