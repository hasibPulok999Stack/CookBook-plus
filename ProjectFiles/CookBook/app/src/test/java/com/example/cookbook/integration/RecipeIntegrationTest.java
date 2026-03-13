package com.example.cookbook.integration;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import com.example.cookbook.business.RecipeServices;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.persistence.StubDatabase.StubPersistence;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;
import java.util.List;

/**
 * Integration Tests covering the architectural seam between Logic (RecipeServices)
 * and Persistence (using StubPersistence as our in-memory DB).
 */
public class RecipeIntegrationTest {

    private RecipeServices recipeServices;
    private RecipeDataAccess persistence;

    @Before
    public void setUp() {
        // Setup: Create test database (using StubPersistence as our in-memory DB)
        // No mocks used here - using actual business and persistence implementations
        persistence = new StubPersistence();
        recipeServices = new RecipeServices(persistence);
    }

    @Test
    public void testCreateAndRetrieveRecipe_Integration() {
        // Setup sample data
        Recipe newRecipe = new Recipe(0, "Integration Pasta", List.of("Noodles", "Sauce"), "Boil and mix", 15, 2, false);
        
        // Action: Call actual RecipeService.createRecipe()
        Recipe created = recipeServices.createRecipe(newRecipe);

        // Assertions: Confirm record is saved and retrieved as expected
        assertNotNull(created);
        assertTrue(created.getId() > 0);

        Recipe retrieved = recipeServices.getRecipeById(created.getId());
        assertEquals("Integration Pasta", retrieved.getName());
        assertEquals(15, retrieved.getCookingTime());
        assertEquals(2, retrieved.getIngredients().size());
    }

    @Test
    public void testUpdateRecipe_Integration() {
        // Setup sample data
        Recipe newRecipe = new Recipe(0, "Original Name", List.of("A"), "B", 10, 1, false);
        Recipe created = recipeServices.createRecipe(newRecipe);

        // Action: Call actual RecipeService.updateRecipe()
        Recipe toUpdate = new Recipe(created.getId(), "Updated Name", created.getIngredients(), created.getInstructions(), 25, 4, true);
        Recipe result = recipeServices.updateRecipe(toUpdate);

        // Assertions: Check returned object state and confirm persistence
        assertEquals("Updated Name", result.getName());
        assertEquals(25, result.getCookingTime());
        assertTrue(result.isFavorite());

        Recipe retrieved = recipeServices.getRecipeById(created.getId());
        assertEquals("Updated Name", retrieved.getName());
        assertTrue(retrieved.isFavorite());
    }

    @Test
    public void testDeleteRecipe_Integration() {
        // Setup sample data
        Recipe newRecipe = new Recipe(0, "To Delete", List.of("A"), "B", 10, 1, false);
        Recipe created = recipeServices.createRecipe(newRecipe);
        int id = created.getId();

        // Action: Call actual RecipeService.deleteRecipe()
        recipeServices.deleteRecipe(id);

        // Assertions: Confirm record is deleted
        try {
            recipeServices.getRecipeById(id);
            fail("Recipe should have been deleted");
        } catch (com.example.cookbook.exceptions.RecipeNotFoundException e) {
            // Success
        }
    }

    @Test
    public void testToggleFavorite_Integration() {
        // Setup sample data
        Recipe newRecipe = new Recipe(0, "Fav Test", List.of("A"), "B", 10, 1, false);
        Recipe created = recipeServices.createRecipe(newRecipe);
        int id = created.getId();

        // Action: Call actual RecipeService.toggleFavorite()
        recipeServices.toggleFavorite(id);

        // Assertions: Confirm state change is persisted
        Recipe retrieved = recipeServices.getRecipeById(id);
        assertTrue(retrieved.isFavorite());

        recipeServices.toggleFavorite(id);
        retrieved = recipeServices.getRecipeById(id);
        assertFalse(retrieved.isFavorite());
    }

    @Test
    public void testGetAllRecipes_Integration() {
        // Action: Stub initializes with 5 default recipes
        List<Recipe> all = recipeServices.getAllRecipes();
        
        // Assertions
        assertNotNull(all);
        assertEquals(5, all.size());
    }

    @Test
    public void testSearchRecipes_Integration() {
        // One of the default recipes in Stub is "Chicken Curry"
        List<Recipe> results = recipeServices.searchRecipesByName("Chicken");
        
        // Assertions
        assertNotNull(results);
        assertFalse(results.isEmpty());
        assertEquals("Chicken Curry", results.get(0).getName());
    }

    @Test
    public void testGetFavoriteRecipes_Integration() {
        // Initially 2 favorites in Stub
        List<Recipe> favorites = recipeServices.getFavoriteRecipes();
        
        // Assertions
        assertNotNull(favorites);
        assertEquals(2, favorites.size());
        for (Recipe r : favorites) {
            assertTrue(r.isFavorite());
        }
    }
}
