package com.example.cookbook.presentation;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbook.R;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.presentation.controller.RecipeController;
import com.example.cookbook.presentation.model.RecipeViewModel;
import com.example.cookbook.application.Services;
import com.example.cookbook.presentation.view.AddOrEditRecipeActivity;
import com.example.cookbook.presentation.adapter.RecipeAdapter;


import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecipeViewModel viewModel;
    private RecipeController controller;

    private RecyclerView recyclerView;
    private RecipeAdapter adapter;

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
        controller = Services.getRecipeController(this, viewModel);

        // UI references
        recyclerView = findViewById(R.id.recipeRecyclerView); // Matches your new XML ID
        listHeader = findViewById(R.id.listHeader);
        emptyMessage = findViewById(R.id.tv_empty_message);
        btnAddMore = findViewById(R.id.btn_add_more);
        searchView = findViewById(R.id.searchView);
        View mainView = findViewById(R.id.main);

        setupRecyclerView();

        // Apply Window Insets
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        btnAddMore.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddOrEditRecipeActivity.class))
        );

        setupSearchView();

        // Observe recipe list: Now we just pass data to the adapter
        viewModel.getRecipes().observe(this, this::handleRecipeUpdate);

        setupFilterButtons();
        refreshCurrentList();
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Pass a lambda to the adapter to handle clicks via the controller
        adapter = new RecipeAdapter(recipeId ->
                controller.openRecipeDetail(this, recipeId)
        );

        recyclerView.setAdapter(adapter);
    }

    private void handleRecipeUpdate(List<Recipe> recipes) {
        if (recipes == null || recipes.isEmpty()) {
            emptyMessage.setVisibility(View.VISIBLE);
            emptyMessage.setText(isShowingFavorites ? "No favorite recipes" : "No recipes found.");
            adapter.setRecipes(null);
        } else {
            emptyMessage.setVisibility(View.GONE);
            adapter.setRecipes(recipes);
        }
    }


    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                controller.search(query, isShowingFavorites);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                controller.search(newText, isShowingFavorites);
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

    @Override
    protected void onResume() {
        super.onResume();
        searchView.setQuery("", false);
        searchView.clearFocus();
        refreshCurrentList();
    }
}