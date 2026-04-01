package com.example.cookbook.UnitTest.ServicesTest;

import static org.mockito.Mockito.*;
import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

import com.example.cookbook.business.services.FilterServices;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;

import java.util.ArrayList;
import java.util.List;

public class FilterServicesTest {

    private FilterServices service;
    private RecipeDataAccess mockRepo;

    @Before
    public void setUp() {
        // We mock the data access because FilterServices requires it in the constructor,
        // even if some methods (like the one below) mostly operate on the provided list.
        mockRepo = mock(RecipeDataAccess.class);
        service = new FilterServices(mockRepo);
    }

    @Test
    public void testGetRecipesByTagIds_StrictAndLogic() {
        // 1. Arrange: Create the Tags
        RecipeTag tag1 = new RecipeTag(1, "Vegan");
        RecipeTag tag2 = new RecipeTag(2, "Spicy");

        // 2. Arrange: Create Recipes with specific tag combinations
        // Recipe A: Has BOTH tags (Matches AND filter)
        Recipe recipeA = new Recipe(
                1, "Tofu Scramble", new ArrayList<>(), "Instructions",
                15, 2, List.of(tag1, tag2), false
        );

        // Recipe B: Has only ONE tag (Should be filtered out)
        Recipe recipeB = new Recipe(
                2, "Spicy Steak", new ArrayList<>(), "Instructions",
                20, 1, List.of(tag2), false
        );

        // Recipe C: Has NO matching tags
        Recipe recipeC = new Recipe(
                3, "Plain Bread", new ArrayList<>(), "Instructions",
                5, 4, new ArrayList<>(), false
        );

        List<Recipe> pool = List.of(recipeA, recipeB, recipeC);
        List<Integer> filterIds = List.of(1, 2); // We want recipes that are BOTH Vegan(1) AND Spicy(2)

        // 3. Act
        List<Recipe> result = service.getRecipesByTagIds(pool, filterIds);

        // 4. Assert
        assertEquals("Should only find 1 recipe matching both tags", 1, result.size());
        assertEquals("Tofu Scramble", result.get(0).getName());
    }

    @Test
    public void testGetRecipesByTagIds_EmptyFilter_ReturnsAll() {
        // Arrange
        Recipe recipe = new Recipe(1, "Test", new ArrayList<>(), "...", 5, 1, new ArrayList<>(), false);
        List<Recipe> pool = List.of(recipe);

        // Act: Passing an empty list or null should not filter anything
        List<Recipe> result = service.getRecipesByTagIds(pool, new ArrayList<>());

        // Assert
        assertEquals(1, result.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetRecipesByTagIds_InvalidId_ThrowsException() {
        // This tests the FilterValidator integration inside the service
        service.getRecipesByTagIds(new ArrayList<>(), List.of(-5));
    }
}
