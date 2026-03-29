package com.example.cookbook.DataTransferObject;

import com.example.cookbook.models.Unit;

public class RawIngredientData {
    private final String name;
    private final String quantity;
    private final Unit unit;

    public RawIngredientData(String name, String quantity, Unit unit) {
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
    }

    // Getters for the fields
    public String getNameStr() {
        return name;
    }

    public String getQuantityStr() {
        return quantity;
    }

    public Unit getUnit() {
        return unit;
    }
}