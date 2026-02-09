package com.example.cookbook.models;

import java.util.*;

public class Recipe {

    private static int idCounter = 1;

    private int id;
    private String name;
    private String ingredients;
    private String instructions;
    private int cookingTime;
    private String recipeImageLocation;
    private Boolean isFavorite;

    public Recipe(String name, String ingredients, String instructions, int cookingTime, String recipeImageLocation) {
        this.id = idCounter++;
        this.name = name;
        this.ingredients = ingredients;
        this.instructions = instructions;
        this.cookingTime = cookingTime;
        this.recipeImageLocation = recipeImageLocation;
        this.isFavorite = false;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getIngredients() {
        return ingredients;
    }

    public String getInstructions() {
        return instructions;
    }

    public int getCookingTime() {
        return cookingTime;
    }

    public String getRecipeImageLocation() {
        return recipeImageLocation;
    }

    public Boolean getIsFavorite() {
        return isFavorite;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public void setCookingTime(int cookingTime) {
        this.cookingTime = cookingTime;
    }

    public void setRecipeImageLocation(String recipeImageLocation) {
        this.recipeImageLocation = recipeImageLocation;
    }

    public void setIsFavorite(Boolean isFavorite) {
        this.isFavorite = isFavorite;
    }

    @Override
    public String toString() {
        return "Recipe{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", ingredients='" + ingredients + '\'' +
                ", instructions='" + instructions + '\'' +
                ", cookingTime=" + cookingTime +
                ", recipeImageLocation='" + recipeImageLocation + '\'' +
                ", isFavorite=" + isFavorite +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof Recipe) {
            Recipe other = (Recipe) o;
            return this.id == other.id;
        }
        return false;
    }

}
