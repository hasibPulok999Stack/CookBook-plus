package com.example.cookbook.application;

import com.example.cookbook.persistence.StubDatabase.StubPersistence;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;

public class Services {

    private Services() {
        // Factory class
    }

    public static RecipeDataAccess getRecipeDataAccess() {
        return new StubPersistence();
    }
}
