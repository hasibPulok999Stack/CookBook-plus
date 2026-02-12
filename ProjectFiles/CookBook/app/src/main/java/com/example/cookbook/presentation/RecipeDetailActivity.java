package com.example.cookbook.presentation;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cookbook.R;
import com.example.cookbook.business.Handler;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.persistence.StubPersistance;

public class RecipeDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Hides the Action Bar/Top Bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_recipe_detail);

        // Return to main menu button logic
        ImageButton backBtn = findViewById(R.id.btn_back);
        backBtn.setOnClickListener(v -> {
            finish();
        });

        // Get IDs from XML
        TextView nameText = findViewById(R.id.detailRecipeName);
        TextView ingredientsText = findViewById(R.id.detailIngredients);
        TextView instructionsText = findViewById(R.id.detailInstructions);

        // Get the ID passed from MainActivity
        int recipeId = getIntent().getIntExtra("RECIPE_ID", -1);

        // Get the data
        Handler handler = new Handler(new StubPersistance());
        Recipe recipe = handler.getRecipeById(recipeId);

        if (recipe != null) {
            nameText.setText(recipe.getName());
            ingredientsText.setText(recipe.getIngredients());
            instructionsText.setText(recipe.getInstructions());
        } else {
            nameText.setText("Recipe not found!");
        }

        // Set the text views if the recipe exists
        if (recipe != null) {
            setTitle(recipe.getName()); // Set the top bar title
            nameText.setText(recipe.getName());
            ingredientsText.setText(recipe.getIngredients());
            instructionsText.setText(recipe.getInstructions());
        }
    }
}