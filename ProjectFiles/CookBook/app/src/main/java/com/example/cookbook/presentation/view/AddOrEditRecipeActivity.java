package com.example.cookbook.presentation.view;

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

        AppCompatButton btnAddIngredient = findViewById(R.id.btn_add_ingredient);
        AppCompatButton btnSave = findViewById(R.id.btn_save_recipe);
        ImageButton btnBack = findViewById(R.id.btn_back);

        // Setup UI components
        setupUnitSpinner();
        setupRecyclerView();
        setupTagSelection();

        viewModel.getSelectedRecipe().observe(this, recipe -> {
                    if (recipe != null) {
                        etName.setText(recipe.getName());
                        etPrepTime.setText(String.valueOf(recipe.getCookingTime()));
                        etServings.setText(String.valueOf(recipe.getServings()));
                        etInstructions.setText(recipe.getInstructions());

                        // Note: Ingredients are handled by the observer inside setupRecyclerView()
                    }
        });

        // 3. Click Listeners
        btnBack.setOnClickListener(v -> finish());

        btnAddIngredient.setOnClickListener(v -> {
            String name = etIngredientName.getText().toString().trim();
            String qty = etIngredientQty.getText().toString().trim();
            String selectedText = unitSpinner.getSelectedItem().toString();

            Unit selectedUnit = null;
            for (Unit u : Unit.values()) {
                if (u.name().equals(selectedText)) { // Tip: Use u.name() to match your spinner setup
                    selectedUnit = u;
                    break;
                }
            }

            if (selectedUnit != null) {
                RawIngredientData newItem = new RawIngredientData(name, qty, selectedUnit);

                // BEST DESIGN: Tell the ViewModel to add it.
                // The ViewModel will notify the observer, which updates the adapter.
                viewModel.addIngredient(newItem);

                // Clear UI
                etIngredientName.setText("");
                etIngredientQty.setText("");
                unitSpinner.setSelection(0);
                etIngredientName.requestFocus();
            } else {
                Toast.makeText(this, "Please select a valid unit", Toast.LENGTH_SHORT).show();
            }
        });

        btnSave.setOnClickListener(v -> {
            String errorMessage = controller.handleSave(
                    etName.getText().toString().trim(),
                    viewModel.getIngredients().getValue(),
                    etInstructions.getText().toString().trim(),
                    etPrepTime.getText().toString().trim(),
                    etServings.getText().toString().trim(),
                    selectedTagIds
            );

            if (errorMessage == null) {
                Toast.makeText(this, "Recipe Saved Successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
            }
        });

        int recipeId = getIntent().getIntExtra("RECIPE_ID", -1);
        if (recipeId != -1) {
            // Controller will fetch the recipe and populate the ViewModel
            controller.loadRecipeForEditing(recipeId);

            // You might want to update the Button text to "Update Recipe"
            btnSave.setText(R.string.update_recipe);
        }
    }

    private void setupRecyclerView() {
        RecyclerView rv = findViewById(R.id.rv_ingredients_preview);
        rv.setLayoutManager(new LinearLayoutManager(this));

        // Initialize the adapter with an empty list first
        ingredientAdapter = new IngredientPreviewAdapter(new ArrayList<>(), position -> {
            // 1. Activity catches the click from the Adapter
            // 2. Activity tells the ViewModel to handle the data change
            viewModel.removeIngredient(position);
        });

        // OBSERVE: Whenever the ViewModel list changes, the UI reacts
        viewModel.getIngredients().observe(this, newList -> {
            ingredientAdapter.updateData(newList);
        });
    }

    private void setupUnitSpinner() {
        // Build list for spinner starting with a prompt
        List<String> unitNames = new ArrayList<>();
        unitNames.add("Select Unit"); // Match your Validator constant
        for (Unit u : Unit.values()) {
            unitNames.add(u.name());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, unitNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        unitSpinner.setAdapter(adapter);
    }


    private void setupTagSelection() {
        ChipGroup chipGroup = findViewById(R.id.cg_tags);
        List<RecipeTag> allTags = controller.getAvailableTags();

        if (allTags == null || allTags.isEmpty()) {
            TextView emptyMessage = new TextView(this);

            // Fix: Use the String Resource ID instead of a "hardcoded" string
            emptyMessage.setText(R.string.no_tags_available);

            emptyMessage.setTextColor(Color.GRAY);

            // Fix: This is the correct way to set Italics
            emptyMessage.setTypeface(null, Typeface.ITALIC);

            emptyMessage.setPadding(0, 20, 0, 20);
            chipGroup.addView(emptyMessage);
            return;
        }

        for (RecipeTag tag : allTags) {
            // We extracted the logic into createTagChip()
            chipGroup.addView(createTagChip(tag));
        }
    }

    // This addresses the "Extract method" warning
    private Chip createTagChip(RecipeTag tag) {
        Chip chip = new Chip(this);
        chip.setText(tag.getTagName());
        chip.setCheckable(true);
        chip.setClickable(true);

        chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectedTagIds.add(tag.getTagId());
            } else {
                selectedTagIds.remove(Integer.valueOf(tag.getTagId()));
            }
        });

        return chip;
    }

}