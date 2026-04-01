package com.example.cookbook.UnitTest.ServicesTest;

import static org.mockito.Mockito.*;
import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

import com.example.cookbook.business.services.SearchServices;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;

public class SearchServicesTest {
    private SearchServices service;
    private RecipeDataAccess mockRepo;

    @Before
    public void setUp() {
        mockRepo = mock(RecipeDataAccess.class);
        service = new SearchServices(mockRepo);
    }

    @Test
    public void testSearch_FavoritesOnly_CallsCorrectRepoMethod() {
        // Act
        service.searchRecipes("Cake", true);

        // Assert: Ensure it called the SPECIFIC favorites method, not the general one
        verify(mockRepo).searchFavoriteRecipesByName("Cake");
        verify(mockRepo, never()).searchRecipesByName(anyString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSearch_EmptyQuery_ThrowsException() {
        // This tests your SearchValidator integration
        service.searchRecipes("", false);
    }
}
