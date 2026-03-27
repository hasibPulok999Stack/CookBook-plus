//package com.example.cookbook.application;

import android.app.Application;
import com.example.cookbook.business.RecipeManager;

public class CookBookApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        // Trigger the initial wiring
        Services.getRecipeManager(this);
    }

    /**
     * The UI calls this to get the one-and-only entry point to business logic.
     */
    public static RecipeManager getRecipeManager() {
        // We don't need to pass 'this' here because the static instance is already wired
        return Services.getRecipeManager(null);
    }
}