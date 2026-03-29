package com.example.cookbook.presentation.view;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cookbook.R;
import com.example.cookbook.presentation.controller.RecipeController;
import com.example.cookbook.presentation.model.RecipeViewModel;
import com.example.cookbook.application.Services; // Updated Import

public class RecipeDetailActivity extends AppCompatActivity {

    private RecipeViewModel viewModel;
    private RecipeController controller;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // 1. FIXED: Proper Dependency Management
        // Activity asks the Factory (Services) for a Controller.
        viewModel = new RecipeViewModel();
        controller = Services.getRecipeController(this, viewModel);

        // UI references
        ImageButton backBtn = findViewById(R.id.btn_back);
        ImageButton favoriteBtn = findViewById(R.id.btn_favorite);
        ImageButton deleteBtn = findViewById(R.id.btn_delete);
        TextView nameText = findViewById(R.id.detailRecipeName);
        TextView ingredientsText = findViewById(R.id.detailIngredients);
        TextView instructionsText = findViewById(R.id.detailInstructions);

        backBtn.setOnClickListener(v -> finish());

        // Observe selected recipe (View logic only)
        viewModel.getSelectedRecipe().observe(this, recipe -> {
            if (recipe != null) {
                nameText.setText(recipe.getName());
                // Handle null/empty ingredients safely
                if (recipe.getIngredients() != null) {
                    ingredientsText.setText(String.join("\n", recipe.getIngredients()));
                }
                instructionsText.setText(recipe.getInstructions());

                // Update UI state based on Model
                favoriteBtn.setColorFilter(recipe.isFavorite() ? 0xFFE87666 : 0xFFFFFFFF);
            } else {
                nameText.setText("Recipe not found!");
            }
        });

        // 2. FIXED: Meaningful Delegation
        // The Activity just handles the Intent ID and tells the Controller what to do.
        int recipeId = getIntent().getIntExtra("RECIPE_ID", -1);

        if (recipeId != -1) {
            favoriteBtn.setOnClickListener(v -> {
                // Pass false here because we aren't in the favorites tab list
                controller.toggleFavorite(recipeId, false);
            });

            deleteBtn.setOnClickListener(v -> {
                controller.deleteRecipe(recipeId);
                Toast.makeText(this, "Recipe deleted", Toast.LENGTH_SHORT).show();
                finish();
            });

            // Initial load
            controller.loadRecipeById(recipeId);
        } else {
            Toast.makeText(this, "Error: Invalid Recipe ID", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}