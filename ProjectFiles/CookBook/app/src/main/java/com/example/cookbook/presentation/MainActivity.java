package com.example.cookbook.presentation;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.lifecycle.ViewModelProvider;

import com.example.cookbook.R;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.presentation.controller.RecipeController;
import com.example.cookbook.presentation.model.RecipeViewModel;
import com.example.cookbook.application.Services;
import com.example.cookbook.presentation.view.AddOrEditRecipeActivity;
import com.example.cookbook.presentation.adapter.RecipeAdapter;
import com.example.cookbook.presentation.view.ManageTagsActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecipeViewModel viewModel;
    private RecipeController controller;

    private RecyclerView recyclerView;
    private RecipeAdapter adapter;

    private TextView listHeader;
    private TextView emptyMessage;
    private View btnAddMore;
    private View btnManageTags;
    private SearchView searchView;
    private boolean isShowingFavorites = false;
    private ImageButton btnFilter;
    private View filterActiveIndicator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        viewModel = new ViewModelProvider(this).get(RecipeViewModel.class);
        controller = Services.getRecipeController(this, viewModel);

        initViews();
        setupRecyclerView();
        setupSearchView();
        setupFilterButtons();

        viewModel.getRecipes().observe(this, this::handleRecipeUpdate);

        refreshCurrentList();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recipeRecyclerView);
        listHeader = findViewById(R.id.listHeader);
        emptyMessage = findViewById(R.id.tv_empty_message);
        btnAddMore = findViewById(R.id.btn_add_more);
        btnManageTags = findViewById(R.id.btn_manage_tags);
        searchView = findViewById(R.id.searchView);
        btnFilter = findViewById(R.id.btn_filter);
        filterActiveIndicator = findViewById(R.id.filter_active_indicator);

        View mainView = findViewById(R.id.main);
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

        btnManageTags.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ManageTagsActivity.class))
        );

        btnFilter.setOnClickListener(v -> showTagDropdown());
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecipeAdapter(recipeId -> {
            Intent intent = new Intent(MainActivity.this, com.example.cookbook.presentation.view.RecipeDetailActivity.class);
            intent.putExtra("RECIPE_ID", recipeId);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);
    }

    private void handleRecipeUpdate(List<Recipe> recipes) {
        if (recipes == null || recipes.isEmpty()) {
            emptyMessage.setVisibility(View.VISIBLE);

            // Check Controller for tags instead of local list
            boolean hasTags = !controller.getCurrentSelectedTagNames().isEmpty();
            boolean hasQuery = !searchView.getQuery().toString().isEmpty();

            if (hasTags || hasQuery) {
                emptyMessage.setText("No recipes match your search/filters.");
            } else {
                emptyMessage.setText(isShowingFavorites ? "No favorite recipes yet." : "Your cookbook is empty!");
            }
            adapter.setRecipes(new ArrayList<>());
        } else {
            emptyMessage.setVisibility(View.GONE);
            adapter.setRecipes(recipes);
        }
    }

    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchView.clearFocus();
                // Pass null for tags; let the Controller use its internal currentSelectedTagIds
                controller.search(query, isShowingFavorites, null);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                controller.search(newText, isShowingFavorites, null);
                return true;
            }
        });
    }

    private void showTagDropdown() {
        // 1. Get ONLY names from the controller
        List<String> allTagNames = controller.getAvailableTagNames();
        if (allTagNames == null || allTagNames.isEmpty()) {
            Toast.makeText(this, "No tags available", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] nameArray = allTagNames.toArray(new String[0]);
        boolean[] checkedItems = new boolean[nameArray.length];

        // 2. Track selected NAMES instead of IDs in the UI layer
        List<String> tempSelectedNames = controller.getCurrentSelectedTagNames();

        for (int i = 0; i < nameArray.length; i++) {
            checkedItems[i] = tempSelectedNames.contains(nameArray[i]);
        }

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Filter by Tags")
                .setMultiChoiceItems(nameArray, checkedItems, (dialog, which, isChecked) -> {
                    String tagName = nameArray[which];
                    if (isChecked) {
                        if (!tempSelectedNames.contains(tagName)) tempSelectedNames.add(tagName);
                    } else {
                        tempSelectedNames.remove(tagName);
                    }
                })
                .setPositiveButton("Apply", (dialog, which) -> {
                    // 3. Send names to the controller. Let the Controller find the IDs.
                    controller.updateTagFiltersByNames(tempSelectedNames);
                    // The controller will then trigger a new search internally.
                    updateFilterIndicator();
                })
                .setNegativeButton("Clear All", (dialog, which) -> {
                    controller.updateTagFiltersByNames(new ArrayList<>());
                    updateFilterIndicator();
                })
                .show();
    }

    private void setupFilterButtons() {
        View btnAll = findViewById(R.id.btn_all_recipes);
        View btnFavs = findViewById(R.id.btn_favorites_filter);

        btnAll.setOnClickListener(v -> {
            isShowingFavorites = false;
            controller.search(searchView.getQuery().toString(), isShowingFavorites, null);
            updateFilterUI();
        });

        btnFavs.setOnClickListener(v -> {
            isShowingFavorites = true;
            controller.search(searchView.getQuery().toString(), isShowingFavorites, null);
            updateFilterUI();
        });
    }

    private void refreshCurrentList() {
        controller.search(searchView.getQuery().toString(), isShowingFavorites, null);
        updateFilterUI();
        updateFilterIndicator();
    }

    private void updateFilterUI() {
        int activeColor = Color.parseColor("#98D8B9");
        int inactiveColor = Color.TRANSPARENT;

        listHeader.setText(isShowingFavorites ? "Favorites" : "All Recipes");
        findViewById(R.id.btn_favorites_filter).setBackgroundColor(isShowingFavorites ? activeColor : inactiveColor);
        findViewById(R.id.btn_all_recipes).setBackgroundColor(isShowingFavorites ? inactiveColor : activeColor);

        btnAddMore.setVisibility(isShowingFavorites ? View.GONE : View.VISIBLE);
    }

    private void updateFilterIndicator() {
        if (filterActiveIndicator != null) {
            boolean hasFilters = !controller.getCurrentSelectedTagNames().isEmpty();
            filterActiveIndicator.setVisibility(hasFilters ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        searchView.clearFocus();
        refreshCurrentList();
    }
}
