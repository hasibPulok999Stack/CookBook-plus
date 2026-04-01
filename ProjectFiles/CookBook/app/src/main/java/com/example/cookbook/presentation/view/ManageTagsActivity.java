package com.example.cookbook.presentation.view;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.cookbook.R;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbook.exceptions.InvalidInputException;
import com.example.cookbook.presentation.InputValidation.RecipeTagInputValidator;
import com.example.cookbook.presentation.adapter.TagAdapter;
import com.example.cookbook.application.Services;
import com.example.cookbook.presentation.controller.RecipeTagController;
import com.example.cookbook.presentation.model.RecipeViewModel;
import com.example.cookbook.presentation.controller.RecipeController;


public class ManageTagsActivity extends AppCompatActivity {
    private RecipeTagController tagController;
    private RecipeViewModel viewModel;
    private EditText tagInput;
    private RecyclerView recyclerView;
    private TagAdapter adapter;
    private ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_tags);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(RecipeViewModel.class);
        tagController = Services.getRecipeTagController(this, viewModel);

        setupRecyclerView();
        setupObservers();

        tagInput = findViewById(R.id.et_tag_name);
        findViewById(R.id.btn_save_tag).setOnClickListener(v -> saveTag());

        tagController.refreshTags();
    }

    private void setupObservers() {
        // Observe the data list
        viewModel.getAvailableTags().observe(this, tags -> {
            adapter.setTags(tags);
        });

        // NEW: Observe errors from the "Fortress" logic
        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                // This shows messages like "Tag name too long" or "Database error"
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                // CRITICAL: Clear the error so it doesn't pop up again on rotation
                viewModel.clearError();
            }
        });
    }

    private void setupRecyclerView() {
        recyclerView = findViewById(R.id.rv_tags_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new TagAdapter(tagId -> {
            tagController.deleteTag(tagId);
        });
        recyclerView.setAdapter(adapter);
    }

    private void saveTag() {
        String name = tagInput.getText().toString().trim();

        try {
            RecipeTagInputValidator.validate(name);
            tagController.createNewTag(name);
            tagInput.setText("");
            tagInput.setError(null);
        } catch (InvalidInputException e) {
            tagInput.setError(e.getMessage());
            tagInput.requestFocus();
        }
    }
}
