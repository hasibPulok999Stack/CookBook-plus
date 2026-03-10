package com.example.cookbook.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a recipe in the application.
 */

public class Recipe {

    private int id; // Unique identifier for the recipe
    private String name; // Name of the recipe
    private List<String> ingredients; // List of ingredients required for the recipe
    private String instructions; // Step-by-step instructions for preparing the recipe
    private int cookingTime; // Cooking time in minutes
    private int servings; // Number of servings the recipe yields
    private boolean isFavorite; // Indicates whether the recipe is marked as a favorite

    public Recipe(int id, String name, List<String> ingredients, String instructions, int cookingTime, int servings,
            boolean isFavorite) {
        this.id = id;
        this.name = name;
        this.ingredients = ingredients;
        this.instructions = instructions;
        this.cookingTime = cookingTime;
        this.servings = servings;
        this.isFavorite = isFavorite;
    }

    // constructor to create a copy of a recipe (used in db operations to prevent
    // direct modification of the original recipe)
    public Recipe(Recipe other) {
        this.id = other.id;
        this.name = other.name;
        this.ingredients = new ArrayList<>(other.ingredients);
        this.instructions = other.instructions;
        this.cookingTime = other.cookingTime;
        this.servings = other.servings;
        this.isFavorite = other.isFavorite;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<String> getIngredients() {
        if (ingredients == null) return null;
        return new ArrayList<>(ingredients); // Return a copy to prevent external modification
    }

    public String getInstructions() {
        return instructions;
    }

    public int getCookingTime() {
        return cookingTime;
    }

    public int getServings() {
        return servings;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }

}
