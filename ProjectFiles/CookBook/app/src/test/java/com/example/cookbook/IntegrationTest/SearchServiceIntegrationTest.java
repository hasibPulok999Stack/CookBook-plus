package com.example.cookbook.IntegrationTest;

import static org.junit.Assert.*;

import com.example.cookbook.business.services.SearchServices;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.persistence.StubDB.StubRecipePersistence;
import com.example.cookbook.persistence.StubDB.StubRecipeTagPersistence;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

/**
 * Integration tests for SearchServices wired to the in-memory StubDB.
 *
 * Seeded data:
 *   ID 1  Spaghetti Bolognese  (Dinner)              favorite: false
 *   ID 2  Chicken Curry        (Dinner)               favorite: true
 *   ID 3  Vegetable Fried Rice (Quick Meal, Veg)      favorite: false
 *   ID 4  Creamy Tomato Soup   (Soup, Vegetarian)     favorite: false
 *   ID 5  Pancakes             (Breakfast, Quick Meal) favorite: true
 */
public class SearchServiceIntegrationTest {

    private SearchServices searchServices;

    @Before
    public void setUp() {
        StubRecipeTagPersistence tagDB = new StubRecipeTagPersistence();
        StubRecipePersistence recipeDB = new StubRecipePersistence(tagDB);
        searchServices = new SearchServices(recipeDB);
    }

    // ── Empty / null query → return all ──────────────────────────────────────

    @Test
    public void testSearch_EmptyQuery_ReturnsAllRecipes() {
        List<Recipe> results = searchServices.searchRecipes("", false);
        assertEquals(5, results.size());
    }

    @Test
    public void testSearch_NullQuery_ReturnsAllRecipes() {
        List<Recipe> results = searchServices.searchRecipes(null, false);
        assertEquals(5, results.size());
    }

    @Test
    public void testSearch_BlankQuery_ReturnsAllRecipes() {
        List<Recipe> results = searchServices.searchRecipes("   ", false);
        assertEquals(5, results.size());
    }

    // ── Substring search ─────────────────────────────────────────────────────

    @Test
    public void testSearch_ByExactName_ReturnsSingleMatch() {
        List<Recipe> results = searchServices.searchRecipes("Pancakes", false);
        assertEquals(1, results.size());
        assertEquals("Pancakes", results.get(0).getName());
    }

    @Test
    public void testSearch_BySubstring_ReturnsMatchingRecipes() {
        // "Curry" matches only "Chicken Curry"
        List<Recipe> results = searchServices.searchRecipes("Curry", false);
        assertEquals(1, results.size());
        assertEquals("Chicken Curry", results.get(0).getName());
    }

    @Test
    public void testSearch_PartialMatch_ReturnsMultiple() {
        // "e" appears in many recipe names
        List<Recipe> results = searchServices.searchRecipes("e", false);
        assertTrue(results.size() > 1);
    }

    @Test
    public void testSearch_CaseInsensitive_ReturnsMatch() {
        List<Recipe> results = searchServices.searchRecipes("spaghetti", false);
        assertEquals(1, results.size());
        assertEquals("Spaghetti Bolognese", results.get(0).getName());
    }

    @Test
    public void testSearch_NoMatch_ReturnsEmptyList() {
        List<Recipe> results = searchServices.searchRecipes("XYZUnknownDish999", false);
        assertTrue(results.isEmpty());
    }

    // ── Favorites-only filter ─────────────────────────────────────────────────

    @Test
    public void testSearch_EmptyQuery_FavoritesOnly_ReturnsOnlyFavorites() {
        // Chicken Curry (2) and Pancakes (5) are favorites
        List<Recipe> results = searchServices.searchRecipes("", true);
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(Recipe::isFavorite));
    }

    @Test
    public void testSearch_WithQuery_FavoritesOnly_FiltersCorrectly() {
        // "Curry" only matches Chicken Curry, which is a favorite
        List<Recipe> results = searchServices.searchRecipes("Curry", true);
        assertEquals(1, results.size());
        assertEquals("Chicken Curry", results.get(0).getName());
    }

    @Test
    public void testSearch_QueryMatchesNonFavorite_FavoritesOnly_ReturnsEmpty() {
        // "Spaghetti" only matches Spaghetti Bolognese, which is NOT a favorite
        List<Recipe> results = searchServices.searchRecipes("Spaghetti", true);
        assertTrue(results.isEmpty());
    }

    @Test
    public void testSearch_FavoritesOnly_NoMatch_ReturnsEmpty() {
        List<Recipe> results = searchServices.searchRecipes("XYZUnknown", true);
        assertTrue(results.isEmpty());
    }

    // ── Validation ────────────────────────────────────────────────────────────

    @Test(expected = IllegalArgumentException.class)
    public void testSearch_QueryExceedsMaxLength_ThrowsIllegalArgument() {
        String tooLong = "a".repeat(101); // MAX_SEARCH_LENGTH = 100
        searchServices.searchRecipes(tooLong, false);
    }
}
