package com.example.cookbook.business;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import com.example.cookbook.exceptions.RecipeNotFoundException;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.persistence.StubDatabase.StubPersistence;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;

import java.util.ArrayList;
import java.util.List;

public class RecipeServicesTest {

    private RecipeServices recipeServices; // Uses StubPersistence
    private RecipeServices mockitoRecipeServices; // Uses Mockito

    @Mock
    private RecipeDataAccess mockDataAccess;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        
        // Instance for Stub testing
        recipeServices = new RecipeServices(new StubPersistence());
        
        // Instance for Mockito testing
        mockitoRecipeServices = new RecipeServices(mockDataAccess);
    }

    // -------------------------------------------------------------------------
    // getAllRecipes (Stub)
    // -------------------------------------------------------------------------

    @Test
    public void testGetAllRecipes_Stub() {
        List<Recipe> result = recipeServices.getAllRecipes();
        assertNotNull(result);
        assertEquals(5, result.size());
    }

    // -------------------------------------------------------------------------
    // getRecipeById (Stub)
    // -------------------------------------------------------------------------

    @Test
    public void testGetRecipeById_Success_Stub() {
        Recipe result = recipeServices.getRecipeById(1);
        assertNotNull(result);
        assertEquals(1, result.getId());
    }

    @Test
    public void testGetRecipeById_InvalidId_Zero_Stub() {
        assertThrows(IllegalArgumentException.class, () -> recipeServices.getRecipeById(0));
    }

    @Test
    public void testGetRecipeById_InvalidId_Negative_Stub() {
        assertThrows(IllegalArgumentException.class, () -> recipeServices.getRecipeById(-1));
    }

    @Test
    public void testGetRecipeById_NotFound_Stub() {
        assertThrows(RecipeNotFoundException.class, () -> recipeServices.getRecipeById(999));
    }

    // -------------------------------------------------------------------------
    // createRecipe (Stub)
    // -------------------------------------------------------------------------

    @Test
    public void testCreateRecipe_Success_Stub() {
        Recipe newRecipe = new Recipe(0, "New Stub Recipe", List.of("Ing"), "Inst", 10, 1, false);
        Recipe result = recipeServices.createRecipe(newRecipe);
        assertNotNull(result);
        assertTrue(result.getId() > 0);
        assertEquals("New Stub Recipe", result.getName());
    }

    @Test
    public void testCreateRecipe_Null_Stub() {
        assertThrows(IllegalArgumentException.class, () -> recipeServices.createRecipe(null));
    }

    // -------------------------------------------------------------------------
    // updateRecipe (Stub)
    // -------------------------------------------------------------------------

    @Test
    public void testUpdateRecipe_Success_Stub() {
        Recipe existing = recipeServices.getRecipeById(1);
        Recipe updated = new Recipe(existing.getId(), "Updated Name", existing.getIngredients(), existing.getInstructions(), existing.getCookingTime(), existing.getServings(), existing.isFavorite());
        Recipe result = recipeServices.updateRecipe(updated);
        assertEquals("Updated Name", result.getName());
    }

    @Test
    public void testUpdateRecipe_Null_Stub() {
        assertThrows(IllegalArgumentException.class, () -> recipeServices.updateRecipe(null));
    }

    @Test
    public void testUpdateRecipe_InvalidId_Stub() {
        Recipe recipe = new Recipe(0, "Invalid", List.of("A"), "B", 10, 1, false);
        assertThrows(IllegalArgumentException.class, () -> recipeServices.updateRecipe(recipe));
    }

    // -------------------------------------------------------------------------
    // deleteRecipe (Stub)
    // -------------------------------------------------------------------------

    @Test
    public void testDeleteRecipe_Success_Stub() {
        int initialSize = recipeServices.getAllRecipes().size();
        Recipe deleted = recipeServices.deleteRecipe(1);
        assertNotNull(deleted);
        assertEquals(1, deleted.getId());
        assertEquals(initialSize - 1, recipeServices.getAllRecipes().size());
    }

    @Test
    public void testDeleteRecipe_InvalidId_Stub() {
        assertThrows(IllegalArgumentException.class, () -> recipeServices.deleteRecipe(-5));
    }

    @Test
    public void testDeleteRecipe_NotFound_Stub() {
        assertThrows(RecipeNotFoundException.class, () -> recipeServices.deleteRecipe(999));
    }

    // -------------------------------------------------------------------------
    // getFavoriteRecipes (Stub)
    // -------------------------------------------------------------------------

    @Test
    public void testGetFavoriteRecipes_Stub() {
        List<Recipe> favorites = recipeServices.getFavoriteRecipes();
        assertNotNull(favorites);
        // Initial stub has 2 favorites
        assertEquals(2, favorites.size());
    }

    // -------------------------------------------------------------------------
    // searchRecipesByName (Mockito)
    // -------------------------------------------------------------------------

    @Test
    public void testSearchRecipesByName_Success_Mockito() {
        List<Recipe> mockResults = new ArrayList<>();
        mockResults.add(new Recipe(1, "Chicken", List.of(), "", 10, 1, false));
        when(mockDataAccess.searchRecipesByName("Chicken")).thenReturn(mockResults);

        List<Recipe> result = mockitoRecipeServices.searchRecipesByName("  Chicken  ");
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(mockDataAccess).searchRecipesByName("Chicken");
    }

    @Test
    public void testSearchRecipesByName_Null_Mockito() {
        assertThrows(IllegalArgumentException.class, () -> mockitoRecipeServices.searchRecipesByName(null));
    }

    @Test
    public void testSearchRecipesByName_Empty_Mockito() {
        assertThrows(IllegalArgumentException.class, () -> mockitoRecipeServices.searchRecipesByName(""));
    }

    @Test
    public void testSearchRecipesByName_Whitespace_Mockito() {
        assertThrows(IllegalArgumentException.class, () -> mockitoRecipeServices.searchRecipesByName("   "));
    }

    // -------------------------------------------------------------------------
    // searchFavoriteRecipesByName (Mockito)
    // -------------------------------------------------------------------------

    @Test
    public void testSearchFavoriteRecipesByName_Success_Mockito() {
        List<Recipe> mockResults = new ArrayList<>();
        when(mockDataAccess.searchFavoriteRecipesByName("Pasta")).thenReturn(mockResults);

        List<Recipe> result = mockitoRecipeServices.searchFavoriteRecipesByName("  Pasta  ");
        assertNotNull(result);
        verify(mockDataAccess).searchFavoriteRecipesByName("Pasta");
    }

    @Test
    public void testSearchFavoriteRecipesByName_Null_Mockito() {
        assertThrows(IllegalArgumentException.class, () -> mockitoRecipeServices.searchFavoriteRecipesByName(null));
    }

    @Test
    public void testSearchFavoriteRecipesByName_Empty_Mockito() {
        assertThrows(IllegalArgumentException.class, () -> mockitoRecipeServices.searchFavoriteRecipesByName(""));
    }

    @Test
    public void testSearchFavoriteRecipesByName_Whitespace_Mockito() {
        assertThrows(IllegalArgumentException.class, () -> mockitoRecipeServices.searchFavoriteRecipesByName("   "));
    }

    // -------------------------------------------------------------------------
    // toggleFavorite (Mockito)
    // -------------------------------------------------------------------------

    @Test
    public void testToggleFavorite_ToTrue_Mockito() {
        Recipe mockRecipe = new Recipe(1, "Test", List.of("A"), "B", 10, 1, false);
        when(mockDataAccess.getRecipeById(1)).thenReturn(mockRecipe);

        mockitoRecipeServices.toggleFavorite(1);

        assertTrue(mockRecipe.isFavorite());
        verify(mockDataAccess).updateRecipe(mockRecipe);
    }

    @Test
    public void testToggleFavorite_ToFalse_Mockito() {
        Recipe mockRecipe = new Recipe(2, "Test", List.of("A"), "B", 10, 1, true);
        when(mockDataAccess.getRecipeById(2)).thenReturn(mockRecipe);

        mockitoRecipeServices.toggleFavorite(2);

        assertFalse(mockRecipe.isFavorite());
        verify(mockDataAccess).updateRecipe(mockRecipe);
    }

    @Test
    public void testToggleFavorite_InvalidId_Mockito() {
        assertThrows(IllegalArgumentException.class, () -> mockitoRecipeServices.toggleFavorite(0));
    }

    @Test
    public void testToggleFavorite_NotFound_Mockito() {
        when(mockDataAccess.getRecipeById(99)).thenThrow(new RecipeNotFoundException("Not found"));
        assertThrows(RecipeNotFoundException.class, () -> mockitoRecipeServices.toggleFavorite(99));
    }
}
