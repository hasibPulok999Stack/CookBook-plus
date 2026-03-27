package com.example.cookbook.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a recipe in the application.
 */
public class Recipe {

    private final int id; // Unique identifier for the recipe
    private final String name; // Name of the recipe
    private final List<Ingredient> ingredients; // List of ingredients required for the recipe
    private final String instructions; // Step-by-step instructions for preparing the recipe
    private final int cookingTime; // Cooking time in minutes
    private final int servings; // Number of servings the recipe yields
    private final List<RecipeTag> recipeTags;  // List of recipe tags required for the recipe
    private final boolean isFavorite; // Indicates whether the recipe is marked as a favorite

    public Recipe(int id, String name, List<Ingredient> ingredients, String instructions, int cookingTime, int servings,
                  List<RecipeTag> recipeTags, boolean isFavorite) {
        this.id = id;
        this.name = name;
        this.ingredients = (ingredients != null) ? new ArrayList<>(ingredients) : new ArrayList<>();
        this.instructions = instructions;
        this.cookingTime = cookingTime;
        this.servings = servings;
        this.recipeTags = (recipeTags != null) ? new ArrayList<>(recipeTags) : new ArrayList<>();
        this.isFavorite = isFavorite;
    }

    /**  constructor to create a copy of a recipe (used in db operations to prevent
     * direct modification of the original recipe)
     */
    public Recipe(Recipe other) {
        this.id = other.id;
        this.name = other.name;
        this.ingredients = new ArrayList<>();
        for (Ingredient ing : other.ingredients) {
            this.ingredients.add(new Ingredient(ing));
        }
        this.instructions = other.instructions;
        this.cookingTime = other.cookingTime;
        this.servings = other.servings;
        this.recipeTags = new ArrayList<>();
        for (RecipeTag tag : other.recipeTags) {
            this.recipeTags.add(new RecipeTag(tag.getTagId(), tag.getTagName()));
        }
        this.isFavorite = other.isFavorite;
    }

    /**
     * Specialized Copy Constructor: Creates a deep copy but allows overriding favorite status.
     * Used by Services to satisfy the "No Direct Mutation" business rule.
     */
    public Recipe(Recipe other, boolean newFavoriteStatus) {
        this.id = other.id;
        this.name = other.name;
        this.ingredients = new ArrayList<>();
        for (Ingredient ing : other.ingredients) {
            this.ingredients.add(new Ingredient(ing));
        }
        this.instructions = other.instructions;
        this.cookingTime = other.cookingTime;
        this.servings = other.servings;
        this.recipeTags = new ArrayList<>();
        for (RecipeTag tag : other.recipeTags) {
            this.recipeTags.add(new RecipeTag(tag.getTagId(), tag.getTagName()));
        }
        this.isFavorite = newFavoriteStatus;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<Ingredient> getIngredients() {
        List<Ingredient> copy = new ArrayList<>();
        for (Ingredient ing : ingredients) {
            copy.add(new Ingredient(ing));
        }
        return copy;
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

    public List<RecipeTag> getRecipeTags() {
        return new ArrayList<>(recipeTags);
    }

    public boolean isFavorite() {
        return isFavorite;
    }
}
