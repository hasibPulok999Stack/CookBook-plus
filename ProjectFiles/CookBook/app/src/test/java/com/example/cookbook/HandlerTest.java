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
    public void testGetRecipeById_InvalidId() {
        System.out.println("\nStarting testGetRecipeById_InvalidId");

        assertThrows(IllegalArgumentException.class, () -> {
            handler.getRecipeById(0);
        });

        System.out.println("Finished testGetRecipeById_InvalidId\n");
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
        assertEquals("Egg, Milk", addedRecipe.getIngredients());
        assertEquals("Mix and cook", addedRecipe.getInstructions());
        assertEquals(15, addedRecipe.getCookingTime());
        assertFalse(addedRecipe.getIsFavorite());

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

        assertEquals("Recipe name cannot be null", exception.getMessage());
        System.out.println("Finished testAddRecipe_NullNameErrorMessage\n");
    }


    @Test
    public void testAddRecipe_EmptyName() {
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
    public void testAddRecipe_EmptyNameErrorMessage() {
        System.out.println("\nStarting testAddRecipe_EmptyNameErrorMessage");

        Recipe invalidRecipe = new Recipe(
                "",                 // Invalid name
                "Egg",
                "Cook",
                10,
                false
        );

        RecipeValidationException exception = assertThrows(RecipeValidationException.class, () -> {
            handler.addRecipe(invalidRecipe);
        });

        assertEquals("Recipe name cannot be empty", exception.getMessage());
        System.out.println("Finished testAddRecipe_EmptyNameErrorMessage\n");
    }

    @Test
    public void testAddRecipe_nullIngredients() {
        System.out.println("\nStarting testAddRecipe_nullIngredients");

        Recipe invalidRecipe = new Recipe(
                "Test Recipe",
                null,               // Null ingredients
                "Mix and cook",
                10,
                false
        );

        assertThrows(RecipeValidationException.class, () -> {
            handler.addRecipe(invalidRecipe);
        });

        System.out.println("Finished testAddRecipe_nullIngredients\n");
    }

    @Test
    public void testAddRecipe_nullIngredientsErrorMessage() {
        System.out.println("\nStarting testAddRecipe_nullIngredientsErrorMessage");

        Recipe invalidRecipe = new Recipe(
                "Test Recipe",
                null,               // Null ingredients
                "Mix and cook",
                10,
                false
        );

        RecipeValidationException exception = assertThrows(RecipeValidationException.class, () -> {
            handler.addRecipe(invalidRecipe);
        });

        assertEquals("Recipe ingredients cannot be null", exception.getMessage());
        System.out.println("Finished testAddRecipe_nullIngredientsErrorMessage\n");
    }


    @Test
    public void testAddRecipe_EmptyIngredients() {
        System.out.println("\nStarting testAddRecipe_EmptyIngredients");

        Recipe invalidRecipe = new Recipe(
                "Test Recipe",
                "",                 // Invalid ingredients
                "Mix and cook",
                10,
                false
        );

        assertThrows(RecipeValidationException.class, () -> {
            handler.addRecipe(invalidRecipe);
        });

        System.out.println("Finished testAddRecipe_EmptyIngredients\n");

    }

    @Test
    public void testAddRecipe_EmptyIngredientsErrorMessage() {
        System.out.println("\nStarting testAddRecipe_EmptyIngredientsErrorMessage");

        Recipe invalidRecipe = new Recipe(
                "Test Recipe",
                "",                 // Invalid ingredients
                "Mix and cook",
                10,
                false
        );

        RecipeValidationException exception = assertThrows(RecipeValidationException.class, () -> {
            handler.addRecipe(invalidRecipe);
        });

        assertEquals("Recipe ingredients cannot be empty", exception.getMessage());
        System.out.println("Finished testAddRecipe_EmptyIngredientsErrorMessage\n");
    }

    @Test
    public void testAddRecipe_nullInstructions() {
        System.out.println("\nStarting testAddRecipe_nullInstructions");

        Recipe invalidRecipe = new Recipe(
                "Test Recipe",
                "Egg, Milk",
                null,               // Null instructions
                10,
                false
        );

        assertThrows(RecipeValidationException.class, () -> {
            handler.addRecipe(invalidRecipe);
        });

        System.out.println("Finished testAddRecipe_nullInstructions\n");
        }
    @Test
    public void testAddRecipe_nullInstructionsErrorMessage() {
        System.out.println("\nStarting testAddRecipe_nullInstructionsErrorMessage");

        Recipe invalidRecipe = new Recipe(
                "Test Recipe",
                "Egg, Milk",
                null,               // Null instructions
                10,
                false
        );

        RecipeValidationException exception = assertThrows(RecipeValidationException.class, () -> {
            handler.addRecipe(invalidRecipe);
        });

        assertEquals("Recipe instructions cannot be null", exception.getMessage());
        System.out.println("Finished testAddRecipe_nullInstructionsErrorMessage\n");
    }

    @Test
    public void testAddRecipe_EmptyInstructions() {
        System.out.println("\nStarting testAddRecipe_EmptyInstructions");

        Recipe invalidRecipe = new Recipe(
                "Test Recipe",
                "Egg, Milk",
                "",                 // Invalid instructions
                10,
                false
        );

        assertThrows(RecipeValidationException.class, () -> {
            handler.addRecipe(invalidRecipe);
        });

        System.out.println("Finished testAddRecipe_EmptyInstructions\n");

    }

    @Test
    public void testAddRecipe_EmptyInstructionsErrorMessage() {
        System.out.println("\nStarting testAddRecipe_EmptyInstructionsErrorMessage");

        Recipe invalidRecipe = new Recipe(
                "Test Recipe",
                "Egg, Milk",
                "",                 // Invalid instructions
                10,
                false
        );

        RecipeValidationException exception = assertThrows(RecipeValidationException.class, () -> {
            handler.addRecipe(invalidRecipe);
        });

        assertEquals("Recipe instructions cannot be empty", exception.getMessage());
        System.out.println("Finished testAddRecipe_EmptyInstructionsErrorMessage\n");
    }

    @Test
    public void testAddRecipe_InvalidCookingTime() {
        System.out.println("\nStarting testAddRecipe_InvalidCookingTime");

        Recipe invalidRecipe = new Recipe(
                "Test Recipe",
                "Egg, Milk",
                "Mix and cook",
                0,                  // Invalid cooking time
                false
        );

        assertThrows(RecipeValidationException.class, () -> {
            handler.addRecipe(invalidRecipe);
        });

        System.out.println("Finished testAddRecipe_InvalidCookingTime\n");
    }

    @Test
    public void testAddRecipe_InvalidCookingTimeErrorMessage() {
        System.out.println("\nStarting testAddRecipe_InvalidCookingTimeErrorMessage");

        Recipe invalidRecipe = new Recipe(
                "Test Recipe",
                "Egg, Milk",
                "Mix and cook",
                0,                  // Invalid cooking time
                false
        );
        RecipeValidationException exception = assertThrows(RecipeValidationException.class, () -> {
            handler.addRecipe(invalidRecipe);
        });

        assertEquals("Cooking time must be greater than 0", exception.getMessage());
        System.out.println("Finished testAddRecipe_InvalidCookingTimeErrorMessage\n");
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

    @Test
    public void testDeleteRecipe_Valid() throws Exception {
        System.out.println("\nStarting testDeleteRecipe_Valid");

        Recipe recipe = handler.getAllRecipes().get(0);

        Recipe deleted = handler.deleteRecipe(recipe);

        assertNotNull(deleted);
        assertEquals(recipe.getId(), deleted.getId());

        System.out.println("Finished testDeleteRecipe_Valid\n");
    }

    @Test
    public void testDeleteRecipe_NotFound() {
        System.out.println("\nStarting testDeleteRecipe_NotFound");

        Recipe recipe = new Recipe(
                "Fake Recipe",
                "Fake Ingredients",
                "Fake Instructions",
                15,
                false
        );

       assertThrows(RecipeValidationException.class, () -> {
            handler.deleteRecipe(recipe);
        });

        System.out.println("Finished testDeleteRecipe_NotFound\n");

    }

    @Test
    public void testDeleteRecipe_NotFoundErrorMessage() {
        System.out.println("\nStarting testDeleteRecipe_NotFoundErrorMessage");

        Recipe recipe = new Recipe(
                "Fake Recipe",
                "Fake Ingredients",
                "Fake Instructions",
                15,
                false
        );

        RecipeValidationException exception = assertThrows(RecipeValidationException.class, () -> {
            handler.deleteRecipe(recipe);
        });

        assertEquals("Recipe not found for deletion", exception.getMessage());
        System.out.println("Finished testDeleteRecipe_NotFoundErrorMessage\n");
    }

    @Test
    public void testDeleteAllRecipes_valid() {
        System.out.println("\nStarting testDeleteAllRecipes_valid");

        handler.deleteAllRecipes();

        assertTrue(handler.getAllRecipes().isEmpty());

        System.out.println("Finished testDeleteAllRecipes_valid\n");
    }

    @Test
    public void testDeleteAllRecipes_whenEmpty() {
        System.out.println("\nStarting testDeleteAllRecipes_whenEmpty");

        handler.deleteAllRecipes();

        assertTrue(handler.getAllRecipes().isEmpty());
        assertThrows(IllegalStateException.class, () -> {
            handler.deleteAllRecipes();
        });

        System.out.println("Finished testDeleteAllRecipes_whenEmpty\n");
    }

    @Test
    public void testDeleteAllRecipes_whenEmptyErrorMessage() {
        System.out.println("\nStarting testDeleteAllRecipes_whenEmptyErrorMessage");

        handler.deleteAllRecipes();

        assertTrue(handler.getAllRecipes().isEmpty());
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            handler.deleteAllRecipes();
        });

        assertEquals("No recipes to delete", exception.getMessage());
        System.out.println("Finished testDeleteAllRecipes_whenEmptyErrorMessage\n");
    }

}

