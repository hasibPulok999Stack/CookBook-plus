package com.example.cookbook.UnitTest.ServicesTest;

import static org.mockito.Mockito.*;
import static org.junit.Assert.*;

import com.example.cookbook.DataTransferObject.RawIngredientData;
import com.example.cookbook.business.constants.BusinessRuleConstants;
import com.example.cookbook.business.services.RecipeServices;
import com.example.cookbook.exceptions.BusinessRuleException;
import com.example.cookbook.models.Ingredient;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.Unit;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;

import org.junit.Before;
import org.junit.Test;


import java.util.ArrayList;
import java.util.List;

public class RecipeServicesTest {
    private RecipeServices service;
    private RecipeDataAccess mockRepo;

    @Before
    public void setUp() {
        mockRepo = mock(RecipeDataAccess.class);
        service = new RecipeServices(mockRepo);
    }

    private void setupMockToPassValidation(Recipe mockRecipe) {
        when(mockRecipe.getName()).thenReturn("Valid Name");
        when(mockRecipe.getInstructions()).thenReturn("Step 1: Instructions long enough to pass validation check.");
        when(mockRecipe.getCookingTime()).thenReturn(30);
        when(mockRecipe.getServings()).thenReturn(4);

        Ingredient mockIng = mock(Ingredient.class);
        when(mockIng.getName()).thenReturn("Salt");
        when(mockIng.getQuantity()).thenReturn(1.0);

        when(mockRecipe.getIngredients()).thenReturn(List.of(mockIng));
        when(mockRecipe.getRecipeTags()).thenReturn(new ArrayList<>());
    }

    // --- CONSTRUCTOR & DELEGATION ---

    @Test(expected = IllegalArgumentException.class)
    public void testConstructor_NullRepo() {
        new RecipeServices(null);
    }

    @Test
    public void testGetAllRecipes_Delegation() {
        service.getAllRecipes();
        verify(mockRepo).getAllRecipes();
    }

    @Test
    public void testGetRecipeById_Valid() {
        service.getRecipeById(1);
        verify(mockRepo).getRecipeById(1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetRecipeById_Invalid() {
        service.getRecipeById(0);
    }

    // --- CREATE & UPDATE LOGIC (BRANCH COVERAGE) ---

    @Test
    public void testCreateRecipe_Success() {
        Recipe mockRecipe = mock(Recipe.class);
        setupMockToPassValidation(mockRecipe);
        when(mockRepo.getAllRecipes()).thenReturn(new ArrayList<>());
        when(mockRepo.searchRecipesByName(anyString())).thenReturn(new ArrayList<>()); // Case: No duplicates

        service.createRecipe(mockRecipe);
        verify(mockRepo).addRecipe(mockRecipe);
    }

    @Test(expected = BusinessRuleException.class)
    public void testCreateRecipe_CapacityFull() {
        Recipe mockRecipe = mock(Recipe.class);
        setupMockToPassValidation(mockRecipe);

        List<Recipe> fullList = new ArrayList<>();
        for(int i = 0; i < BusinessRuleConstants.MAX_TOTAL_RECIPES; i++) {
            fullList.add(mock(Recipe.class));
        }
        when(mockRepo.getAllRecipes()).thenReturn(fullList);

        service.createRecipe(mockRecipe);
    }

    @Test(expected = BusinessRuleException.class)
    public void testCreateRecipe_DuplicateName_NewId() {
        Recipe mockRecipe = mock(Recipe.class);
        setupMockToPassValidation(mockRecipe);
        when(mockRecipe.getName()).thenReturn("Tacos");

        Recipe existing = mock(Recipe.class);
        when(existing.getName()).thenReturn("Tacos");
        when(existing.getId()).thenReturn(5);

        when(mockRepo.getAllRecipes()).thenReturn(new ArrayList<>());
        when(mockRepo.searchRecipesByName("Tacos")).thenReturn(List.of(existing));

        service.createRecipe(mockRecipe);
    }

    @Test
    public void testUpdateRecipe_Success_SelfMatch() {
        Recipe updating = mock(Recipe.class);
        setupMockToPassValidation(updating);
        when(updating.getId()).thenReturn(10);
        when(updating.getName()).thenReturn("Pasta");

        Recipe sameRecipe = mock(Recipe.class);
        when(sameRecipe.getId()).thenReturn(10);
        when(sameRecipe.getName()).thenReturn("Pasta");

        when(mockRepo.searchRecipesByName("Pasta")).thenReturn(List.of(sameRecipe));

        service.updateRecipe(updating);
        verify(mockRepo).updateRecipe(updating);
    }

    // --- DELETE LOGIC ---

    @Test
    public void testDeleteRecipe_Success() {
        Recipe mockRecipe = mock(Recipe.class);
        when(mockRepo.getRecipeById(1)).thenReturn(mockRecipe);

        service.deleteRecipe(1);

        verify(mockRepo).getRecipeById(1);
        verify(mockRepo).deleteRecipe(mockRecipe);
    }

    // --- MAPPING & PARSING (EDGE CASES) ---

    @Test
    public void testMapToDomainIngredients_NullAndEmpty() {
        assertTrue(service.mapToDomainIngredients(null).isEmpty());
        assertTrue(service.mapToDomainIngredients(new ArrayList<>()).isEmpty());
    }

    @Test
    public void testMapToDomainIngredients_Success() {
        RawIngredientData dto = new RawIngredientData("Sugar", "1.5", Unit.GRAM);
        List<Ingredient> result = service.mapToDomainIngredients(List.of(dto));
        assertEquals(1, result.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMapToDomainIngredients_InvalidQuantity() {
        RawIngredientData badDto = new RawIngredientData("Sugar", "invalid", Unit.GRAM);
        service.mapToDomainIngredients(List.of(badDto));
    }
}
