package com.example.cookbook.business;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import com.example.cookbook.business.RecipeServices;
import com.example.cookbook.business.constants.BusinessExceptionStrings;
import com.example.cookbook.exceptions.RecipeNotFoundException;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;

import java.util.ArrayList;
import java.util.List;

public class RecipeServicesTest {

    private RecipeServices recipeServices;

    @Mock
    private RecipeDataAccess recipeDataAccess;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        recipeServices = new RecipeServices(recipeDataAccess);
    }

    // -------------------------------------------------------------------------
    // getAllRecipes
    // -------------------------------------------------------------------------

    @Test
    public void testGetAllRecipes_WhenRecipesExist_ThenReturnList() {
        List<Recipe> mockList = new ArrayList<>();
        mockList.add(new Recipe(1, "Test", List.of("A"), "B", 10, 1, false));
        when(recipeDataAccess.getAllRecipes()).thenReturn(mockList);

        List<Recipe> result = recipeServices.getAllRecipes();
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(recipeDataAccess).getAllRecipes();
    }

    @Test
    public void testGetAllRecipes_WhenNoRecipesExist_ThenReturnEmptyList() {
        when(recipeDataAccess.getAllRecipes()).thenReturn(new ArrayList<>());
        List<Recipe> result = recipeServices.getAllRecipes();
        assertTrue(result.isEmpty());
        verify(recipeDataAccess).getAllRecipes();
    }

    // -------------------------------------------------------------------------
    // getRecipeById
    // -------------------------------------------------------------------------

    @Test
    public void testGetRecipeById_WhenIdIsValid_ThenReturnRecipe() {
        Recipe mockRecipe = new Recipe(1, "Test", List.of("A"), "B", 10, 1, false);
        when(recipeDataAccess.getRecipeById(1)).thenReturn(mockRecipe);

        Recipe result = recipeServices.getRecipeById(1);
        assertNotNull(result);
        assertEquals(1, result.getId());
        verify(recipeDataAccess).getRecipeById(1);
    }

    @Test
    public void testGetRecipeById_WhenIdIsZero_ThenThrowException() {
        assertThrows(IllegalArgumentException.class, () -> recipeServices.getRecipeById(0));
    }

    @Test
    public void testGetRecipeById_WhenIdIsNegative_ThenThrowException() {
        assertThrows(IllegalArgumentException.class, () -> recipeServices.getRecipeById(-5));
    }

    @Test
    public void testGetRecipeById_WhenRecipeNotFound_ThenThrowException() {
        when(recipeDataAccess.getRecipeById(99)).thenThrow(new RecipeNotFoundException("Not found"));
        assertThrows(RecipeNotFoundException.class, () -> recipeServices.getRecipeById(99));
    }

    // -------------------------------------------------------------------------
    // createRecipe
    // -------------------------------------------------------------------------

    @Test
    public void testCreateRecipe_WhenRecipeIsValid_ThenReturnCreatedRecipe() {
        Recipe newRecipe = new Recipe(0, "Test", List.of("A"), "B", 10, 1, false);
        Recipe returnedRecipe = new Recipe(1, "Test", List.of("A"), "B", 10, 1, false);
        when(recipeDataAccess.addRecipe(any(Recipe.class))).thenReturn(returnedRecipe);

        Recipe result = recipeServices.createRecipe(newRecipe);
        assertNotNull(result);
        assertEquals(1, result.getId());
        verify(recipeDataAccess).addRecipe(newRecipe);
    }

    @Test
    public void testCreateRecipe_WhenRecipeIsNull_ThenThrowException() {
        assertThrows(IllegalArgumentException.class, () -> recipeServices.createRecipe(null));
    }

    // -------------------------------------------------------------------------
    // updateRecipe
    // -------------------------------------------------------------------------

    @Test
    public void testUpdateRecipe_WhenRecipeIsValid_ThenReturnUpdatedRecipe() {
        Recipe updated = new Recipe(1, "Updated", List.of("A"), "B", 10, 1, false);
        when(recipeDataAccess.updateRecipe(updated)).thenReturn(updated);

        Recipe result = recipeServices.updateRecipe(updated);
        assertNotNull(result);
        assertEquals("Updated", result.getName());
        verify(recipeDataAccess).updateRecipe(updated);
    }

    @Test
    public void testUpdateRecipe_WhenIdIsInvalid_ThenThrowException() {
        Recipe invalid = new Recipe(0, "Updated", List.of("A"), "B", 10, 1, false);
        assertThrows(IllegalArgumentException.class, () -> recipeServices.updateRecipe(invalid));
    }

    // -------------------------------------------------------------------------
    // deleteRecipe
    // -------------------------------------------------------------------------

    @Test
    public void testDeleteRecipe_WhenIdIsValid_ThenReturnDeletedRecipe() {
        Recipe mockRecipe = new Recipe(1, "Test", List.of("A"), "B", 10, 1, false);
        when(recipeDataAccess.getRecipeById(1)).thenReturn(mockRecipe);
        when(recipeDataAccess.deleteRecipe(mockRecipe)).thenReturn(mockRecipe);

        Recipe result = recipeServices.deleteRecipe(1);
        assertNotNull(result);
        assertEquals(1, result.getId());
        verify(recipeDataAccess).deleteRecipe(mockRecipe);
    }

    // -------------------------------------------------------------------------
    // getFavoriteRecipes
    // -------------------------------------------------------------------------

    @Test
    public void testGetFavoriteRecipes_WhenCalled_ThenReturnFavorites() {
        List<Recipe> mockFavorites = List.of(new Recipe(1, "Fav", List.of(), "", 10, 1, true));
        when(recipeDataAccess.getFavoriteRecipes()).thenReturn(mockFavorites);

        List<Recipe> results = recipeServices.getFavoriteRecipes();
        assertEquals(1, results.size());
        verify(recipeDataAccess).getFavoriteRecipes();
    }

    // -------------------------------------------------------------------------
    // searchRecipesByName
    // -------------------------------------------------------------------------

    @Test
    public void testSearchRecipesByName_WhenNameIsValid_ThenReturnResults() {
        when(recipeDataAccess.searchRecipesByName("Chicken")).thenReturn(new ArrayList<>());
        recipeServices.searchRecipesByName("  Chicken  ");
        verify(recipeDataAccess).searchRecipesByName("Chicken");
    }

    @Test
    public void testSearchRecipesByName_WhenNameIsNull_ThenThrowException() {
        assertThrows(IllegalArgumentException.class, () -> recipeServices.searchRecipesByName(null));
    }

    @Test
    public void testSearchRecipesByName_WhenNameIsEmpty_ThenThrowException() {
        assertThrows(IllegalArgumentException.class, () -> recipeServices.searchRecipesByName(""));
    }

    @Test
    public void testSearchRecipesByName_WhenNameIsWhitespace_ThenThrowException() {
        assertThrows(IllegalArgumentException.class, () -> recipeServices.searchRecipesByName("   "));
    }

    // -------------------------------------------------------------------------
    // searchFavoriteRecipesByName
    // -------------------------------------------------------------------------

    @Test
    public void testSearchFavoriteRecipesByName_WhenNameIsValid_ThenReturnResults() {
        when(recipeDataAccess.searchFavoriteRecipesByName("Pasta")).thenReturn(new ArrayList<>());
        recipeServices.searchFavoriteRecipesByName("  Pasta  ");
        verify(recipeDataAccess).searchFavoriteRecipesByName("Pasta");
    }

    @Test
    public void testSearchFavoriteRecipesByName_WhenNameIsNull_ThenThrowException() {
        assertThrows(IllegalArgumentException.class, () -> recipeServices.searchFavoriteRecipesByName(null));
    }

    @Test
    public void testSearchFavoriteRecipesByName_WhenNameIsEmpty_ThenThrowException() {
        assertThrows(IllegalArgumentException.class, () -> recipeServices.searchFavoriteRecipesByName(""));
    }

    @Test
    public void testSearchFavoriteRecipesByName_WhenNameIsWhitespace_ThenThrowException() {
        assertThrows(IllegalArgumentException.class, () -> recipeServices.searchFavoriteRecipesByName(" \n\t "));
    }

    // -------------------------------------------------------------------------
    // toggleFavorite
    // -------------------------------------------------------------------------

    @Test
    public void testToggleFavorite_WhenCurrentlyFalse_ThenSetToTrue() {
        Recipe mockRecipe = new Recipe(1, "Test", List.of("A"), "B", 10, 1, false);
        when(recipeDataAccess.getRecipeById(1)).thenReturn(mockRecipe);

        recipeServices.toggleFavorite(1);

        assertTrue(mockRecipe.isFavorite());
        verify(recipeDataAccess).updateRecipe(mockRecipe);
    }

    @Test
    public void testToggleFavorite_WhenCurrentlyTrue_ThenSetToFalse() {
        Recipe mockRecipe = new Recipe(1, "Test", List.of("A"), "B", 10, 1, true);
        when(recipeDataAccess.getRecipeById(1)).thenReturn(mockRecipe);

        recipeServices.toggleFavorite(1);

        assertFalse(mockRecipe.isFavorite());
        verify(recipeDataAccess).updateRecipe(mockRecipe);
    }
}
