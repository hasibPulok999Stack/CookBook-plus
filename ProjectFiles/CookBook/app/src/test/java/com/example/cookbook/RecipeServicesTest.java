package com.example.cookbook;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

import com.example.cookbook.business.RecipeServices;
import com.example.cookbook.business.constants.BusinessExceptionStrings;
import com.example.cookbook.exceptions.RecipeNotFoundException;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.persistence.StubDatabase.StubPersistence;

import java.util.List;

public class RecipeServicesTest {

    private RecipeServices recipeServices;

    @Before
    public void setUp() {
        recipeServices = new RecipeServices(new StubPersistence());
    }

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    public void testConstructor_NullDataAccess() {
        assertThrows(IllegalArgumentException.class, () -> {
            new RecipeServices(null);
        });
    }

    // -------------------------------------------------------------------------
    // getAllRecipes
    // -------------------------------------------------------------------------

    @Test
    public void testGetAllRecipes_ReturnsNonNull() {
        assertNotNull(recipeServices.getAllRecipes());
    }

    @Test
    public void testGetAllRecipes_ReturnsSeededRecipes() {
        List<Recipe> recipes = recipeServices.getAllRecipes();
        assertFalse(recipes.isEmpty());
    }

    // -------------------------------------------------------------------------
    // getRecipeById
    // -------------------------------------------------------------------------

    @Test
    public void testGetRecipeById_ValidId() {
        Recipe first = recipeServices.getAllRecipes().get(0);
        Recipe found = recipeServices.getRecipeById(first.getId());
        assertEquals(first.getId(), found.getId());
        assertEquals(first.getName(), found.getName());
    }

