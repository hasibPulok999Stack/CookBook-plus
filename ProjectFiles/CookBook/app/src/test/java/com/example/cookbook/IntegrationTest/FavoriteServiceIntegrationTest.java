package com.example.cookbook.IntegrationTest;

import static org.junit.Assert.*;

import com.example.cookbook.business.services.FavoriteServices;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.persistence.StubDB.StubRecipePersistence;
import com.example.cookbook.persistence.StubDB.StubRecipeTagPersistence;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

/**
 * Integration tests for FavoriteServices wired to the in-memory StubDB.
 *
 * Initial favorites seeded by StubDB:
 *   - Chicken Curry (ID 2)  → isFavorite = true
 *   - Pancakes      (ID 5)  → isFavorite = true
 */
public class FavoriteServiceIntegrationTest {

    private StubRecipePersistence recipeDB;
    private FavoriteServices favoriteServices;

    @Before
    public void setUp() {
        StubRecipeTagPersistence tagDB = new StubRecipeTagPersistence();
        recipeDB = new StubRecipePersistence(tagDB);
        favoriteServices = new FavoriteServices(recipeDB);
    }

    // ── Toggle: non-favorite → favorite ───────────────────────────────────────

    @Test
    public void testToggleFavorite_NonFavoriteBecomesTrue() {
        // Spaghetti Bolognese (ID 1) is not a favorite initially
        Recipe result = favoriteServices.toggleFavorite(1);
        assertTrue(result.isFavorite());
    }

    @Test
    public void testToggleFavorite_NonFavorite_PersistsInDB() {
        favoriteServices.toggleFavorite(1);
        Recipe retrieved = recipeDB.getRecipeById(1);
        assertTrue(retrieved.isFavorite());
    }

    // ── Toggle: favorite → non-favorite ──────────────────────────────────────

    @Test
    public void testToggleFavorite_FavoriteBecomesUnfavorited() {
        // Chicken Curry (ID 2) is a favorite initially
        Recipe result = favoriteServices.toggleFavorite(2);
        assertFalse(result.isFavorite());
    }

    @Test
    public void testToggleFavorite_Favorite_PersistsInDB() {
        favoriteServices.toggleFavorite(2);
        Recipe retrieved = recipeDB.getRecipeById(2);
        assertFalse(retrieved.isFavorite());
    }

    // ── Double-toggle restores original state ─────────────────────────────────

    @Test
    public void testToggleFavorite_TwiceRestoresOriginalState_NonFavorite() {
        favoriteServices.toggleFavorite(1); // false → true
        favoriteServices.toggleFavorite(1); // true  → false
        Recipe retrieved = recipeDB.getRecipeById(1);
        assertFalse(retrieved.isFavorite());
    }

    @Test
    public void testToggleFavorite_TwiceRestoresOriginalState_Favorite() {
        favoriteServices.toggleFavorite(2); // true → false
        favoriteServices.toggleFavorite(2); // false → true
        Recipe retrieved = recipeDB.getRecipeById(2);
        assertTrue(retrieved.isFavorite());
    }

    // ── markAsFavorite / removeFromFavorites ──────────────────────────────────

    @Test
    public void testMarkAsFavorite_PersistsChange() {
        Recipe nonFavorite = recipeDB.getRecipeById(1);
        favoriteServices.markAsFavorite(nonFavorite);
        assertTrue(recipeDB.getRecipeById(1).isFavorite());
    }

    @Test
    public void testMarkAsFavorite_AlreadyFavorite_IsIdempotent() {
        Recipe favorite = recipeDB.getRecipeById(2);
        Recipe result = favoriteServices.markAsFavorite(favorite);
        assertTrue(result.isFavorite());
    }

    @Test
    public void testRemoveFromFavorites_PersistsChange() {
        Recipe favorite = recipeDB.getRecipeById(2);
        favoriteServices.removeFromFavorites(favorite);
        assertFalse(recipeDB.getRecipeById(2).isFavorite());
    }

    @Test
    public void testRemoveFromFavorites_AlreadyNonFavorite_IsIdempotent() {
        Recipe nonFavorite = recipeDB.getRecipeById(1);
        Recipe result = favoriteServices.removeFromFavorites(nonFavorite);
        assertFalse(result.isFavorite());
    }

    // ── Favorites list reflects DB state ─────────────────────────────────────

    @Test
    public void testInitialFavorites_CountIsTwo() {
        List<Recipe> favorites = recipeDB.getFavoriteRecipes();
        assertEquals(2, favorites.size());
    }

    @Test
    public void testAfterToggle_FavoritesListUpdates() {
        // Add a new favorite (Spaghetti Bolognese, ID 1)
        favoriteServices.toggleFavorite(1);
        List<Recipe> favorites = recipeDB.getFavoriteRecipes();
        assertEquals(3, favorites.size());
    }

    @Test
    public void testAfterRemove_FavoritesListUpdates() {
        // Remove Chicken Curry (ID 2) from favorites
        favoriteServices.toggleFavorite(2);
        List<Recipe> favorites = recipeDB.getFavoriteRecipes();
        assertEquals(1, favorites.size());
    }

    // ── Other fields preserved after toggle ───────────────────────────────────

    @Test
    public void testToggleFavorite_PreservesOtherFields() {
        Recipe before = recipeDB.getRecipeById(1);
        favoriteServices.toggleFavorite(1);
        Recipe after = recipeDB.getRecipeById(1);

        assertEquals(before.getName(), after.getName());
        assertEquals(before.getCookingTime(), after.getCookingTime());
        assertEquals(before.getServings(), after.getServings());
        assertEquals(before.getIngredients().size(), after.getIngredients().size());
    }
}
