package com.example.cookbook.models;

/**
 * Represents measurement units for ingredients.
 */
public enum Unit {

    // Volume
    CUP("cup", true),
    TABLESPOON("tbsp", true),
    TEASPOON("tsp", true),
    MILLILITER("ml", false),
    LITER("l", false),

    // Weight
    GRAM("g", false),
    KILOGRAM("kg", false),
    OUNCE("oz", false),
    POUND("lb", false),

    // Count
    PIECE("piece", true),
    CLOVE("clove", true),
    SLICE("slice", true);

    private final String displayName;
    private final boolean pluralizable;

    // Constructor
    Unit(String displayName, boolean pluralizable) {
        this.displayName = displayName;
        this.pluralizable = pluralizable;
    }

    public String format(double quantity) {
        return shouldPluralize(quantity) ? displayName + "s" : displayName;
    }

    @Override
    public String toString() {
        return format(1);
    }

    private boolean shouldPluralize(double quantity) {
        return pluralizable && quantity != 1;
    }
}
