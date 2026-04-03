package com.example.cookbook.UnitTest.ServicesTest;

import static org.mockito.Mockito.*;
import static org.junit.Assert.*;

import com.example.cookbook.business.constants.BusinessRuleConstants;
import com.example.cookbook.business.services.FavoriteServices;
import com.example.cookbook.exceptions.BusinessRuleException;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;

import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;

import java.util.ArrayList;
import java.util.List;

public class FavoriteServicesTest {
    private FavoriteServices service;
    private RecipeDataAccess mockRepo;

    @Before
    public void setUp() {
        mockRepo = mock(RecipeDataAccess.class);
        service = new FavoriteServices(mockRepo);
    }

    // --- CONSTRUCTOR ---
    @Test(expected = IllegalArgumentException.class)
    public void testConstructor_NullRepo() {
        new FavoriteServices(null);
    }

    // --- TOGGLE LOGIC ---

    @Test
    public void testToggleFavorite_CallsMark_WhenNotFavorite() {
        Recipe mockRecipe = mock(Recipe.class);
        when(mockRecipe.isFavorite()).thenReturn(false);
        when(mockRepo.getRecipeById(1)).thenReturn(mockRecipe);
        when(mockRepo.getFavoriteRecipes()).thenReturn(new ArrayList<>());

        try (MockedConstruction<Recipe> mocked = mockConstruction(Recipe.class)) {
            service.toggleFavorite(1);
            
            assertEquals("Should have constructed 1 new Recipe copy", 1, mocked.constructed().size());
            Recipe constructed = mocked.constructed().get(0);
            verify(mockRepo).updateRecipe(constructed);
        }
    }

    @Test
    public void testToggleFavorite_CallsRemove_WhenAlreadyFavorite() {
        Recipe mockRecipe = mock(Recipe.class);
        when(mockRecipe.isFavorite()).thenReturn(true);
        when(mockRepo.getRecipeById(1)).thenReturn(mockRecipe);

        try (MockedConstruction<Recipe> mocked = mockConstruction(Recipe.class)) {
            service.toggleFavorite(1);
            
            assertEquals("Should have constructed 1 new Recipe copy", 1, mocked.constructed().size());
            Recipe constructed = mocked.constructed().get(0);
            verify(mockRepo).updateRecipe(constructed);
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToggleFavorite_InvalidId() {
        service.toggleFavorite(0);
    }

    @Test(expected = BusinessRuleException.class) // Or whatever exception your service throws
    public void testToggleFavorite_RecipeNotFound_ThrowsException() {
        when(mockRepo.getRecipeById(999)).thenReturn(null);
        service.toggleFavorite(999);
    }


    // --- MARK AS FAVORITE ---

    @Test
    public void testMarkAsFavorite_NoOp_IfAlreadyFavorite() {
        Recipe mockRecipe = mock(Recipe.class);
        when(mockRecipe.isFavorite()).thenReturn(true);
        
        Recipe result = service.markAsFavorite(mockRecipe);

        assertEquals(mockRecipe, result);
        verify(mockRepo, never()).updateRecipe(any());
    }

    @Test(expected = BusinessRuleException.class)
    public void testMarkAsFavorite_LimitReached() {
        Recipe mockRecipe = mock(Recipe.class);
        when(mockRecipe.isFavorite()).thenReturn(false);

        List<Recipe> fullList = new ArrayList<>();
        for (int i = 0; i < BusinessRuleConstants.MAX_FAVORITES_COUNT; i++) {
            fullList.add(mock(Recipe.class));
        }
        when(mockRepo.getFavoriteRecipes()).thenReturn(fullList);

        service.markAsFavorite(mockRecipe);
    }

    @Test
    public void testMarkAsFavorite_AtLimitBoundary_Success() {
        Recipe mockRecipe = mock(Recipe.class);
        when(mockRecipe.isFavorite()).thenReturn(false);

        List<Recipe> almostFull = new ArrayList<>();
        // Fill until exactly 1 space is left
        for (int i = 0; i < BusinessRuleConstants.MAX_FAVORITES_COUNT - 1; i++) {
            almostFull.add(mock(Recipe.class));
        }
        when(mockRepo.getFavoriteRecipes()).thenReturn(almostFull);

        try (MockedConstruction<Recipe> mocked = mockConstruction(Recipe.class)) {
            service.markAsFavorite(mockRecipe);
            verify(mockRepo).updateRecipe(any());
        }
    }

    @Test
    public void testMarkAsFavorite_Success_UnderLimit() {
        Recipe mockRecipe = mock(Recipe.class);
        when(mockRecipe.isFavorite()).thenReturn(false);
        when(mockRepo.getFavoriteRecipes()).thenReturn(new ArrayList<>());

        try (MockedConstruction<Recipe> mocked = mockConstruction(Recipe.class)) {
            service.markAsFavorite(mockRecipe);
            
            assertEquals(1, mocked.constructed().size());
            Recipe constructed = mocked.constructed().get(0);
            verify(mockRepo).updateRecipe(constructed);
        }
    }

    // --- REMOVE FROM FAVORITE ---

    @Test
    public void testRemoveFromFavorites_NoOp_IfNotFavorite() {
        Recipe mockRecipe = mock(Recipe.class);
        when(mockRecipe.isFavorite()).thenReturn(false);
        
        Recipe result = service.removeFromFavorites(mockRecipe);

        assertEquals(mockRecipe, result);
        verify(mockRepo, never()).updateRecipe(any());
    }

    @Test
    public void testRemoveFromFavorites_Success_IfIsFavorite() {
        Recipe mockRecipe = mock(Recipe.class);
        when(mockRecipe.isFavorite()).thenReturn(true);

        try (MockedConstruction<Recipe> mocked = mockConstruction(Recipe.class)) {
            service.removeFromFavorites(mockRecipe);
            
            assertEquals(1, mocked.constructed().size());
            Recipe constructed = mocked.constructed().get(0);
            verify(mockRepo).updateRecipe(constructed);
        }
    }
}
