package com.example.cookbook.models;

public class Recipe {

    private static int idCounter = 1;

    private int id;
    private String name;
    private String ingredients;
    private String instructions;
    private int cookingTime;
    private Boolean isFavorite;

    public Recipe(String name, String ingredients, String instructions, int cookingTime, Boolean isFavorite) {
        this(idCounter++, name, ingredients, instructions, cookingTime, isFavorite);
    }

    public Recipe(int id, String name, String ingredients, String instructions, int cookingTime, Boolean isFavorite) {
        this.id = id;
        this.name = name;
        this.ingredients = ingredients;
        this.instructions = instructions;
        this.cookingTime = cookingTime;
        this.isFavorite = isFavorite;

        if (id >= idCounter) {
            idCounter = id + 1;
        }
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

    public Boolean getIsFavorite() {
        return isFavorite;
    }

    @Override
    public String toString() {
        return "Recipe{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", ingredients='" + ingredients + '\'' +
                ", instructions='" + instructions + '\'' +
                ", cookingTime=" + cookingTime +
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
