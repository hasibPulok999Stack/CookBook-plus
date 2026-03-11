package com.example.cookbook.exceptions;

/**
 * Exception thrown when a requested recipe is not found in the data source.
 */
public class RecipeNotFoundException extends RuntimeException {
    public RecipeNotFoundException(String message) {
        super(message);
    }
}
