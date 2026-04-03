package com.example.cookbook.UnitTest.ServicesTest;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import com.example.cookbook.business.constants.BusinessRuleConstants;
import com.example.cookbook.business.services.FilterServices;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class FilterServicesTest {

    private FilterServices filterServices;
    private List<Recipe> testPool;

    @Before
    public void setUp() {
        filterServices = new FilterServices();
        testPool = new ArrayList<>();

        // Set up a small pool of mocked recipes
        // Recipe 1: Tags [1, 2]
        testPool.add(createMockRecipeWithTags(Arrays.asList(1, 2)));
        // Recipe 2: Tags [1, 3]
        testPool.add(createMockRecipeWithTags(Arrays.asList(1, 3)));
        // Recipe 3: Tags [4]
        testPool.add(createMockRecipeWithTags(Collections.singletonList(4)));
    }

    // --- 1. VALID CASES ---

    @Test
    public void testGetRecipesByTagIds_StrictAndMatch_MultipleTags() {
        List<Integer> filterIds = Arrays.asList(1, 2);
        List<Recipe> result = filterServices.getRecipesByTagIds(testPool, filterIds);

        assertEquals(1, result.size());
        // Verify the result is the specific mock that has tags 1 and 2
        assertTrue(hasTag(result.get(0), 1));
        assertTrue(hasTag(result.get(0), 2));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetRecipesByTagIds_NullIdInList_ThrowsException() {
        // Triggers the "if (id == null)" branch in FilterValidator
        List<Integer> tagIdsWithNull = new ArrayList<>();
        tagIdsWithNull.add(1);
        tagIdsWithNull.add(null);

        filterServices.getRecipesByTagIds(testPool, tagIdsWithNull);
    }

    @Test
    public void testGetRecipesByTagIds_NoMatchFound() {
        List<Integer> filterIds = Arrays.asList(1, 4);
        List<Recipe> result = filterServices.getRecipesByTagIds(testPool, filterIds);

        assertEquals(0, result.size());
    }

    // --- 2. EDGE CASES (Internal applyStrictAndFilter Branches) ---

    @Test
    public void testGetRecipesByTagIds_EmptyTagList_ReturnsOriginalPool() {
        List<Recipe> result = filterServices.getRecipesByTagIds(testPool, new ArrayList<>());
        assertEquals(testPool.size(), result.size());
    }

    @Test
    public void testGetRecipesByTagIds_NullPool_ReturnsNull() {
        List<Recipe> result = filterServices.getRecipesByTagIds(null, Collections.singletonList(1));
        assertNull(result);
    }

    // --- 3. INVALID CASES (Validator Coverage) ---

    @Test(expected = IllegalArgumentException.class)
    public void testGetRecipesByTagIds_NullTagList_ThrowsException() {
        filterServices.getRecipesByTagIds(testPool, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetRecipesByTagIds_DuplicateTags_ThrowsException() {
        filterServices.getRecipesByTagIds(testPool, Arrays.asList(1, 1));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetRecipesByTagIds_InvalidIdValue_ThrowsException() {
        filterServices.getRecipesByTagIds(testPool, Collections.singletonList(-1));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetRecipesByTagIds_ExceedMaxTags_ThrowsException() {
        List<Integer> tooManyTags = new ArrayList<>();
        for (int i = 1; i <= BusinessRuleConstants.MAX_TAGS_PER_FILTER + 1; i++) {
            tooManyTags.add(i);
        }
        filterServices.getRecipesByTagIds(testPool, tooManyTags);
    }

    // --- HELPERS (Using Mocks to avoid constructor/setter issues) ---

    private Recipe createMockRecipeWithTags(List<Integer> tagIds) {
        Recipe mockRecipe = mock(Recipe.class);
        List<RecipeTag> tags = new ArrayList<>();

        for (Integer id : tagIds) {
            // Mock the tag objects too
            RecipeTag mockTag = mock(RecipeTag.class);
            when(mockTag.getTagId()).thenReturn(id);
            tags.add(mockTag);
        }

        when(mockRecipe.getRecipeTags()).thenReturn(tags);
        return mockRecipe;
    }

    private boolean hasTag(Recipe r, int tagId) {
        return r.getRecipeTags().stream().anyMatch(t -> t.getTagId() == tagId);
    }
}