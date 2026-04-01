package com.example.cookbook.UnitTest.ServicesTest;

import static org.mockito.Mockito.*;
import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

import com.example.cookbook.business.services.RecipeTagServices;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;
import com.example.cookbook.persistence.interfaces.RecipeTagDataAccess;
import com.example.cookbook.exceptions.BusinessRuleException;
import java.util.ArrayList;
import java.util.List;

public class RecipeTagServicesTest {
    private RecipeTagServices service;
    private RecipeDataAccess mockRecipeRepo;
    private RecipeTagDataAccess mockTagRepo;

    @Before
    public void setUp() {
        mockRecipeRepo = mock(RecipeDataAccess.class);
        mockTagRepo = mock(RecipeTagDataAccess.class);
        service = new RecipeTagServices(mockRecipeRepo, mockTagRepo);
    }

    @Test
    public void testGetIdsFromNames_CaseInsensitiveMatch() {
        // Arrange
        List<RecipeTag> allTags = List.of(new RecipeTag(10, "Vegan"), new RecipeTag(20, "Spicy"));
        when(mockTagRepo.getAllTags()).thenReturn(allTags);

        // Act: Search with weird casing and spacing
        List<Integer> result = service.getIdsFromNames(List.of("  vegan ", "SPICY"));

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.contains(10));
        assertTrue(result.contains(20));
    }

    @Test
    public void testDeleteTag_RemovesFromRecipes_Cascade() {
        // Arrange
        RecipeTag tagToDelete = new RecipeTag(1, "OldTag");
        when(mockTagRepo.getTagById(1)).thenReturn(tagToDelete);

        // Create a recipe that HAS the tag
        List<RecipeTag> tags = new ArrayList<>();
        tags.add(tagToDelete);
        Recipe recipeWithTag = new Recipe(100, "Pasta", new ArrayList<>(), "...", 10, 2, tags, false);

        when(mockRecipeRepo.getAllRecipes()).thenReturn(List.of(recipeWithTag));

        // Act
        service.deleteTag(1);

        // Assert: Verify the tag was removed from the recipe object and updated
        assertFalse(recipeWithTag.getRecipeTags().contains(tagToDelete));
        verify(mockRecipeRepo).updateRecipe(recipeWithTag);
        verify(mockTagRepo).deleteTag(tagToDelete);
    }
}
