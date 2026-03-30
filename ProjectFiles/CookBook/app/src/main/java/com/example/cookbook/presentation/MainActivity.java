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
    private List<Integer> selectedTags = new ArrayList<>();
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
                controller.openManageTags(this)
        );

        btnFilter.setOnClickListener(v -> showTagDropdown());
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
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
                controller.search(query, isShowingFavorites, selectedTags);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                controller.search(newText, isShowingFavorites, selectedTags);
                return true;
            }
        });
    }

    private void showTagDropdown() {
        List<String> tagNamesList = controller.getAvailableTagNames();
        if (tagNamesList == null || tagNamesList.isEmpty()) {
            Toast.makeText(this, "No tags available", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] tagNames = tagNamesList.toArray(new String[0]);
        boolean[] checkedItems = new boolean[tagNames.length];
        List<Integer> tempSelectedTags = new ArrayList<>(selectedTags);

        for (int i = 0; i < tagNames.length; i++) {
            int tagId = controller.getTagIdAt(i);
            checkedItems[i] = tempSelectedTags.contains(tagId);
        }

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Filter by Tags")
                .setMultiChoiceItems(tagNames, checkedItems, (dialog, which, isChecked) -> {
                    int tagId = controller.getTagIdAt(which);
                    if (isChecked) {
                        if (!tempSelectedTags.contains(tagId)) tempSelectedTags.add(tagId);
                    } else {
                        tempSelectedTags.remove(Integer.valueOf(tagId));
                    }
                })
                .setPositiveButton("Apply", (dialog, which) -> {
                    selectedTags.clear();
                    selectedTags.addAll(tempSelectedTags);
                    controller.search(searchView.getQuery().toString(), isShowingFavorites, selectedTags);
                    updateFilterIndicator();
                })
                .setNegativeButton("Clear All", (dialog, which) -> {
                    selectedTags.clear();
                    controller.search(searchView.getQuery().toString(), isShowingFavorites, selectedTags);
                    updateFilterIndicator();
                })
                .setNeutralButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void setupFilterButtons() {
        View btnAll = findViewById(R.id.btn_all_recipes);
        View btnFavs = findViewById(R.id.btn_favorites_filter);

        btnAll.setOnClickListener(v -> {
            isShowingFavorites = false;
            controller.search(searchView.getQuery().toString(), isShowingFavorites, selectedTags);
            updateFilterUI();
        });

        btnFavs.setOnClickListener(v -> {
            isShowingFavorites = true;
            controller.search(searchView.getQuery().toString(), isShowingFavorites, selectedTags);
            updateFilterUI();
        });
    }

    private void refreshCurrentList() {
        controller.search(searchView.getQuery().toString(), isShowingFavorites, selectedTags);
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
            filterActiveIndicator.setVisibility(selectedTags.isEmpty() ? View.GONE : View.VISIBLE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        searchView.clearFocus();
        refreshCurrentList();
    }
}
