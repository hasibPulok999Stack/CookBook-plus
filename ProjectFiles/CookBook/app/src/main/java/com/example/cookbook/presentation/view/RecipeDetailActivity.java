package com.example.cookbook.presentation.view;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cookbook.R;
import com.example.cookbook.presentation.controller.RecipeController;
import com.example.cookbook.presentation.model.RecipeViewModel;
import com.example.cookbook.application.CookBookApplication;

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

        // Initialize MVC components
        viewModel = new RecipeViewModel();
        controller = new RecipeController(CookBookApplication.getRecipeServices(), viewModel);

        // UI references
        ImageButton backBtn = findViewById(R.id.btn_back);
        ImageButton favoriteBtn = findViewById(R.id.btn_favorite);
        ImageButton deleteBtn = findViewById(R.id.btn_delete);
        TextView nameText = findViewById(R.id.detailRecipeName);
        TextView ingredientsText = findViewById(R.id.detailIngredients);
        TextView instructionsText = findViewById(R.id.detailInstructions);

        // Back button
        backBtn.setOnClickListener(v -> finish());

        // Observe selected recipe
        viewModel.getSelectedRecipe().observe(this, recipe -> {
            if (recipe != null) {
                nameText.setText(recipe.getName());
                ingredientsText.setText(String.join("\n", recipe.getIngredients()));
                instructionsText.setText(recipe.getInstructions());

                // Favorite button color
                favoriteBtn.setColorFilter(recipe.isFavorite() ?
                        0xFFE87666 : 0xFFFFFFFF); // Red if favorite, White if not

                setTitle(recipe.getName());
            } else {
                nameText.setText("Recipe not found!");
            }
        });

        // Favorite toggle
        favoriteBtn.setOnClickListener(v -> {
            int recipeId = getIntent().getIntExtra("RECIPE_ID", -1);
            if (recipeId != -1) {
                controller.toggleFavorite(recipeId);
            }
        });

        // Delete recipe
        deleteBtn.setOnClickListener(v -> {
            int recipeId = getIntent().getIntExtra("RECIPE_ID", -1);
            if (recipeId != -1) {
                controller.deleteRecipe(recipeId);
                Toast.makeText(this, "Recipe deleted", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        // Load recipe by ID
        int recipeId = getIntent().getIntExtra("RECIPE_ID", -1);
        controller.loadRecipeById(recipeId);
    }
}

