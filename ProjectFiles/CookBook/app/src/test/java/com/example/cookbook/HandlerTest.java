package com.example.cookbook;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import com.example.cookbook.business.Handler;
import com.example.cookbook.business.RecipeValidationException;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.persistence.StubPersistance;

import java.util.List;

public class HandlerTest {

    private Handler handler;

    @Before
    public void setUp() {
        System.out.println("Starting test for Handler");
        handler = new Handler(new StubPersistance());
    }

    @Test
    public void testGetAllRecipes() {
        System.out.println("\nStarting testGetAllRecipes");

        List<Recipe> recipes = handler.getAllRecipes();

        assertNotNull(recipes);
        assertFalse(recipes.isEmpty());

        System.out.println("Finished testGetAllRecipes\n");
    }

    @Test
    public void testGetRecipeById() {
        System.out.println("\nStarting testGetRecipeById");

        Recipe firstRecipe = handler.getAllRecipes().get(0);
        Recipe foundRecipe = handler.getRecipeById(firstRecipe.getId());

        assertEquals(firstRecipe.getId(), foundRecipe.getId());

        System.out.println("Finished testGetRecipeById\n");
    }

    @Test
    public void testAddRecipe() throws Exception {
        System.out.println("\nStarting testAddRecipe");

        Recipe newRecipe = new Recipe(
                "Test Recipe",
                "Egg, Milk",
                "Mix and cook",
                15,
                false
        );

        Recipe addedRecipe = handler.addRecipe(newRecipe);

        assertNotNull(addedRecipe);
        assertEquals("Test Recipe", addedRecipe.getName());

        System.out.println("Finished testAddRecipe\n");
    }

    @Test
    public void testAddRecipe_NullRecipe() {
        System.out.println("\nStarting testAddRecipe_NullRecipe");

        assertThrows(RecipeValidationException.class, () -> {
            handler.addRecipe(null);
        });

        System.out.println("Finished testAddRecipe_NullRecipe\n");
    }

    @Test
    public void testAddRecipe_NullRecipeErrorMessage() {
        System.out.println("\nStarting testAddRecipe_NullRecipeErrorMessage");

        RecipeValidationException exception = assertThrows(RecipeValidationException.class, () -> {
            handler.addRecipe(null);
        });

        assertEquals("Recipe cannot be null", exception.getMessage());

        System.out.println("Finished testAddRecipe_NullRecipeErrorMessage\n");
    }

    @Test
    public void testAddRecipe_NullName() {
        System.out.println("\nStarting testAddRecipe_NullName");

        Recipe invalidRecipe = new Recipe(
                null,               // Null name
                "Egg, Milk",
                "Mix and cook",
                15,
                false
        );

        assertThrows(RecipeValidationException.class, () -> {
            handler.addRecipe(invalidRecipe);
        });

        System.out.println("Finished testAddRecipe_NullName");
    }

    @Test
    public void testAddRecipe_NullNameErrorMessage() {
        System.out.println("\nStarting testAddRecipe_NullNameErrorMessage");

        Recipe invalidRecipe = new Recipe(
                null,               // Null name
                "Egg, Milk",
                "Mix and cook",
                15,
                false
        );

        RecipeValidationException exception = assertThrows(RecipeValidationException.class, () -> {
            handler.addRecipe(invalidRecipe);
        });

        assertEquals("Name cannot be null or empty", exception.getMessage());
        System.out.println("Finished testAddRecipe_NullNameErrorMessage\n");
    }


    @Test
    public void testAddRecipe_InvalidName() {
        System.out.println("\nStarting testAddRecipe_InvalidName");

        Recipe invalidRecipe = new Recipe(
                "",                 // Invalid name
                "Egg",
                "Cook",
                10,
                false
        );

        assertThrows(RecipeValidationException.class, () -> {
            handler.addRecipe(invalidRecipe);
        });

        System.out.println("Finished testAddRecipe_InvalidName\n");
    }

    @Test
    public void testUpdateRecipe() throws Exception {
        System.out.println("\nStarting testUpdateRecipe");

        Recipe recipe = handler.getAllRecipes().get(0);

        Recipe updatedRecipe = new Recipe(
                recipe.getId(),
                "Updated Name",
                recipe.getIngredients(),
                recipe.getInstructions(),
                recipe.getCookingTime(),
                recipe.getIsFavorite()
        );

        Recipe result = handler.updateRecipe(updatedRecipe);

        assertEquals("Updated Name", result.getName());

        System.out.println("Finished testUpdateRecipe\n");
    }

    @Test
    public void testUpdateRecipe_InvalidCookingTime() {
        System.out.println("\nStarting testUpdateRecipe_InvalidCookingTime");

        Recipe recipe = handler.getAllRecipes().get(0);

        Recipe invalidRecipe = new Recipe(
                recipe.getId(),
                recipe.getName(),
                recipe.getIngredients(),
                recipe.getInstructions(),
                0,                // Invalid cooking time
                recipe.getIsFavorite()
        );

        assertThrows(RecipeValidationException.class, () -> {
                    handler.updateRecipe(invalidRecipe);
        });

        System.out.println("Finished testUpdateRecipe_InvalidCookingTime\n");
    }
}

