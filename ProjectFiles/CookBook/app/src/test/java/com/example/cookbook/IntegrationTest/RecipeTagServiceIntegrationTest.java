package com.example.cookbook.IntegrationTest;

import static org.junit.Assert.*;

import com.example.cookbook.business.services.RecipeTagServices;
import com.example.cookbook.exceptions.BusinessRuleException;
import com.example.cookbook.exceptions.RecipeTagNotFoundException;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.persistence.StubDB.StubRecipePersistence;
import com.example.cookbook.persistence.StubDB.StubRecipeTagPersistence;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

/**
 * Integration tests for RecipeTagServices wired to the in-memory StubDB.
 * Verifies tag lifecycle and cascade behaviour without mocks.
 */
public class RecipeTagServiceIntegrationTest {

    private StubRecipeTagPersistence tagDB;
    private StubRecipePersistence recipeDB;
    private RecipeTagServices tagServices;

    // StubDB seeds: Dinner(1), Quick Meal(2), Vegetarian(3), Breakfast(4), Soup(5)
    private static final int INITIAL_TAG_COUNT = 5;

    @Before
    public void setUp() {
        tagDB = new StubRecipeTagPersistence();
        recipeDB = new StubRecipePersistence(tagDB);
        tagServices = new RecipeTagServices(recipeDB, tagDB);
    }

    // ── Read ──────────────────────────────────────────────────────────────────

    @Test
    public void testGetAllTags_ReturnsInitialStubData() {
        List<RecipeTag> tags = tagServices.getAllTags();
        assertEquals(INITIAL_TAG_COUNT, tags.size());
    }

    @Test
    public void testGetTagById_ReturnsCorrectTag() {
        RecipeTag tag = tagServices.getTagById(1);
        assertNotNull(tag);
        assertEquals("Dinner", tag.getTagName());
    }

    @Test(expected = RecipeTagNotFoundException.class)
    public void testGetTagById_NonExistentId_ThrowsNotFound() {
        tagServices.getTagById(999);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetTagById_ZeroId_ThrowsIllegalArgument() {
        tagServices.getTagById(0);
    }

    // ── Create ────────────────────────────────────────────────────────────────

    @Test
    public void testCreateTag_PersistsAndIsRetrievable() {
        RecipeTag created = tagServices.createTag("Dessert");

        assertNotNull(created);
        assertTrue(created.getTagId() > 0);
        assertEquals("Dessert", created.getTagName());

        RecipeTag retrieved = tagServices.getTagById(created.getTagId());
        assertEquals("Dessert", retrieved.getTagName());
    }

    @Test
    public void testCreateTag_IncreasesTotalCount() {
        tagServices.createTag("Dessert");
        assertEquals(INITIAL_TAG_COUNT + 1, tagServices.getAllTags().size());
    }

    @Test(expected = BusinessRuleException.class)
    public void testCreateTag_DuplicateName_ThrowsBusinessRule() {
        // "Dinner" is already seeded
        tagServices.createTag("Dinner");
    }

    @Test(expected = BusinessRuleException.class)
    public void testCreateTag_DuplicateNameCaseInsensitive_ThrowsBusinessRule() {
        tagServices.createTag("dinner");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateTag_BlankName_ThrowsIllegalArgument() {
        tagServices.createTag("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateTag_NullName_ThrowsIllegalArgument() {
        tagServices.createTag(null);
    }

    // ── Delete ────────────────────────────────────────────────────────────────

    @Test
    public void testDeleteTag_ReducesTotalCount() {
        tagServices.deleteTag(5); // Soup(5) — not assigned to many recipes
        assertEquals(INITIAL_TAG_COUNT - 1, tagServices.getAllTags().size());
    }

    @Test(expected = RecipeTagNotFoundException.class)
    public void testDeleteTag_ThenGetByIdThrowsNotFound() {
        tagServices.deleteTag(5);
        tagServices.getTagById(5);
    }

    @Test
    public void testDeleteTag_CascadesRemovalFromRecipes() {
        // Soup(5) is assigned to Creamy Tomato Soup (recipe 4)
        // After deleting the tag, recipe 4 should no longer contain it
        tagServices.deleteTag(5);

        Recipe recipe4 = recipeDB.getRecipeById(4);
        boolean hasSoupTag = recipe4.getRecipeTags().stream()
                .anyMatch(t -> t.getTagName().equals("Soup"));
        assertFalse(hasSoupTag);
    }

    @Test
    public void testDeleteTag_OtherRecipeTagsRemainIntact() {
        // Deleting Soup(5) should not remove Vegetarian(3) from recipe 4
        tagServices.deleteTag(5);

        Recipe recipe4 = recipeDB.getRecipeById(4);
        boolean hasVegetarianTag = recipe4.getRecipeTags().stream()
                .anyMatch(t -> t.getTagName().equals("Vegetarian"));
        assertTrue(hasVegetarianTag);
    }

    // ── Name lookup ───────────────────────────────────────────────────────────

    @Test
    public void testGetIdsFromNames_ReturnsMatchingIds() {
        List<Integer> ids = tagServices.getIdsFromNames(List.of("Dinner", "Soup"));
        assertEquals(2, ids.size());
        assertTrue(ids.contains(1)); // Dinner
        assertTrue(ids.contains(5)); // Soup
    }

    @Test
    public void testGetIdsFromNames_CaseInsensitiveMatch() {
        List<Integer> ids = tagServices.getIdsFromNames(List.of("dinner"));
        assertEquals(1, ids.size());
    }

    @Test
    public void testGetIdsFromNames_EmptyInput_ReturnsEmptyList() {
        List<Integer> ids = tagServices.getIdsFromNames(List.of());
        assertTrue(ids.isEmpty());
    }

    @Test
    public void testGetIdsFromNames_NullInput_ReturnsEmptyList() {
        List<Integer> ids = tagServices.getIdsFromNames(null);
        assertTrue(ids.isEmpty());
    }
}
