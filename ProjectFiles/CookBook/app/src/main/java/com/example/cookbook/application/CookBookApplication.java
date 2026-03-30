package com.example.cookbook.application;

import android.app.Application;
import com.example.cookbook.business.RecipeManager;

public class CookBookApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        // Trigger the initial wiring
        Services.getRecipeManager(this);
    }
}