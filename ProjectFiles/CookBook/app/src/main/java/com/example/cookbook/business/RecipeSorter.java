package com.example.cookbook.business;

import com.example.cookbook.models.Recipe;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RecipeSorter {

    private RecipeSorter() {
        // Utility class
    }

    public static List<Recipe> sort(List<Recipe> recipes, SortCriteria criteria) {
        if (criteria == null) {
            throw new IllegalArgumentException("Sort criteria cannot be null.");
        }
        List<Recipe> sorted = new ArrayList<>(recipes);
        switch (criteria) {
            case NAME_ASC:
                sorted.sort(Comparator.comparing(Recipe::getName, String.CASE_INSENSITIVE_ORDER));
                break;
            case NAME_DESC:
                sorted.sort(Comparator.comparing(Recipe::getName, String.CASE_INSENSITIVE_ORDER).reversed());
                break;
            case COOK_TIME_ASC:
                sorted.sort(Comparator.comparingInt(Recipe::getCookingTime));
                break;
            case COOK_TIME_DESC:
                sorted.sort(Comparator.comparingInt(Recipe::getCookingTime).reversed());
                break;
            default:
                throw new IllegalArgumentException("Unsupported sort criteria: " + criteria);
        }
        return sorted;
    }
}
