package com.example.cookbook.IntegrationTest;

import static org.junit.Assert.*;

import com.example.cookbook.business.services.RecipeServices;
import com.example.cookbook.exceptions.BusinessRuleException;
import com.example.cookbook.exceptions.RecipeNotFoundException;
import com.example.cookbook.models.Ingredient;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.Unit;
import com.example.cookbook.persistence.StubDB.StubRecipePersistence;
import com.example.cookbook.persistence.StubDB.StubRecipeTagPersistence;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * Integration tests for RecipeServices wired to the in-memory StubDB.
 * No mocks — verifies that business logic and persistence interact correctly.
 */
public class RecipeServiceIntegrationTest {

    private StubRecipeTagPersistence tagDB;
    private StubRecipePersistence recipeDB;
    private RecipeServices recipeServices;

    // StubDB loads 5 recipes and 5 tags on construction.
    private static final int INITIAL_RECIPE_COUNT = 5;

    @Before
    public void setUp() {
        tagDB = new StubRecipeTagPersistence();
        recipeDB = new StubRecipePersistence(tagDB);
        recipeServices = new RecipeServices(recipeDB);
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private Recipe buildValidRecipe(String name) {
        return new Recipe(
                0,
                name,
                List.of(new Ingredient("Salt", 1.0, Unit.GRAM)),
                "Cook thoroughly until done well.",
                20,
                2,
                new ArrayList<>(),
                false
        );
    }

    // ── Read ──────────────────────────────────────────────────────────────────

    @Test
    public void testGetAllRecipes_ReturnsInitialStubData() {
        List<Recipe> recipes = recipeServices.getAllRecipes();
        assertEquals(INITIAL_RECIPE_COUNT, recipes.size());
    }

    @Test
    public void testGetRecipeById_ReturnsCorrectRecipe() {
        Recipe recipe = recipeServices.getRecipeById(1);
        assertNotNull(recipe);
        assertEquals("Spaghetti Bolognese", recipe.getName());
    }

    @Test(expected = RecipeNotFoundException.class)
    public void testGetRecipeById_NonExistentId_ThrowsNotFound() {
        recipeServices.getRecipeById(999);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetRecipeById_ZeroId_ThrowsIllegalArgument() {
        recipeServices.getRecipeById(0);
    }

    // ── Create ────────────────────────────────────────────────────────────────

    @Test
    public void testCreateRecipe_PersistsAndIsRetrievable() {
        Recipe draft = buildValidRecipe("Avocado Toast");
        Recipe created = recipeServices.createRecipe(draft);

        assertNotNull(created);
        assertTrue(created.getId() > 0);

        Recipe retrieved = recipeServices.getRecipeById(created.getId());
        assertEquals("Avocado Toast", retrieved.getName());
    }

    @Test
    public void testCreateRecipe_IncreasesTotalCount() {
        recipeServices.createRecipe(buildValidRecipe("Avocado Toast"));
        assertEquals(INITIAL_RECIPE_COUNT + 1, recipeServices.getAllRecipes().size());
    }

    @Test(expected = BusinessRuleException.class)
    public void testCreateRecipe_DuplicateName_ThrowsBusinessRule() {
        // "Spaghetti Bolognese" is already seeded in the stub
        recipeServices.createRecipe(buildValidRecipe("Spaghetti Bolognese"));
    }

    @Test(expected = BusinessRuleException.class)
    public void testCreateRecipe_DuplicateNameCaseInsensitive_ThrowsBusinessRule() {
        recipeServices.createRecipe(buildValidRecipe("spaghetti bolognese"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateRecipe_NullRecipe_ThrowsIllegalArgument() {
        recipeServices.createRecipe(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateRecipe_EmptyName_ThrowsIllegalArgument() {
        recipeServices.createRecipe(buildValidRecipe(""));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateRecipe_NoIngredients_ThrowsIllegalArgument() {
        Recipe recipe = new Recipe(
                0, "No Ingredient Recipe",
                new ArrayList<>(),
                "Some detailed instructions here.",
                20, 2,
                new ArrayList<>(),
                false
        );
        recipeServices.createRecipe(recipe);
    }

    // ── Update ────────────────────────────────────────────────────────────────

    @Test
    public void testUpdateRecipe_NameChangePersists() {
        Recipe original = recipeServices.getRecipeById(1);
        Recipe updated = new Recipe(
                original.getId(),
                "Spaghetti Carbonara",
                original.getIngredients(),
                original.getInstructions(),
                original.getCookingTime(),
                original.getServings(),
                original.getRecipeTags(),
                original.isFavorite()
        );

        recipeServices.updateRecipe(updated);

        Recipe retrieved = recipeServices.getRecipeById(1);
        assertEquals("Spaghetti Carbonara", retrieved.getName());
    }

    @Test
    public void testUpdateRecipe_InstructionsChangePersists() {
        Recipe original = recipeServices.getRecipeById(1);
        Recipe updated = new Recipe(
                original.getId(),
                original.getName(),
                original.getIngredients(),
                "New detailed cooking instructions.",
                original.getCookingTime(),
                original.getServings(),
                original.getRecipeTags(),
                original.isFavorite()
        );

        recipeServices.updateRecipe(updated);

        Recipe retrieved = recipeServices.getRecipeById(1);
        assertEquals("New detailed cooking instructions.", retrieved.getInstructions());
    }

    @Test
    public void testUpdateRecipe_SameNameAllowed() {
        // Updating a recipe without changing its name must not trigger duplicate error
        Recipe original = recipeServices.getRecipeById(1);
        Recipe updated = new Recipe(
                original.getId(),
                original.getName(),
                original.getIngredients(),
                "Refined instructions for the same dish.",
                original.getCookingTime(),
                original.getServings(),
                original.getRecipeTags(),
                original.isFavorite()
        );

        Recipe result = recipeServices.updateRecipe(updated);
        assertEquals(original.getName(), result.getName());
    }

    @Test(expected = BusinessRuleException.class)
    public void testUpdateRecipe_NameCollisionWithAnotherRecipe_ThrowsBusinessRule() {
        // Rename recipe 1 to recipe 2's name
        Recipe original = recipeServices.getRecipeById(1);
        Recipe updated = new Recipe(
                original.getId(),
                "Chicken Curry",
                original.getIngredients(),
                original.getInstructions(),
                original.getCookingTime(),
                original.getServings(),
                original.getRecipeTags(),
                original.isFavorite()
        );
        recipeServices.updateRecipe(updated);
    }

    // ── Delete ────────────────────────────────────────────────────────────────

    @Test
    public void testDeleteRecipe_ReducesTotalCount() {
        recipeServices.deleteRecipe(1);
        assertEquals(INITIAL_RECIPE_COUNT - 1, recipeServices.getAllRecipes().size());
    }

    @Test(expected = RecipeNotFoundException.class)
    public void testDeleteRecipe_ThenGetByIdThrowsNotFound() {
        recipeServices.deleteRecipe(1);
        recipeServices.getRecipeById(1);
    }

    @Test
    public void testDeleteRecipe_OtherRecipesRemainIntact() {
        recipeServices.deleteRecipe(1);
        Recipe recipe2 = recipeServices.getRecipeById(2);
        assertEquals("Chicken Curry", recipe2.getName());
    }
}
