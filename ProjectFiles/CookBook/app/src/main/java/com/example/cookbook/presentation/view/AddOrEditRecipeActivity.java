package com.example.cookbook.presentation.view;

import com.example.cookbook.exceptions.InvalidInputException;
import com.example.cookbook.presentation.InputValidation.IngredientInputValidator;
import com.example.cookbook.presentation.InputValidation.RecipeInputValidator;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import android.widget.TextView;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ImageButton;
import android.widget.Toast;
import android.graphics.Typeface;
import android.graphics.Color;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.lifecycle.ViewModelProvider;

import com.example.cookbook.R;
import com.example.cookbook.application.Services;
import com.example.cookbook.DataTransferObject.RawIngredientData;
import com.example.cookbook.models.Unit;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.presentation.controller.AddOrEditRecipeController;
import com.example.cookbook.presentation.adapter.IngredientPreviewAdapter;
import com.example.cookbook.presentation.model.RecipeViewModel;

import java.util.ArrayList;
import java.util.List;

public class AddOrEditRecipeActivity extends AppCompatActivity {

    private RecipeViewModel viewModel;
    private AddOrEditRecipeController controller;

    private EditText etName, etPrepTime, etServings, etInstructions;
    private EditText etIngredientName, etIngredientQty;
    private Spinner unitSpinner;
    private ChipGroup chipGroup;

    private IngredientPreviewAdapter ingredientAdapter;
    private final List<Integer> selectedTagIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_recipe);

        // 1. Dependency Management
        viewModel = new ViewModelProvider(this).get(RecipeViewModel.class);
        controller = Services.getAddRecipeController(this, viewModel);

        // 2. UI References
        etName = findViewById(R.id.et_recipe_name);
        etPrepTime = findViewById(R.id.et_prep_time);
        etServings = findViewById(R.id.et_servings);
        etInstructions = findViewById(R.id.et_instructions);
        etIngredientName = findViewById(R.id.et_ingredient_name);
        etIngredientQty = findViewById(R.id.et_ingredient_qty);
        unitSpinner = findViewById(R.id.spinner_unit);
        chipGroup = findViewById(R.id.cg_tags);

        AppCompatButton btnAddIngredient = findViewById(R.id.btn_add_ingredient);
        AppCompatButton btnSave = findViewById(R.id.btn_save_recipe);
        ImageButton btnBack = findViewById(R.id.btn_back);

        // Setup UI components
        setupUnitSpinner();
        setupRecyclerView();
        setupObservers();

        viewModel.getSelectedRecipe().observe(this, recipe -> {
            if (recipe != null) {
                etName.setText(recipe.getName());
                etPrepTime.setText(String.valueOf(recipe.getCookingTime()));
                etServings.setText(String.valueOf(recipe.getServings()));
                etInstructions.setText(recipe.getInstructions());

                // Sync tags from the loaded recipe
                selectedTagIds.clear();
                for (RecipeTag tag : recipe.getRecipeTags()) {
                    selectedTagIds.add(tag.getTagId());
                }
                // Refresh chips to show selection
                refreshTagChips();
            }
        });

        // 3. Click Listeners
        btnBack.setOnClickListener(v -> finish());

        btnAddIngredient.setOnClickListener(v -> {
            String name = etIngredientName.getText().toString().trim();
            String qty = etIngredientQty.getText().toString().trim();
            String selectedText = unitSpinner.getSelectedItem().toString();

            // Find the Unit enum
            Unit selectedUnit = null;
            for (Unit u : Unit.values()) {
                if (u.name().equals(selectedText)) {
                    selectedUnit = u;
                    break;
                }
            }

            try {
                // RUN THE INGREDIENT VALIDATOR
                IngredientInputValidator.validate(name, qty, selectedUnit);

                // If valid, add to ViewModel
                RawIngredientData newItem = new RawIngredientData(name, qty, selectedUnit);
                viewModel.addIngredient(newItem);

                // Reset fields
                etIngredientName.setText("");
                etIngredientQty.setText("");
                unitSpinner.setSelection(0);
                etIngredientName.requestFocus();

            } catch (InvalidInputException e) {
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        btnSave.setOnClickListener(v -> {
            // 1. Gather all raw strings from UI
            String name = etName.getText().toString().trim();
            List<RawIngredientData> ingredients = viewModel.getIngredients().getValue();
            if (ingredients == null) {
                ingredients = new ArrayList<>();
            }
            String instructions = etInstructions.getText().toString().trim();
            String prepTime = etPrepTime.getText().toString().trim();
            String servings = etServings.getText().toString().trim();

            try {
                RecipeInputValidator.validate(name, ingredients, instructions, prepTime, servings);
                controller.handleSave(name, ingredients, instructions, prepTime, servings, selectedTagIds);
            } catch (InvalidInputException e) {
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        int recipeId = getIntent().getIntExtra("RECIPE_ID", -1);
        if (recipeId != -1) {
            controller.loadRecipeForEditing(recipeId);
            btnSave.setText(R.string.update_recipe);
        } else {
            // If it's a new recipe, just show available tags
            refreshTagChips();
        }
    }
    private void setupObservers() {
        // 1. Listen for Errors
        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                // Show the "Fortress" error message (e.g., "Quick Meal must be < 30 mins")
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                viewModel.clearError();
            }
        });

        // 2. Listen for Success (To close the activity)
        viewModel.getSaveSuccess().observe(this, success -> {
            if (success) {
                viewModel.setSaveSuccess(false);
                Toast.makeText(this, "Recipe Saved!", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
    private void setupRecyclerView() {
        RecyclerView rv = findViewById(R.id.rv_ingredients_preview);
        rv.setLayoutManager(new LinearLayoutManager(this));

        ingredientAdapter = new IngredientPreviewAdapter(new ArrayList<>(), position -> {
            viewModel.removeIngredient(position);
        });

        viewModel.getIngredients().observe(this, newList -> {
            ingredientAdapter.updateData(newList);
        });
    }

    private void setupUnitSpinner() {
        List<String> unitNames = new ArrayList<>();
        unitNames.add("Select Unit");
        for (Unit u : Unit.values()) {
            unitNames.add(u.name());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, unitNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        unitSpinner.setAdapter(adapter);
    }

    private void refreshTagChips() {
        chipGroup.removeAllViews();
        List<RecipeTag> allTags = controller.getAvailableTags();

        if (allTags == null || allTags.isEmpty()) {
            TextView emptyMessage = new TextView(this);
            emptyMessage.setText(R.string.no_tags_available);
            emptyMessage.setTextColor(Color.GRAY);
            emptyMessage.setTypeface(null, Typeface.ITALIC);
            emptyMessage.setPadding(0, 20, 0, 20);
            chipGroup.addView(emptyMessage);
            return;
        }

        for (RecipeTag tag : allTags) {
            chipGroup.addView(createTagChip(tag));
        }
    }

    private Chip createTagChip(RecipeTag tag) {
        Chip chip = new Chip(this);
        chip.setText(tag.getTagName());
        chip.setCheckable(true);
        chip.setClickable(true);

        // Pre-select if the recipe already has this tag
        if (selectedTagIds.contains(tag.getTagId())) {
            chip.setChecked(true);
        }

        chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (!selectedTagIds.contains(tag.getTagId())) {
                    selectedTagIds.add(tag.getTagId());
                }
            } else {
                selectedTagIds.remove(Integer.valueOf(tag.getTagId()));
            }
        });

        return chip;
    }

}
