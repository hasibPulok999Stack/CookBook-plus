package com.example.cookbook.UnitTest.ServicesTest;

import static org.mockito.Mockito.*;
import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

import com.example.cookbook.business.services.FavoriteServices;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;
import com.example.cookbook.exceptions.BusinessRuleException;

import java.util.ArrayList;
import java.util.Collections;

public class FavoriteServicesTest {
    private FavoriteServices service;
    private RecipeDataAccess mockRepo;

    @Before
    public void setUp() {
        mockRepo = mock(RecipeDataAccess.class);
        service = new FavoriteServices(mockRepo);
    }

    @Test(expected = BusinessRuleException.class)
    public void testMarkAsFavorite_ExceedingLimit_ThrowsException() {
        // Arrange: Mock a list of 50 recipes (assuming limit is 50)
        Recipe newRecipe = new Recipe(1, "New", new ArrayList<>(), "...", 5, 1, new ArrayList<>(), false);

        // Create a list of 50 recipes to simulate a full favorite list
        when(mockRepo.getFavoriteRecipes()).thenReturn(Collections.nCopies(50, mock(Recipe.class)));

        // Act
        service.markAsFavorite(newRecipe);
    }

    @Test
    public void testToggleFavorite_FromTrueToFalse() {
        // Arrange
        Recipe favRecipe = new Recipe(1, "Fav", new ArrayList<>(), "...", 5, 1, new ArrayList<>(), true);
        when(mockRepo.getRecipeById(1)).thenReturn(favRecipe);

        // Act
        service.toggleFavorite(1);

        // Assert: Verify it tried to save it as NOT a favorite
        verify(mockRepo).updateRecipe(argThat(r -> !r.isFavorite()));
    }
}
