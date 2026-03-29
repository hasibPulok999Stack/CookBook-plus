package com.example.cookbook.DataTransferObject;

import com.example.cookbook.models.Unit;
import java.util.Objects;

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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RawIngredientData that = (RawIngredientData) o;
        return Objects.equals(name, that.name) &&
                Objects.equals(quantity, that.quantity) &&
                unit == that.unit;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, quantity, unit);
    }
}