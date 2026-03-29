package com.example.cookbook.models;

import androidx.annotation.NonNull;

import java.util.Locale;


/**
 * Represents a single ingredient in a recipe.
 */
public class Ingredient {

    private final String name;
    private final double quantity;
    private final Unit unit;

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

    @NonNull
    @Override
    public String toString() {
        String qtyString;
        if (quantity == (long) quantity) {
            qtyString = String.format(Locale.US, "%d", (long) quantity);
        } else {
            // 2. Force US Locale to ensure a decimal POINT (2.5) instead of a COMMA (2,5)
            qtyString = String.format(Locale.US, "%.2f", quantity);
        }
        return qtyString + " " + unit.format(quantity) + " " + name;
    }
}
