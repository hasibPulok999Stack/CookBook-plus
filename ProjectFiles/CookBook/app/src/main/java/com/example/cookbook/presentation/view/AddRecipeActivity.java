package com.example.cookbook.presentation.view;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.example.cookbook.R;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.presentation.controller.AddRecipeController;
import com.example.cookbook.presentation.model.RecipeViewModel;
import com.example.cookbook.application.CookBookApplication;

import java.util.ArrayList;
import java.util.List;

public class AddRecipeActivity extends AppCompatActivity {

    private RecipeViewModel viewModel;
    private AddRecipeController controller;

    private final List<String> currentIngredients = new ArrayList<>();

    private EditText etName, etPrepTime, etServings, etIngredientInput, etInstructions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_recipe);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Initialize MVC
        viewModel = new RecipeViewModel();
        controller = new AddRecipeController(CookBookApplication.getRecipeServices(), viewModel);

        // UI references
        etName = findViewById(R.id.et_recipe_name);
        etPrepTime = findViewById(R.id.et_prep_time);
        etServings = findViewById(R.id.et_servings);
        etIngredientInput = findViewById(R.id.et_ingredient_input);
        etInstructions = findViewById(R.id.et_instructions);

        AppCompatButton btnAddIngredient = findViewById(R.id.btn_add_ingredient);
        AppCompatButton btnSave = findViewById(R.id.btn_save_recipe);

        // Back button
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // Ingredient addition
        btnAddIngredient.setOnClickListener(v -> {
            String ingredient = etIngredientInput.getText().toString().trim();
            if (!ingredient.isEmpty()) {
                controller.addIngredient(currentIngredients, ingredient);
                etIngredientInput.setText("");
                Toast.makeText(this, "Added: " + ingredient, Toast.LENGTH_SHORT).show();
            }
        });

        // Save recipe
        btnSave.setOnClickListener(v -> {
            Recipe recipe = controller.buildRecipeFromInput(
                    etName.getText().toString().trim(),
                    etInstructions.getText().toString().trim(),
                    etPrepTime.getText().toString().trim(),
                    etServings.getText().toString().trim(),
                    currentIngredients
            );

            if (recipe != null) {
                controller.saveRecipe(recipe);
                Toast.makeText(this, "Recipe Saved!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Please fill out all fields correctly.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

