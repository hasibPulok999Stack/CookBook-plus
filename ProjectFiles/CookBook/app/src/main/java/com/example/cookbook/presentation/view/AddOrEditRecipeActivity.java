package com.example.cookbook.presentation.view;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbook.R;
import com.example.cookbook.application.Services;
import com.example.cookbook.DataTransferObject.RawIngredientData;
import com.example.cookbook.exceptions.InvalidInputException;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.models.Unit;
import com.example.cookbook.presentation.InputValidation.IngredientInputValidator;
import com.example.cookbook.presentation.InputValidation.RecipeInputValidator;
import com.example.cookbook.presentation.adapter.IngredientPreviewAdapter;
import com.example.cookbook.presentation.constants.ViewConstants;
import com.example.cookbook.presentation.controller.AddOrEditRecipeController;
import com.example.cookbook.presentation.model.RecipeViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity for adding a new recipe or editing an existing one.
 * Manages input fields, ingredient list preview, and tag selection.
 */
public class AddOrEditRecipeActivity extends AppCompatActivity {

    private RecipeViewModel viewModel;
    private AddOrEditRecipeController controller;

    private EditText etName, etPrepTime, etServings, etInstructions;
    private EditText etIngredientName, etIngredientQty;
    private Spinner unitSpinner;
    private ChipGroup chipGroup;
    private AppCompatButton btnSave;

    private IngredientPreviewAdapter ingredientAdapter;
    private final List<Integer> selectedTagIds = new ArrayList<>();
    private int recipeId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_recipe);

        initializeDependencies();
        initViews();
        setupUnitSpinner();
        setupRecyclerView();
        setupObservers();
        initActionListeners();

        handleIntentData();
    }

    private void initializeDependencies() {
        viewModel = new ViewModelProvider(this).get(RecipeViewModel.class);
        controller = Services.getAddRecipeController(this, viewModel);
    }

    private void initViews() {
        etName = findViewById(R.id.et_recipe_name);
        etPrepTime = findViewById(R.id.et_prep_time);
        etServings = findViewById(R.id.et_servings);
        etInstructions = findViewById(R.id.et_instructions);
        etIngredientName = findViewById(R.id.et_ingredient_name);
        etIngredientQty = findViewById(R.id.et_ingredient_qty);
        unitSpinner = findViewById(R.id.spinner_unit);
        chipGroup = findViewById(R.id.cg_tags);
        btnSave = findViewById(R.id.btn_save_recipe);
    }

    private void initActionListeners() {
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_add_ingredient).setOnClickListener(v -> handleAddIngredient());
        btnSave.setOnClickListener(v -> handleSaveRecipe());
    }

    private void handleIntentData() {
        recipeId = getIntent().getIntExtra(ViewConstants.EXTRA_RECIPE_ID, -1);
        if (recipeId != -1) {
            controller.loadRecipeForEditing(recipeId);
            btnSave.setText(R.string.update_recipe);
        } else {
            refreshTagChips();
        }
    }

    private void handleAddIngredient() {
        String name = etIngredientName.getText().toString().trim();
        String qty = etIngredientQty.getText().toString().trim();
        String selectedUnitName = unitSpinner.getSelectedItem().toString();

        Unit selectedUnit = findUnitByName(selectedUnitName);

        try {
            IngredientInputValidator.validate(name, qty, selectedUnit);
            viewModel.addIngredient(new RawIngredientData(name, qty, selectedUnit));
            clearIngredientFields();
        } catch (InvalidInputException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void handleSaveRecipe() {
        String name = etName.getText().toString().trim();
        List<RawIngredientData> ingredients = viewModel.getIngredients().getValue();
        String instructions = etInstructions.getText().toString().trim();
        String prepTime = etPrepTime.getText().toString().trim();
        String servings = etServings.getText().toString().trim();

        if (ingredients == null) ingredients = new ArrayList<>();

        try {
            RecipeInputValidator.validate(name, ingredients, instructions, prepTime, servings);
            controller.handleSave(name, ingredients, instructions, prepTime, servings, selectedTagIds);
        } catch (InvalidInputException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void setupObservers() {
        viewModel.getSelectedRecipe().observe(this, this::populateFieldsFromRecipe);

        viewModel.getIngredients().observe(this, newList -> {
            if (newList != null) ingredientAdapter.updateData(newList);
        });

        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                viewModel.clearError();
            }
        });

        viewModel.getSaveSuccess().observe(this, success -> {
            if (success) {
                viewModel.setSaveSuccess(false);
                Toast.makeText(this, ViewConstants.TOAST_RECIPE_SAVED_SUCCESS, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void populateFieldsFromRecipe(Recipe recipe) {
        if (recipe == null) return;

        etName.setText(recipe.getName());
        etPrepTime.setText(String.valueOf(recipe.getCookingTime()));
        etServings.setText(String.valueOf(recipe.getServings()));
        etInstructions.setText(recipe.getInstructions());

        selectedTagIds.clear();
        for (RecipeTag tag : recipe.getRecipeTags()) {
            selectedTagIds.add(tag.getTagId());
        }
        refreshTagChips();
    }

    private void setupUnitSpinner() {
        List<String> unitNames = new ArrayList<>();
        unitNames.add(ViewConstants.PROMPT_SELECT_UNIT);
        for (Unit u : Unit.values()) {
            unitNames.add(u.name());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, unitNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        unitSpinner.setAdapter(adapter);
    }

    private void setupRecyclerView() {
        RecyclerView rv = findViewById(R.id.rv_ingredients_preview);
        rv.setLayoutManager(new LinearLayoutManager(this));
        ingredientAdapter = new IngredientPreviewAdapter(new ArrayList<>(), position -> viewModel.removeIngredient(position));
        rv.setAdapter(ingredientAdapter);
    }

    private void refreshTagChips() {
        chipGroup.removeAllViews();
        List<RecipeTag> allTags = controller.getAvailableTags();

        if (allTags == null || allTags.isEmpty()) {
            displayNoTagsMessage();
            return;
        }

        for (RecipeTag tag : allTags) {
            chipGroup.addView(createTagChip(tag));
        }
    }

    private void displayNoTagsMessage() {
        TextView emptyMessage = new TextView(this);
        emptyMessage.setText(R.string.no_tags_available);
        emptyMessage.setTextColor(Color.GRAY);
        emptyMessage.setTypeface(null, Typeface.ITALIC);
        emptyMessage.setPadding(0, 20, 0, 20);
        chipGroup.addView(emptyMessage);
    }

    private Chip createTagChip(RecipeTag tag) {
        Chip chip = new Chip(this);
        chip.setText(tag.getTagName());
        chip.setCheckable(true);
        chip.setClickable(true);
        chip.setChecked(selectedTagIds.contains(tag.getTagId()));

        chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (!selectedTagIds.contains(tag.getTagId())) selectedTagIds.add(tag.getTagId());
            } else {
                selectedTagIds.remove(Integer.valueOf(tag.getTagId()));
            }
        });
        return chip;
    }

    private Unit findUnitByName(String name) {
        for (Unit u : Unit.values()) {
            if (u.name().equals(name)) return u;
        }
        return null;
    }

    private void clearIngredientFields() {
        etIngredientName.setText("");
        etIngredientQty.setText("");
        unitSpinner.setSelection(0);
        etIngredientName.requestFocus();
    }
}
