package com.example.cookbook.presentation.view;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.cookbook.R;
import com.example.cookbook.application.Services;
import com.example.cookbook.presentation.model.RecipeViewModel;
import com.example.cookbook.presentation.controller.RecipeController;


public class ManageTagsActivity extends AppCompatActivity {
    private RecipeController controller;
    private EditText tagInput;
    private View btnSaveTag;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_tags);

        // Standard setup
        RecipeViewModel viewModel = new ViewModelProvider(this).get(RecipeViewModel.class);
        controller = Services.getRecipeController(this, viewModel);

        tagInput = findViewById(R.id.et_tag_name);
        btnSaveTag = findViewById(R.id.btn_save_tag);

        btnSaveTag.setOnClickListener(v -> {
            String name = tagInput.getText().toString().trim();
            if (!name.isEmpty()) {
                controller.createNewTag(name);
                Toast.makeText(this, "Tag '" + name + "' created!", Toast.LENGTH_SHORT).show();
                tagInput.setText(""); // Clear for next tag
            } else {
                tagInput.setError("Tag name cannot be empty");
            }
        });
    }
}
