package com.example.cookbook.IntegrationTest;

import static org.junit.Assert.*;

import com.example.cookbook.business.services.RecipeServices;
import com.example.cookbook.business.services.RecipeTagServices;
import com.example.cookbook.business.usecases.CreateRecipeWithTagsUseCase;
import com.example.cookbook.exceptions.BusinessRuleException;
import com.example.cookbook.models.Ingredient;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.models.Unit;
import com.example.cookbook.persistence.StubDB.StubRecipePersistence;
import com.example.cookbook.persistence.StubDB.StubRecipeTagPersistence;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * Integration tests for CreateRecipeWithTagsUseCase wired to the in-memory StubDB.
 * Verifies end-to-end recipe creation including tag resolution and persistence.
 *
 * Seeded tags: Dinner(1), Quick Meal(2), Vegetarian(3), Breakfast(4), Soup(5)
 * Seeded recipes: 5 recipes (IDs 1-5)
 */
public class CreateRecipeWithTagsIntegrationTest {

    private StubRecipePersistence recipeDB;
    private StubRecipeTagPersistence tagDB;
    private RecipeServices recipeServices;
    private RecipeTagServices tagServices;
    private CreateRecipeWithTagsUseCase useCase;

    @Before
    public void setUp() {
        tagDB = new StubRecipeTagPersistence();
        recipeDB = new StubRecipePersistence(tagDB);
        recipeServices = new RecipeServices(recipeDB);
        tagServices = new RecipeTagServices(recipeDB, tagDB);
        useCase = new CreateRecipeWithTagsUseCase(recipeServices, tagServices);
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private Recipe buildDraftRecipe(String name) {
        return new Recipe(
                0,
                name,
                List.of(new Ingredient("Flour", 2.0, Unit.CUP)),
                "Mix ingredients and cook until done properly.",
                20,
                4,
                new ArrayList<>(),
                false
        );
    }

    // ── Creation with tags ────────────────────────────────────────────────────

    @Test
    public void testExecute_CreatesRecipeWithAssignedTag() {
        Recipe draft = buildDraftRecipe("Garlic Bread");
        // Assign tag Dinner (ID 1)
        Recipe created = useCase.execute(draft, List.of(1));

        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals(1, created.getRecipeTags().size());
        assertEquals("Dinner", created.getRecipeTags().get(0).getTagName());
    }

    @Test
    public void testExecute_CreatesRecipeWithMultipleTags() {
        Recipe draft = buildDraftRecipe("Veggie Wrap");
        // Assign Quick Meal(2) and Vegetarian(3)
        Recipe created = useCase.execute(draft, List.of(2, 3));

        assertEquals(2, created.getRecipeTags().size());
    }

    @Test
    public void testExecute_CreatesRecipeWithNoTags() {
        Recipe draft = buildDraftRecipe("Plain Omelette");
        Recipe created = useCase.execute(draft, new ArrayList<>());

        assertNotNull(created);
        assertTrue(created.getRecipeTags().isEmpty());
    }

    @Test
    public void testExecute_NullTagIds_CreatesRecipeWithNoTags() {
        Recipe draft = buildDraftRecipe("Plain Rice");
        Recipe created = useCase.execute(draft, null);

        assertNotNull(created);
        assertTrue(created.getRecipeTags().isEmpty());
    }

    // ── Persistence verification ───────────────────────────────────────────────

    @Test
    public void testExecute_CreatedRecipeIsRetrievableFromDB() {
        Recipe draft = buildDraftRecipe("Garlic Bread");
        Recipe created = useCase.execute(draft, List.of(1));

        Recipe retrieved = recipeServices.getRecipeById(created.getId());
        assertEquals("Garlic Bread", retrieved.getName());
    }

    @Test
    public void testExecute_IncreasesTotalRecipeCount() {
        int before = recipeServices.getAllRecipes().size();
        useCase.execute(buildDraftRecipe("Garlic Bread"), List.of(1));
        assertEquals(before + 1, recipeServices.getAllRecipes().size());
    }

    @Test
    public void testExecute_TagsArePersisted() {
        Recipe created = useCase.execute(buildDraftRecipe("Veggie Wrap"), List.of(3));
        Recipe retrieved = recipeServices.getRecipeById(created.getId());

        assertEquals(1, retrieved.getRecipeTags().size());
        assertEquals("Vegetarian", retrieved.getRecipeTags().get(0).getTagName());
    }

    // ── Business rule enforcement ─────────────────────────────────────────────

    @Test(expected = BusinessRuleException.class)
    public void testExecute_DuplicateName_ThrowsBusinessRule() {
        // "Pancakes" is already seeded in the stub
        useCase.execute(buildDraftRecipe("Pancakes"), new ArrayList<>());
    }

    @Test(expected = BusinessRuleException.class)
    public void testExecute_QuickMealTagWithLongCookTime_ThrowsBusinessRule() {
        // Quick Meal tag (ID 2) requires cookingTime <= 30; using 60 violates the rule
        Recipe longCookRecipe = new Recipe(
                0,
                "Slow Cooked Stew",
                List.of(new Ingredient("Beef", 500.0, Unit.GRAM)),
                "Cook for a very long time until tender.",
                60,
                4,
                new ArrayList<>(),
                false
        );
        useCase.execute(longCookRecipe, List.of(2)); // Quick Meal
    }

    @Test(expected = IllegalArgumentException.class)
    public void testExecute_EmptyName_ThrowsIllegalArgument() {
        useCase.execute(buildDraftRecipe(""), List.of());
    }

    // ── New recipe gets a unique ID ───────────────────────────────────────────

    @Test
    public void testExecute_TwoRecipes_GetDistinctIds() {
        Recipe first = useCase.execute(buildDraftRecipe("Garlic Bread"), List.of());
        Recipe second = useCase.execute(buildDraftRecipe("French Toast"), List.of());

        assertNotEquals(first.getId(), second.getId());
    }

    // ── isFavorite is preserved from draft ────────────────────────────────────

    @Test
    public void testExecute_FavoriteStatusIsNotPreservedFromDraft() {
        // The use case always creates with isFavorite=false (from draft which is false)
        Recipe draft = new Recipe(
                0,
                "French Toast",
                List.of(new Ingredient("Egg", 2.0, Unit.PIECE)),
                "Dip bread in egg mix and fry until golden.",
                15,
                2,
                new ArrayList<>(),
                false
        );
        Recipe created = useCase.execute(draft, List.of());
        assertFalse(created.isFavorite());
    }
}