    @Test
    public void testGetRecipeById_InvalidId_Zero() {
        assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.getRecipeById(0);
        });
    }

    @Test
    public void testGetRecipeById_InvalidId_Negative() {
        assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.getRecipeById(-1);
        });
    }

    @Test
    public void testGetRecipeById_InvalidId_ErrorMessage() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.getRecipeById(0);
        });
        assertEquals(BusinessExceptionStrings.INVALID_ID, exception.getMessage());
    }

    @Test
    public void testGetRecipeById_NotFound() {
        assertThrows(RecipeNotFoundException.class, () -> {
            recipeServices.getRecipeById(9999);
        });
    }

    // -------------------------------------------------------------------------
    // createRecipe
    // -------------------------------------------------------------------------

    @Test
    public void testCreateRecipe_Valid() {
        Recipe newRecipe = new Recipe(0, "Test Recipe", List.of("Egg", "Milk"), "Mix and bake", 30, 2, false);
        Recipe created = recipeServices.createRecipe(newRecipe);
        assertNotNull(created);
        assertEquals("Test Recipe", created.getName());
        assertTrue(created.getId() > 0);
    }

    @Test
    public void testCreateRecipe_AppearsInGetAll() {
        int initialCount = recipeServices.getAllRecipes().size();
        Recipe newRecipe = new Recipe(0, "Test Recipe", List.of("Egg"), "Cook it", 10, 1, false);
        recipeServices.createRecipe(newRecipe);
        assertEquals(initialCount + 1, recipeServices.getAllRecipes().size());
    }

    @Test
    public void testCreateRecipe_NullRecipe() {
        assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.createRecipe(null);
        });
    }

    @Test
    public void testCreateRecipe_NullRecipe_ErrorMessage() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.createRecipe(null);
        });
        assertEquals(BusinessExceptionStrings.NULL_RECIPE, exception.getMessage());
    }

    @Test
    public void testCreateRecipe_NullName() {
        Recipe recipe = new Recipe(0, null, List.of("Egg"), "Cook it", 10, 1, false);
        assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.createRecipe(recipe);
        });
    }

    @Test
    public void testCreateRecipe_NullName_ErrorMessage() {
        Recipe recipe = new Recipe(0, null, List.of("Egg"), "Cook it", 10, 1, false);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.createRecipe(recipe);
        });
        assertEquals(BusinessExceptionStrings.EMPTY_NAME, exception.getMessage());
    }

    @Test
    public void testCreateRecipe_EmptyName() {
        Recipe recipe = new Recipe(0, "", List.of("Egg"), "Cook it", 10, 1, false);
        assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.createRecipe(recipe);
        });
    }

    @Test
    public void testCreateRecipe_EmptyName_ErrorMessage() {
        Recipe recipe = new Recipe(0, "  ", List.of("Egg"), "Cook it", 10, 1, false);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.createRecipe(recipe);
        });
        assertEquals(BusinessExceptionStrings.EMPTY_NAME, exception.getMessage());
    }

    @Test
    public void testCreateRecipe_NullIngredients() {
        Recipe recipe = new Recipe(0, "Test", null, "Cook it", 10, 1, false);
        assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.createRecipe(recipe);
        });
    }

    @Test
    public void testCreateRecipe_NullIngredients_ErrorMessage() {
        Recipe recipe = new Recipe(0, "Test", null, "Cook it", 10, 1, false);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.createRecipe(recipe);
        });
        assertEquals(BusinessExceptionStrings.EMPTY_INGREDIENTS, exception.getMessage());
    }

    @Test
    public void testCreateRecipe_EmptyIngredients() {
        Recipe recipe = new Recipe(0, "Test", List.of(), "Cook it", 10, 1, false);
        assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.createRecipe(recipe);
        });
    }

    @Test
    public void testCreateRecipe_EmptyIngredients_ErrorMessage() {
        Recipe recipe = new Recipe(0, "Test", List.of(), "Cook it", 10, 1, false);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.createRecipe(recipe);
        });
        assertEquals(BusinessExceptionStrings.EMPTY_INGREDIENTS, exception.getMessage());
    }

    @Test
    public void testCreateRecipe_NullInstructions() {
        Recipe recipe = new Recipe(0, "Test", List.of("Egg"), null, 10, 1, false);
        assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.createRecipe(recipe);
        });
    }

    @Test
    public void testCreateRecipe_NullInstructions_ErrorMessage() {
        Recipe recipe = new Recipe(0, "Test", List.of("Egg"), null, 10, 1, false);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.createRecipe(recipe);
        });
        assertEquals(BusinessExceptionStrings.EMPTY_INSTRUCTIONS, exception.getMessage());
    }

    @Test
    public void testCreateRecipe_EmptyInstructions() {
        Recipe recipe = new Recipe(0, "Test", List.of("Egg"), "", 10, 1, false);
        assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.createRecipe(recipe);
        });
    }

    @Test
    public void testCreateRecipe_EmptyInstructions_ErrorMessage() {
        Recipe recipe = new Recipe(0, "Test", List.of("Egg"), "  ", 10, 1, false);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.createRecipe(recipe);
        });
        assertEquals(BusinessExceptionStrings.EMPTY_INSTRUCTIONS, exception.getMessage());
    }

    @Test
    public void testCreateRecipe_InvalidCookingTime() {
        Recipe recipe = new Recipe(0, "Test", List.of("Egg"), "Cook it", 0, 1, false);
        assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.createRecipe(recipe);
        });
    }

    @Test
    public void testCreateRecipe_InvalidCookingTime_ErrorMessage() {
        Recipe recipe = new Recipe(0, "Test", List.of("Egg"), "Cook it", 0, 1, false);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.createRecipe(recipe);
        });
        assertEquals(BusinessExceptionStrings.INVALID_COOKING_TIME, exception.getMessage());
    }

    @Test
    public void testCreateRecipe_InvalidServings() {
        Recipe recipe = new Recipe(0, "Test", List.of("Egg"), "Cook it", 10, 0, false);
        assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.createRecipe(recipe);
        });
    }

    @Test
    public void testCreateRecipe_InvalidServings_ErrorMessage() {
        Recipe recipe = new Recipe(0, "Test", List.of("Egg"), "Cook it", 10, 0, false);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.createRecipe(recipe);
        });
        assertEquals(BusinessExceptionStrings.INVALID_SERVINGS, exception.getMessage());
    }

    // -------------------------------------------------------------------------
    // updateRecipe
    // -------------------------------------------------------------------------

    @Test
    public void testUpdateRecipe_Valid() {
        Recipe existing = recipeServices.getAllRecipes().get(0);
        Recipe updated = new Recipe(existing.getId(), "Updated Name", existing.getIngredients(),
                existing.getInstructions(), existing.getCookingTime(), existing.getServings(), existing.isFavorite());
        Recipe result = recipeServices.updateRecipe(updated);
        assertEquals("Updated Name", result.getName());
    }

    @Test
    public void testUpdateRecipe_PersistsChange() {
        Recipe existing = recipeServices.getAllRecipes().get(0);
        Recipe updated = new Recipe(existing.getId(), "Updated Name", existing.getIngredients(),
                existing.getInstructions(), existing.getCookingTime(), existing.getServings(), existing.isFavorite());
        recipeServices.updateRecipe(updated);
        assertEquals("Updated Name", recipeServices.getRecipeById(existing.getId()).getName());
    }

    @Test
    public void testUpdateRecipe_NullRecipe() {
        assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.updateRecipe(null);
        });
    }

    @Test
    public void testUpdateRecipe_InvalidId() {
        Recipe recipe = new Recipe(0, "Test", List.of("Egg"), "Cook it", 10, 1, false);
        assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.updateRecipe(recipe);
        });
    }

    @Test
    public void testUpdateRecipe_NotFound() {
        Recipe recipe = new Recipe(9999, "Ghost", List.of("Egg"), "Cook it", 10, 1, false);
        assertThrows(RecipeNotFoundException.class, () -> {
            recipeServices.updateRecipe(recipe);
        });
    }

    // -------------------------------------------------------------------------
    // deleteRecipe
    // -------------------------------------------------------------------------

    @Test
    public void testDeleteRecipe_Valid() {
        Recipe existing = recipeServices.getAllRecipes().get(0);
        Recipe deleted = recipeServices.deleteRecipe(existing.getId());
        assertNotNull(deleted);
        assertEquals(existing.getId(), deleted.getId());
    }

    @Test
    public void testDeleteRecipe_RemovedFromList() {
        Recipe existing = recipeServices.getAllRecipes().get(0);
        int id = existing.getId();
        recipeServices.deleteRecipe(id);
        assertThrows(RecipeNotFoundException.class, () -> {
            recipeServices.getRecipeById(id);
        });
    }

    @Test
    public void testDeleteRecipe_InvalidId() {
        assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.deleteRecipe(0);
        });
    }

    @Test
    public void testDeleteRecipe_NotFound() {
        assertThrows(RecipeNotFoundException.class, () -> {
            recipeServices.deleteRecipe(9999);
        });
    }

    // -------------------------------------------------------------------------
    // getFavoriteRecipes
    // -------------------------------------------------------------------------

    @Test
    public void testGetFavoriteRecipes_ReturnsNonNull() {
        assertNotNull(recipeServices.getFavoriteRecipes());
    }

    @Test
    public void testGetFavoriteRecipes_AllAreFavorites() {
        List<Recipe> favorites = recipeServices.getFavoriteRecipes();
        for (Recipe recipe : favorites) {
            assertTrue(recipe.isFavorite());
        }
    }

    @Test
    public void testGetFavoriteRecipes_CountMatchesSeededData() {
        // StubPersistance seeds 2 favorites: Chicken Curry and Pancakes
        assertEquals(2, recipeServices.getFavoriteRecipes().size());
    }

    // -------------------------------------------------------------------------
    // toggleFavorite
    // -------------------------------------------------------------------------

    @Test
    public void testToggleFavorite_FalseToTrue() {
        Recipe nonFavorite = recipeServices.getAllRecipes().stream()
                .filter(r -> !r.isFavorite())
                .findFirst()
                .orElseThrow();
        recipeServices.toggleFavorite(nonFavorite.getId());
        assertTrue(recipeServices.getRecipeById(nonFavorite.getId()).isFavorite());
    }

    @Test
    public void testToggleFavorite_TrueToFalse() {
        Recipe favorite = recipeServices.getAllRecipes().stream()
                .filter(Recipe::isFavorite)
                .findFirst()
                .orElseThrow();
        recipeServices.toggleFavorite(favorite.getId());
        assertFalse(recipeServices.getRecipeById(favorite.getId()).isFavorite());
    }

    @Test
    public void testToggleFavorite_InvalidId() {
        assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.toggleFavorite(0);
        });
    }

    @Test
    public void testToggleFavorite_NotFound() {
        assertThrows(RecipeNotFoundException.class, () -> {
            recipeServices.toggleFavorite(9999);
        });
    }

    // -------------------------------------------------------------------------
    // searchRecipesByName
    // -------------------------------------------------------------------------

    @Test
    public void testSearchRecipesByName_ExactMatch() {
        Recipe r1 = recipeServices.createRecipe(
                new Recipe(0, "Apple Pie", List.of("Apple"), "Bake", 30, 2, false));

        recipeServices.createRecipe(
                new Recipe(0, "Chicken Soup", List.of("Chicken"), "Cook", 20, 2, false));

        List<Recipe> results = recipeServices.searchRecipesByName("Apple Pie");

        assertEquals(1, results.size());
        assertEquals(r1.getName(), results.get(0).getName());
    }

    @Test
    public void testSearchRecipesByName_PartialMatch() {
        Recipe r1 = recipeServices.createRecipe(
                new Recipe(0, "Chicken Soup", List.of("Chicken"), "Cook", 20, 2, false));

        Recipe r2 = recipeServices.createRecipe(
                new Recipe(0, "Chicken Pasta", List.of("Chicken"), "Cook", 25, 2, false));

        List<Recipe> results = recipeServices.searchRecipesByName("Chicken");

        assertTrue(results.stream().anyMatch(r -> r.getId() == r1.getId()));
        assertTrue(results.stream().anyMatch(r -> r.getId() == r2.getId()));
    }

    @Test
    public void testSearchRecipesByName_CaseInsensitive() {
        Recipe r = recipeServices.createRecipe(
                new Recipe(0, "Pancakes", List.of("Flour"), "Cook", 15, 2, false));

        List<Recipe> results = recipeServices.searchRecipesByName("PANCAKES");

        assertTrue(results.stream().anyMatch(recipe -> recipe.getId() == r.getId()));
    }

    @Test
    public void testSearchRecipesByName_NoResults() {
        recipeServices.createRecipe(
                new Recipe(0, "Apple Pie", List.of("Apple"), "Bake", 30, 2, false));

        List<Recipe> results = recipeServices.searchRecipesByName("Burger");

        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    @Test
    public void testSearchRecipesByName_MultipleMatches() {
        Recipe r1 = recipeServices.createRecipe(
                new Recipe(0, "Chocolate Cake", List.of("Chocolate"), "Bake", 40, 3, false));

        Recipe r2 = recipeServices.createRecipe(
                new Recipe(0, "Chocolate Cookies", List.of("Chocolate"), "Bake", 25, 3, false));

        Recipe r3 = recipeServices.createRecipe(
                new Recipe(0, "Vanilla Cake", List.of("Vanilla"), "Bake", 40, 3, false));

        List<Recipe> results = recipeServices.searchRecipesByName("Chocolate");


        assertTrue(results.stream().anyMatch(recipe -> recipe.getId() == r1.getId()));
        assertTrue(results.stream().anyMatch(recipe -> recipe.getId() == r2.getId()));

        assertFalse(results.stream().anyMatch(recipe -> recipe.getId() == r3.getId()));
    }

    @Test
    public void testSearchRecipesByName_NullName() {
        assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.searchRecipesByName(null);
        });
    }

    @Test
    public void testSearchRecipesByName_EmptyName() {
        assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.searchRecipesByName("");
        });
    }

    @Test
    public void testSearchRecipesByName_WhitespaceName() {
        assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.searchRecipesByName("   ");
        });
    }

    @Test
    public void testSearchRecipesByName_TrimInput() {
        Recipe applePie = recipeServices.createRecipe(
                new Recipe(0, "Apple Pie", List.of("Apple"), "Bake", 30, 2, false));

        List<Recipe> results = recipeServices.searchRecipesByName("   Apple Pie   ");

        assertTrue(results.stream().anyMatch(recipe -> recipe.getId() == applePie.getId()));
    }

    // -------------------------------------------------------------------------
    // searchFavoriteRecipesByName
    // -------------------------------------------------------------------------

    @Test
    public void testSearchFavoriteRecipesByName_Valid_MatchesFavoriteOnly() {
        // Create one favorite and one non-favorite with similar names
        Recipe fav = recipeServices.createRecipe(
                new Recipe(0, "Chocolate Cake", List.of("Cocoa"), "Bake", 45, 8, true));
        Recipe nonFav = recipeServices.createRecipe(
                new Recipe(0, "Chocolate Pie", List.of("Cocoa"), "Bake", 30, 6, false));

        List<Recipe> results = recipeServices.searchFavoriteRecipesByName("Chocolate");

        // Should find the cake (favorite), but NOT the pie (non-favorite)
        assertTrue(results.stream().anyMatch(r -> r.getId() == fav.getId()));
        assertFalse(results.stream().anyMatch(r -> r.getId() == nonFav.getId()));
    }

    @Test
    public void testSearchFavoriteRecipesByName_PartialMatch() {
        Recipe fav = recipeServices.createRecipe(
                new Recipe(0, "Strawberry Shortcake", List.of("Berry"), "Mix", 20, 4, true));

        List<Recipe> results = recipeServices.searchFavoriteRecipesByName("berry");

        assertEquals(1, results.size());
        assertEquals(fav.getId(), results.get(0).getId());
    }

    @Test
    public void testSearchFavoriteRecipesByName_CaseInsensitive() {
        Recipe fav = recipeServices.createRecipe(
                new Recipe(0, "LEMON BAR", List.of("Lemon"), "Zest", 15, 12, true));

        List<Recipe> results = recipeServices.searchFavoriteRecipesByName("lemon");

        assertFalse(results.isEmpty());
        assertEquals(fav.getName(), results.get(0).getName());
    }

    @Test
    public void testSearchFavoriteRecipesByName_NoMatches_ReturnsEmpty() {
        recipeServices.createRecipe(
                new Recipe(0, "Zucchini Bread", List.of("Veg"), "Bake", 60, 1, true));

        List<Recipe> results = recipeServices.searchFavoriteRecipesByName("Beef");

        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    @Test
    public void testSearchFavoriteRecipesByName_NullName_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.searchFavoriteRecipesByName(null);
        });
    }

    @Test
    public void testSearchFavoriteRecipesByName_EmptyName_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.searchFavoriteRecipesByName("");
        });
    }

    @Test
    public void testSearchFavoriteRecipesByName_WhitespaceName_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            recipeServices.searchFavoriteRecipesByName("   ");
        });
    }

    @Test
    public void testSearchFavoriteRecipesByName_TrimInput() {
        Recipe fav = recipeServices.createRecipe(
                new Recipe(0, "Carrot Cake", List.of("Carrot"), "Bake", 40, 8, true));

        List<Recipe> results = recipeServices.searchFavoriteRecipesByName("  Carrot  ");

        assertEquals(1, results.size());
        assertEquals(fav.getId(), results.get(0).getId());
    }
}
