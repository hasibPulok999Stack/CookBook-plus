package com.example.cookbook.presentation;


import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.cookbook.R;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.presentation.controller.RecipeController;
import com.example.cookbook.presentation.model.RecipeViewModel;
import com.example.cookbook.application.CookBookApplication;

import java.util.List;


public class MainActivity extends AppCompatActivity {

    private RecipeViewModel viewModel;
    private RecipeController controller;

    private LinearLayout container;
    private TextView listHeader;
    private TextView emptyMessage;
    private View btnAddMore;
    private SearchView searchView;
    private boolean isShowingFavorites = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Initialize MVC components
        viewModel = new RecipeViewModel();
        controller = new RecipeController(CookBookApplication.getRecipeServices(), viewModel);

        // UI references
        container = findViewById(R.id.recipeListContainer);
        listHeader = findViewById(R.id.listHeader);
        emptyMessage = findViewById(R.id.tv_empty_message);
        btnAddMore = findViewById(R.id.btn_add_more);
        searchView = findViewById(R.id.searchView);
        android.view.View mainView = findViewById(R.id.main);

        // Apply Window Insets
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        // Add button (replaces FAB)
        btnAddMore.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, com.example.cookbook.presentation.view.AddRecipeActivity.class))
                );

        // Initialize Search functionality
        setupSearchView();

        // Observe recipe list
        viewModel.getRecipes().observe(this, this::renderRecipes);

        // Setup filter buttons
        setupFilterButtons();

        // Load recipes initially
        refreshCurrentList();
    }

    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                controller.searchRecipesByName(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.trim().isEmpty()) {
                    refreshCurrentList();
                } else {
                    controller.searchRecipesByName(newText);
                }
                return true;
            }
        });
    }

    private void setupFilterButtons() {
        androidx.appcompat.widget.AppCompatButton btnAll = findViewById(R.id.btn_all_recipes);
        androidx.appcompat.widget.AppCompatButton btnFavs = findViewById(R.id.btn_favorites_filter);

        btnAll.setOnClickListener(v -> {
            isShowingFavorites = false;
            searchView.setQuery("", false);
            searchView.clearFocus();
            refreshCurrentList();
        });

        btnFavs.setOnClickListener(v -> {
            isShowingFavorites = true;
            searchView.setQuery("", false);
            searchView.clearFocus();
            refreshCurrentList();
        });
    }

    private void refreshCurrentList() {
        androidx.appcompat.widget.AppCompatButton btnAll = findViewById(R.id.btn_all_recipes);
        androidx.appcompat.widget.AppCompatButton btnFavs = findViewById(R.id.btn_favorites_filter);

        int activeColor = Color.parseColor("#98D8B9");
        int inactiveColor = Color.TRANSPARENT;

        if (isShowingFavorites) {
            controller.loadFavoriteRecipes();
            listHeader.setText("Favorites");
            btnFavs.setBackgroundColor(activeColor);
            btnAll.setBackgroundColor(inactiveColor);
            btnAddMore.setVisibility(View.GONE);
        } else {
            controller.loadAllRecipes();
            listHeader.setText("All Recipes");
            btnAll.setBackgroundColor(activeColor);
            btnFavs.setBackgroundColor(inactiveColor);
            btnAddMore.setVisibility(View.VISIBLE);
        }
    }

    // Rendering logic: View only, no business logic

    private void renderRecipes(List<Recipe> recipes) {
        container.removeAllViews();
        
        if (recipes == null || recipes.isEmpty()) {
            if (isShowingFavorites) {
                emptyMessage.setText("No favorite recipes yet!");
                emptyMessage.setVisibility(View.VISIBLE);
            } else {
                emptyMessage.setText("No recipes found.");
                emptyMessage.setVisibility(View.VISIBLE);
            }
        } else {
            emptyMessage.setVisibility(View.GONE);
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

                // Title
                TextView title = new TextView(this);
                title.setText(recipe.getName());
                title.setTextSize(24);
                title.setTypeface(null, Typeface.BOLD);
                title.setTextColor(Color.BLACK);
                card.addView(title);

                // Stats row
                RelativeLayout statsRow = new RelativeLayout(this);
                statsRow.setPadding(0, 20, 0, 0);

                TextView prep = new TextView(this);
                prep.setText("Prep Time : " + recipe.getCookingTime() + "mins");
                prep.setTypeface(null, Typeface.ITALIC);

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

                // Navigate to detail via controller
                card.setOnClickListener(v ->
                controller.openRecipeDetail(this, recipe.getId())
                    );

                container.addView(card);
            }
        }
    }
    @Override
    protected void onResume() {
        super.onResume();
        // Clear search and refresh list when returning to this screen
        searchView.setQuery("", false);
        searchView.clearFocus();
        refreshCurrentList();
    }

}
