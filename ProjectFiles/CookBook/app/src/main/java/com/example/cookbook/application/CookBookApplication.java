package com.example.cookbook.application;

import android.app.Application;

import com.example.cookbook.business.RecipeServices;
import com.example.cookbook.persistence.StubDatabase.StubPersistance;

public class CookBookApplication extends Application {

    private static RecipeServices recipeServices;

    @Override
    public void onCreate() {
        super.onCreate();
        recipeServices = new RecipeServices(new StubPersistance());
    }

    public static RecipeServices getRecipeServices() {
        return recipeServices;
    }
}
