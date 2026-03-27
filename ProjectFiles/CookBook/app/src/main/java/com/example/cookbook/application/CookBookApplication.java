package com.example.cookbook.application;

import android.app.Application;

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
