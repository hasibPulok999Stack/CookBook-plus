package com.example.cookbook.presentation;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.lifecycle.ViewModelProvider;

import com.example.cookbook.R;
import com.example.cookbook.application.CookBookApplication;
import com.example.cookbook.application.RecipeViewModel;
import com.example.cookbook.business.RecipeServices;
import com.example.cookbook.models.Recipe;

import java.util.ArrayList;
import java.util.List;

public class AddRecipeActivity extends AppCompatActivity {

    private RecipeViewModel viewModel;
    private final List<String> currentIngredients = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_recipe);

        // Return button
        android.widget.ImageButton backBtn = findViewById(R.id.btn_back);
        backBtn.setOnClickListener(v -> finish());

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Initialize ViewModel
        RecipeServices recipeServices = CookBookApplication.getRecipeServices();
        viewModel = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @Override
            public <T extends androidx.lifecycle.ViewModel> T create(Class<T> modelClass) {
                return (T) new RecipeViewModel(recipeServices);
            }
        }).get(RecipeViewModel.class);

        // UI References
        EditText etName = findViewById(R.id.et_recipe_name);
        EditText etPrepTime = findViewById(R.id.et_prep_time);
        EditText etServings = findViewById(R.id.et_servings);
        EditText etIngredientInput = findViewById(R.id.et_ingredient_input);
        EditText etInstructions = findViewById(R.id.et_instructions);

        AppCompatButton btnAddIngredient = findViewById(R.id.btn_add_ingredient);
        AppCompatButton btnSave = findViewById(R.id.btn_save_recipe);

        // Logic to build the ingredients list
        btnAddIngredient.setOnClickListener(v -> {
            String ingredient = etIngredientInput.getText().toString().trim();
            if (!ingredient.isEmpty()) {
                currentIngredients.add(ingredient);
                etIngredientInput.setText(""); // Clear input
                Toast.makeText(this, "Added: " + ingredient, Toast.LENGTH_SHORT).show();
            }
        });

        // Save logic
        btnSave.setOnClickListener(v -> {
            try {
                String name = etName.getText().toString().trim();
                String instructions = etInstructions.getText().toString().trim();

                // Parse the numbers
                int prepTime = Integer.parseInt(etPrepTime.getText().toString().trim());
                int servings = Integer.parseInt(etServings.getText().toString().trim());

                if (name.isEmpty() || instructions.isEmpty() || prepTime <= 0 || servings <= 0) {
                    Toast.makeText(this, "Please fill out all fields correctly.", Toast.LENGTH_SHORT).show();
                    return; // Stop the method here so it doesn't save
                }

                // Create unique ID
                int newId = (int) (System.currentTimeMillis() % Integer.MAX_VALUE);

                Recipe newRecipe = new Recipe(newId, name, currentIngredients, instructions, prepTime, servings, false);

                viewModel.addRecipe(newRecipe);
                Toast.makeText(this, "Recipe Saved!", Toast.LENGTH_SHORT).show();
                finish();

            } catch (NumberFormatException e) {
                // This catches empty number fields or non-numeric input
                Toast.makeText(this, "Please fill out all fields correctly.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
