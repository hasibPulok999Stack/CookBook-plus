package com.example.cookbook.IntegrationTest;

import static org.junit.Assert.*;

import com.example.cookbook.business.services.FilterServices;
import com.example.cookbook.business.services.SearchServices;
import com.example.cookbook.business.usecases.GetFilteredRecipesUseCase;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.persistence.StubDB.StubRecipePersistence;
import com.example.cookbook.persistence.StubDB.StubRecipeTagPersistence;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * Integration tests for GetFilteredRecipesUseCase, combining SearchServices (with
 * real StubDB) and FilterServices (stateless AND-logic).
 *
 * Seeded data:
 *   ID 1  Spaghetti Bolognese   tags: [Dinner(1)]                      fav: false
 *   ID 2  Chicken Curry         tags: [Dinner(1)]                       fav: true
 *   ID 3  Vegetable Fried Rice  tags: [Quick Meal(2), Vegetarian(3)]   fav: false
 *   ID 4  Creamy Tomato Soup    tags: [Soup(5), Vegetarian(3)]         fav: false
 *   ID 5  Pancakes              tags: [Breakfast(4), Quick Meal(2)]    fav: true
 */
public class GetFilteredRecipesIntegrationTest {

    private GetFilteredRecipesUseCase useCase;

    @Before
    public void setUp() {
        StubRecipeTagPersistence tagDB = new StubRecipeTagPersistence();
        StubRecipePersistence recipeDB = new StubRecipePersistence(tagDB);
        SearchServices searchServices = new SearchServices(recipeDB);
        FilterServices filterServices = new FilterServices();
        useCase = new GetFilteredRecipesUseCase(searchServices, filterServices);
    }

    // ── No filters → all recipes returned ────────────────────────────────────

    @Test
    public void testExecute_NoQueryNoTags_ReturnsAllRecipes() {
        List<Recipe> results = useCase.execute("", new ArrayList<>(), false);
        assertEquals(5, results.size());
    }

    @Test
    public void testExecute_NullQueryNullTags_ReturnsAllRecipes() {
        List<Recipe> results = useCase.execute(null, null, false);
        assertEquals(5, results.size());
    }

    // ── Search only ───────────────────────────────────────────────────────────

    @Test
    public void testExecute_QueryOnly_ReturnsMatchingRecipes() {
        List<Recipe> results = useCase.execute("Curry", new ArrayList<>(), false);
        assertEquals(1, results.size());
        assertEquals("Chicken Curry", results.get(0).getName());
    }

    @Test
    public void testExecute_QueryNoMatch_ReturnsEmpty() {
        List<Recipe> results = useCase.execute("XYZUnknown", new ArrayList<>(), false);
        assertTrue(results.isEmpty());
    }

    // ── Tag filter only ───────────────────────────────────────────────────────

    @Test
    public void testExecute_FilterByDinnerTag_ReturnsDinnerRecipes() {
        // Dinner(1): Spaghetti Bolognese and Chicken Curry
        List<Recipe> results = useCase.execute("", List.of(1), false);
        assertEquals(2, results.size());
    }

    @Test
    public void testExecute_FilterByVegetarianTag_ReturnsVegetarianRecipes() {
        // Vegetarian(3): Vegetable Fried Rice and Creamy Tomato Soup
        List<Recipe> results = useCase.execute("", List.of(3), false);
        assertEquals(2, results.size());
    }

    @Test
    public void testExecute_FilterByQuickMealTag_ReturnsQuickMealRecipes() {
        // Quick Meal(2): Vegetable Fried Rice and Pancakes
        List<Recipe> results = useCase.execute("", List.of(2), false);
        assertEquals(2, results.size());
    }

    @Test
    public void testExecute_FilterBySoupTag_ReturnsSoupRecipes() {
        // Soup(5): only Creamy Tomato Soup
        List<Recipe> results = useCase.execute("", List.of(5), false);
        assertEquals(1, results.size());
        assertEquals("Creamy Tomato Soup", results.get(0).getName());
    }

    // ── AND logic: multiple tags ───────────────────────────────────────────────

    @Test
    public void testExecute_FilterByQuickMealAndVegetarian_ReturnsOnlyBothMatch() {
        // Quick Meal(2) AND Vegetarian(3): only Vegetable Fried Rice has both
        List<Recipe> results = useCase.execute("", List.of(2, 3), false);
        assertEquals(1, results.size());
        assertEquals("Vegetable Fried Rice", results.get(0).getName());
    }

    @Test
    public void testExecute_FilterByTagsWithNoCommonRecipe_ReturnsEmpty() {
        // Dinner(1) AND Soup(5): no recipe has both
        List<Recipe> results = useCase.execute("", List.of(1, 5), false);
        assertTrue(results.isEmpty());
    }

    // ── Combined search + tag filter ──────────────────────────────────────────

    @Test
    public void testExecute_SearchAndFilter_NarrowsResults() {
        // Search "e" (matches many) AND filter Vegetarian(3)
        List<Recipe> results = useCase.execute("e", List.of(3), false);
        // Should include Vegetable Fried Rice and Creamy Tomato Soup (both have "e" and Vegetarian)
        assertTrue(results.stream().allMatch(r ->
                r.getRecipeTags().stream().anyMatch(t -> t.getTagName().equals("Vegetarian"))
        ));
    }

    @Test
    public void testExecute_SearchMatchesSingleRecipe_TagFilterKeepsIt() {
        // Search "Soup" → Creamy Tomato Soup; also has Soup(5)
        List<Recipe> results = useCase.execute("Soup", List.of(5), false);
        assertEquals(1, results.size());
        assertEquals("Creamy Tomato Soup", results.get(0).getName());
    }

    @Test
    public void testExecute_SearchMatchesSingleRecipe_TagFilterExcludesIt() {
        // Search "Soup" → Creamy Tomato Soup (has Soup+Vegetarian), filtered by Dinner(1) → no match
        List<Recipe> results = useCase.execute("Soup", List.of(1), false);
        assertTrue(results.isEmpty());
    }

    // ── Favorites-only mode ───────────────────────────────────────────────────

    @Test
    public void testExecute_FavoritesOnly_NoFilters_ReturnsOnlyFavorites() {
        // Favorites: Chicken Curry(2) and Pancakes(5)
        List<Recipe> results = useCase.execute("", new ArrayList<>(), true);
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(Recipe::isFavorite));
    }

    @Test
    public void testExecute_FavoritesOnly_FilterByDinner_ReturnsFavoriteDinnerRecipes() {
        // Favorites with Dinner(1): only Chicken Curry
        List<Recipe> results = useCase.execute("", List.of(1), true);
        assertEquals(1, results.size());
        assertEquals("Chicken Curry", results.get(0).getName());
    }

    @Test
    public void testExecute_FavoritesOnly_FilterByVegetarian_ReturnsEmpty() {
        // Favorites (Chicken Curry, Pancakes) — neither has Vegetarian(3)
        List<Recipe> results = useCase.execute("", List.of(3), true);
        assertTrue(results.isEmpty());
    }

    @Test
    public void testExecute_FavoritesOnly_SearchNonFavoriteName_ReturnsEmpty() {
        // "Spaghetti" matches Spaghetti Bolognese which is not a favorite
        List<Recipe> results = useCase.execute("Spaghetti", new ArrayList<>(), true);
        assertTrue(results.isEmpty());
    }
}
