package com.example.cookbook.UnitTest.ServicesTest;

import static org.mockito.Mockito.*;
import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

import com.example.cookbook.business.services.SearchServices;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;

public class SearchServicesTest {
    private SearchServices service;
    private RecipeDataAccess mockRepo;

    @Before
    public void setUp() {
        mockRepo = mock(RecipeDataAccess.class);
        service = new SearchServices(mockRepo);
    }

    // --- CONSTRUCTOR BRANCH ---
    @Test(expected = IllegalArgumentException.class)
    public void testConstructor_NullRepo_ThrowsException() {
        new SearchServices(null); // Hits the "if (recipeDataAccess == null)" branch
    }

    // --- EMPTY/NULL QUERY BRANCHES ---
    @Test
    public void testSearch_NullQuery_ReturnsAllRecipes() {
        service.searchRecipes(null, false); // Hits the "query == null" branch
        verify(mockRepo).getAllRecipes();
    }

    @Test
    public void testSearch_EmptyQuery_ReturnsAllRecipes() {
        service.searchRecipes("   ", false); // Hits the "query.trim().isEmpty()" branch
        verify(mockRepo).getAllRecipes();
    }

    @Test
    public void testSearch_EmptyQuery_FavoritesOnly_ReturnsFavoriteRecipes() {
        // Hits the internal "favoritesOnly ?" ternary inside the empty check
        service.searchRecipes("", true);
        verify(mockRepo).getFavoriteRecipes();
        verify(mockRepo, never()).getAllRecipes();
    }

    // --- VALID QUERY BRANCHES ---
    @Test
    public void testSearch_ValidQuery_ReturnsMatchingRecipes() {
        // Hits the standard "searchRecipesByName" branch
        service.searchRecipes("Pasta", false);
        verify(mockRepo).searchRecipesByName("Pasta");
    }

    @Test
    public void testSearch_ValidQuery_FavoritesOnly_ReturnsMatchingFavorites() {
        // Hits the final "favoritesOnly ?" ternary at the bottom of the method
        service.searchRecipes("Pasta", true);
        verify(mockRepo).searchFavoriteRecipesByName("Pasta");
        verify(mockRepo, never()).searchRecipesByName(anyString());
    }

    // --- VALIDATOR / EXCEPTION BRANCH ---
    @Test(expected = IllegalArgumentException.class)
    public void testSearch_InvalidQuery_BubblesUpException() {
        // Assuming your SearchValidator throws on length > 100 (check your constants)
        String longQuery = "a".repeat(200);
        service.searchRecipes(longQuery, false);
    }
}