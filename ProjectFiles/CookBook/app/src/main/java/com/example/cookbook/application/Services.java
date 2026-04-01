package com.example.cookbook.application;

import android.content.Context;
import com.example.cookbook.business.RecipeManager;
import com.example.cookbook.business.services.*;
import com.example.cookbook.business.usecases.*;
import com.example.cookbook.persistence.RealDB.DatabaseHelper;
import com.example.cookbook.persistence.RealDB.SQLiteRecipePersistence;
import com.example.cookbook.persistence.RealDB.SQLiteRecipeTagPersistence;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;
import com.example.cookbook.persistence.interfaces.RecipeTagDataAccess;
import com.example.cookbook.presentation.controller.AddOrEditRecipeController;
import com.example.cookbook.presentation.controller.RecipeController;
import com.example.cookbook.presentation.controller.RecipeTagController;
import com.example.cookbook.presentation.model.RecipeViewModel;
import com.example.cookbook.presentation.view.ManageTagsActivity;


public class Services {
    private static RecipeManager recipeManager = null;

    private Services() {
        // Factory class
    }

    /**
     * Wires the application stack. This is the COMPOSITION ROOT.
     * Switch between Stub and SQLite here by changing the implementation classes.
     */
    public static synchronized RecipeManager getRecipeManager(Context context) {
        if (recipeManager == null) {
            // 1. Composition: Build the Persistence Layer
            DatabaseHelper dbHelper = new DatabaseHelper(context.getApplicationContext());
            RecipeDataAccess recipeDB = new SQLiteRecipePersistence(dbHelper);
            RecipeTagDataAccess tagDB = new SQLiteRecipeTagPersistence(dbHelper);

            // 2. Composition: Build the Business Services
            RecipeServices recipeServices = new RecipeServices(recipeDB);
            RecipeTagServices tagServices = new RecipeTagServices(recipeDB, tagDB);
            FavoriteServices favoriteServices = new FavoriteServices(recipeDB);
            SearchServices searchServices = new SearchServices(recipeDB);
            FilterServices filterServices = new FilterServices(recipeDB);

            // 3. Composition: Build the Use Cases
            GetFilteredRecipesUseCase filteredRecipesUseCase = new GetFilteredRecipesUseCase(searchServices, filterServices);
            CreateRecipeWithTagsUseCase createRecipeWithTagsUseCase = new CreateRecipeWithTagsUseCase(recipeServices, tagServices);
            UpdateRecipeWithTagsUseCase updateRecipeWithTagsUseCase = new UpdateRecipeWithTagsUseCase(recipeServices, tagServices);

            // 4. Injection: Wire everything into the Manager
            recipeManager = new RecipeManager(
                    recipeServices,
                    tagServices,
                    favoriteServices,
                    filteredRecipesUseCase,
                    createRecipeWithTagsUseCase,
                    updateRecipeWithTagsUseCase
            );
        }
        return recipeManager;
    }

    /**
     * NEW: Factory method for the Main RecipeController.
     * This "Injects" the Manager into the Controller.
     */
    public static RecipeController getRecipeController(Context context, RecipeViewModel viewModel) {
        // We get the manager and 'push' it into the controller constructor
        return new RecipeController(getRecipeManager(context), viewModel);
    }

    /**
     * NEW: Factory method for the AddRecipeController.
     */
    public static AddOrEditRecipeController getAddRecipeController(Context context, RecipeViewModel viewModel) {
        // This decouples the AddActivity from the RecipeManager directly
        return new AddOrEditRecipeController(getRecipeManager(context), viewModel);
    }

    /**
     * NEW: Factory method for the Tag Management Controller.
     */
    public static RecipeTagController getRecipeTagController(Context context, RecipeViewModel viewModel) {
        return new RecipeTagController(getRecipeManager(context), viewModel);
    }
}
