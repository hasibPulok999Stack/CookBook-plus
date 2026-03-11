package com.example.cookbook.presentation;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.cookbook.R;
import com.example.cookbook.application.CookBookApplication;
import com.example.cookbook.application.RecipeViewModel;
import com.example.cookbook.business.RecipeServices;

public class RecipeDetailActivity extends AppCompatActivity {

    private RecipeViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_recipe_detail);

        // Initialize Dependencies & ViewModel
        RecipeServices recipeServices = CookBookApplication.getRecipeServices();
        viewModel = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @Override
            public <T extends androidx.lifecycle.ViewModel> T create(Class<T> modelClass) {
                return (T) new RecipeViewModel(recipeServices);
            }
        }).get(RecipeViewModel.class);

        // Setup UI Components
        ImageButton backBtn = findViewById(R.id.btn_back);
        TextView nameText = findViewById(R.id.detailRecipeName);
        TextView ingredientsText = findViewById(R.id.detailIngredients);
        TextView instructionsText = findViewById(R.id.detailInstructions);

        backBtn.setOnClickListener(v -> finish());

        // Observe the Data
        viewModel.getSelectedRecipe().observe(this, recipe -> {
            if (recipe != null) {
                nameText.setText(recipe.getName());
                ingredientsText.setText(String.join("\n", recipe.getIngredients()));
                instructionsText.setText(recipe.getInstructions());
                setTitle(recipe.getName());
            } else {
                nameText.setText("Recipe not found!");
            }
        });

        // Find the favorite button
        ImageButton favoriteBtn = findViewById(R.id.btn_favorite);

        // Set the click listener
        favoriteBtn.setOnClickListener(v -> {
            int recipeId = getIntent().getIntExtra("RECIPE_ID", -1);
            if (recipeId != -1) {
                viewModel.toggleFavorite(recipeId);
            }
        });

        // Find the delete button
        ImageButton deleteBtn = findViewById(R.id.btn_delete);

        // Set the click listener
        deleteBtn.setOnClickListener(v -> {
            int currentRecipeId = getIntent().getIntExtra("RECIPE_ID", -1);
            if (currentRecipeId != -1) {
                // Delete the recipe
                viewModel.deleteRecipe(currentRecipeId);

                // Show a quick popup message
                android.widget.Toast.makeText(this, "Recipe deleted", android.widget.Toast.LENGTH_SHORT).show();

                // Close this screen and go back to the main list
                finish();
            }
        });

        // Update the observer to handle the favorite icon color
        viewModel.getSelectedRecipe().observe(this, recipe -> {
            if (recipe != null) {
                nameText.setText(recipe.getName());
                ingredientsText.setText(String.join("\n", recipe.getIngredients()));
                instructionsText.setText(recipe.getInstructions());

                // Set heart color: Red if favorite, White/Grey if not
                if (recipe.isFavorite()) {
                    favoriteBtn.setColorFilter(android.graphics.Color.parseColor("#E87666")); // Match your red button
                } else {
                    favoriteBtn.setColorFilter(android.graphics.Color.WHITE);
                }

                setTitle(recipe.getName());
            } else {
                nameText.setText("Recipe not found!");
            }
        });

        // Get ID from Intent and Trigger Load
        int recipeId = getIntent().getIntExtra("RECIPE_ID", -1);
        viewModel.loadRecipeById(recipeId);
    }
}
