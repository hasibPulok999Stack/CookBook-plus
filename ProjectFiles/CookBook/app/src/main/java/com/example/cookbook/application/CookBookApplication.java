package com.example.cookbook.application;

import android.app.Application;

import com.example.cookbook.business.RecipeServices;

public class CookBookApplication extends Application {

    private static RecipeServices recipeServices;

    @Override
    public void onCreate() {
        super.onCreate();
        recipeServices = new RecipeServices(Services.getRecipeDataAccess(this));
    }

    public static RecipeServices getRecipeServices() {
        return recipeServices;
    }
}
