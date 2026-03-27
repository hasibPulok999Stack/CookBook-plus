package com.example.cookbook.models;

/**
 * Represents a single ingredient in a recipe.
 */
public class Ingredient {

    private String name;
    private double quantity;
    private Unit unit;

    public Ingredient(String name, double quantity, Unit unit) {
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
    }

    public Ingredient(Ingredient other) {
        this.name = other.name;
        this.quantity = other.quantity;
        this.unit = other.unit;
    }

    public String getName() {
        return name;
    }

    public double getQuantity() {
        return quantity;
    }

    public Unit getUnit() {
        return unit;
    }

    @Override
    public String toString() {
        return quantity + " " + unit.format(quantity) + " " + name;
    }
}
