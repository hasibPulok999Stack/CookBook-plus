package com.example.cookbook.presentation;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.cookbook.R;
import com.example.cookbook.application.RecipeViewModel;
import com.example.cookbook.business.Handler;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.persistence.RecipeDataAccess;
import com.example.cookbook.persistence.StubPersistance;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecipeViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Dependencies & ViewModel
        RecipeDataAccess db = new StubPersistance();
        Handler handler = new Handler(db);

        viewModel = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @Override
            public <T extends androidx.lifecycle.ViewModel> T create(Class<T> modelClass) {
                return (T) new RecipeViewModel(handler);
            }
        }).get(RecipeViewModel.class);

        // Setup UI Components
        LinearLayout container = findViewById(R.id.recipeListContainer);
        android.view.View mainView = findViewById(R.id.main);

        // Apply Window Insets
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        // Set up Static Click Listeners
        findViewById(R.id.fab_add).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, UnderConstructionActivity.class));
        });

        findViewById(R.id.btn_search_tag).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, UnderConstructionActivity.class));
        });

        // Observe Data from ViewModel
        viewModel.getRecipes().observe(this, recipes -> {
            if (container != null && recipes != null) {
                renderRecipes(container, recipes);
            }
        });

        // 5. Load Data
        viewModel.loadAllRecipes();
    }

    // Styling
    private void renderRecipes(LinearLayout container, List<Recipe> recipes) {
        container.removeAllViews();
        for (Recipe recipe : recipes) {
            Button recipeBtn = new Button(this);
            recipeBtn.setText(recipe.getName());

            recipeBtn.setBackgroundResource(R.drawable.recipe_button_selector);
            recipeBtn.setTextColor(Color.BLACK);
            recipeBtn.setTextSize(20);
            recipeBtn.setPadding(20, 20, 20, 20);
            recipeBtn.setTypeface(recipeBtn.getTypeface(), Typeface.BOLD);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, 30);
            recipeBtn.setLayoutParams(params);

            recipeBtn.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, RecipeDetailActivity.class);
                intent.putExtra("RECIPE_ID", recipe.getId());
                startActivity(intent);
            });

            container.addView(recipeBtn);
        }
    }
}