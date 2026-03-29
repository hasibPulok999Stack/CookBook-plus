package com.example.cookbook.application;

import android.content.Context;
import com.example.cookbook.business.RecipeManager;
import com.example.cookbook.persistence.RealDB.DatabaseHelper;
import com.example.cookbook.persistence.RealDB.SQLiteRecipePersistence;
import com.example.cookbook.persistence.RealDB.SQLiteRecipeTagPersistence;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;
import com.example.cookbook.persistence.interfaces.RecipeTagDataAccess;
import com.example.cookbook.presentation.controller.AddOrEditRecipeController;
import com.example.cookbook.presentation.controller.RecipeController;
import com.example.cookbook.presentation.model.RecipeViewModel;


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

            // 2. Injection: Wire the Persistence into the Business Facade
            // The Manager will then internally wire the Services and Use Cases.
            recipeManager = new RecipeManager(recipeDB, tagDB);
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
}
