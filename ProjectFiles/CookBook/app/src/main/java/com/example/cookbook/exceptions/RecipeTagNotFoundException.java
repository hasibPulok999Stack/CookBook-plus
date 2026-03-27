package com.example.cookbook.exceptions;

public class RecipeTagNotFoundException extends RuntimeException {
    public RecipeTagNotFoundException(String message) {
        super(message);
    }
}
