package com.example.cookbook.presentation;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.RelativeLayout;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.cookbook.R;
import com.example.cookbook.application.CookBookApplication;
import com.example.cookbook.application.RecipeViewModel;
import com.example.cookbook.business.RecipeServices;
import com.example.cookbook.models.Recipe;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecipeViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Dependencies & ViewModel
        RecipeServices recipeServices = CookBookApplication.getRecipeServices();

        viewModel = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @Override
            public <T extends androidx.lifecycle.ViewModel> T create(Class<T> modelClass) {
                return (T) new RecipeViewModel(recipeServices);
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
            startActivity(new Intent(MainActivity.this, AddRecipeActivity.class));
        });

        // Observe Data from ViewModel
        viewModel.getRecipes().observe(this, recipes -> {
            if (container != null && recipes != null) {
                renderRecipes(container, recipes);
            }
        });

        // Load Data
        viewModel.loadAllRecipes();

        // Work with "favorite" toggler
        androidx.appcompat.widget.AppCompatButton btnAll = findViewById(R.id.btn_all_recipes);
        androidx.appcompat.widget.AppCompatButton btnFavs = findViewById(R.id.btn_favorites_filter);
        TextView listHeader = findViewById(R.id.listHeader);

        int activeColor = Color.parseColor("#98D8B9");
        int inactiveColor = Color.TRANSPARENT;

        btnAll.setOnClickListener(v -> {
            viewModel.loadAllRecipes();
            listHeader.setText("All Items");

            // Corrected color setting for AppCompatButtons
            btnAll.setBackgroundColor(activeColor);
            btnFavs.setBackgroundColor(inactiveColor);
        });

        btnFavs.setOnClickListener(v -> {
            viewModel.loadFavoriteRecipes();
            listHeader.setText("Favorites");

            // Corrected color setting for AppCompatButtons
            btnFavs.setBackgroundColor(activeColor);
            btnAll.setBackgroundColor(inactiveColor);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.loadAllRecipes();

            // Reset the UI toggle state to "All Items" to match the data load
            TextView listHeader = findViewById(R.id.listHeader);
            if (listHeader != null) {
                listHeader.setText("All Items");
            }

            // Reset button colors to show "All Recipes" as active
            androidx.appcompat.widget.AppCompatButton btnAll = findViewById(R.id.btn_all_recipes);
            androidx.appcompat.widget.AppCompatButton btnFavs = findViewById(R.id.btn_favorites_filter);
            if (btnAll != null && btnFavs != null) {
                btnAll.setBackgroundColor(Color.parseColor("#98D8B9"));
                btnFavs.setBackgroundColor(Color.TRANSPARENT);
            }
        }
    }

    // Styling
    private void renderRecipes(LinearLayout container, List<Recipe> recipes) {
        container.removeAllViews();
        for (Recipe recipe : recipes) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);

            card.setBackgroundResource(R.drawable.recipe_button_selector);

            card.setClickable(true);
            card.setFocusable(true);

            card.setPadding(40, 40, 40, 40);

            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            cardParams.setMargins(0, 0, 0, 40);
            card.setLayoutParams(cardParams);

            // Create the Title
            TextView title = new TextView(this);
            title.setText(recipe.getName());
            title.setTextSize(24); // Use float, not '24sp' to avoid errors
            title.setTypeface(null, Typeface.BOLD);
            title.setTextColor(Color.BLACK);
            card.addView(title);

            // Create the Stats Row (Prep Time and Serves)
            RelativeLayout statsRow = new RelativeLayout(this);
            statsRow.setPadding(0, 20, 0, 0);

            // Cooking time
            TextView prep = new TextView(this);
            prep.setText("Prep Time : " + recipe.getCookingTime() + "mins");
            prep.setTypeface(null, Typeface.ITALIC);

            // Serving
            TextView serves = new TextView(this);
            serves.setText("Serves " + recipe.getServings());
            RelativeLayout.LayoutParams servesParams = new RelativeLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            servesParams.addRule(RelativeLayout.ALIGN_PARENT_END);
            serves.setLayoutParams(servesParams);

            statsRow.addView(prep);
            statsRow.addView(serves);
            card.addView(statsRow);

            // Navigation Logic
            card.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, RecipeDetailActivity.class);
                intent.putExtra("RECIPE_ID", recipe.getId());
                startActivity(intent);
            });

            container.addView(card);
        }
    }
}
