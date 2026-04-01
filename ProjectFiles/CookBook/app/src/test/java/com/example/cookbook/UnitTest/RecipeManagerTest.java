package com.example.cookbook.UnitTest;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*; // CRITICAL: Import Mockito

import org.junit.Before;
import org.junit.Test;

import com.example.cookbook.business.RecipeManager;
import com.example.cookbook.business.services.*;
import com.example.cookbook.business.usecases.*;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.DataTransferObject.RawIngredientData;
import java.util.ArrayList;
import java.util.List;

public class RecipeManagerTest {
    private RecipeManager manager;

    // MOCKED DEPENDENCIES (No Stubs!)
    private RecipeServices mockRecipeServices;
    private RecipeTagServices mockTagServices;
    private FavoriteServices mockFavoriteServices;
    private GetFilteredRecipesUseCase mockFilteredUseCase;
    private CreateRecipeWithTagsUseCase mockCreateUseCase;
    private UpdateRecipeWithTagsUseCase mockUpdateUseCase;

    @Before
    public void setUp() {
        // 1. Create Mocks for all dependencies
        mockRecipeServices = mock(RecipeServices.class);
        mockTagServices = mock(RecipeTagServices.class);
        mockFavoriteServices = mock(FavoriteServices.class);
        mockFilteredUseCase = mock(GetFilteredRecipesUseCase.class);
        mockCreateUseCase = mock(CreateRecipeWithTagsUseCase.class);
        mockUpdateUseCase = mock(UpdateRecipeWithTagsUseCase.class);

        // 2. Inject Mocks into the Manager
        manager = new RecipeManager(
                mockRecipeServices, mockTagServices, mockFavoriteServices,
                mockFilteredUseCase, mockCreateUseCase, mockUpdateUseCase
        );
    }

    private List<RawIngredientData> getDummyIngredients() {
        List<RawIngredientData> ingredients = new ArrayList<>();
        // Ensure you use the correct Unit enum from your models
        ingredients.add(new RawIngredientData("Salt", "1", com.example.cookbook.models.Unit.GRAM));
        return ingredients;
    }

    @Test
    public void testCreateRecipe_CoordinatesServices() {
        // 1. ARRANGE
        List<RawIngredientData> rawData = getDummyIngredients();

        // 2. ACT
        manager.createRecipeWithTags("Soup", rawData, "Boil", "10", "4", new ArrayList<>());

        // 3. ASSERT / VERIFY (This is the "Meaningful" Logic)
        // Verify the manager actually asked RecipeServices to map the DTOs to Domain objects
        verify(mockRecipeServices).mapToDomainIngredients(rawData);

        // Verify the manager actually triggered the Create Use Case
        verify(mockCreateUseCase).execute(any(Recipe.class), anyList());
    }

    @Test
    public void testCreateRecipe_CallsUseCaseCorrectly() {
        // ARRANGE
        String name = "Mock Soup";
        List<RawIngredientData> ingredients = getDummyIngredients(); // Use helper here!

        Recipe expectedRecipe = new Recipe(1, name, new ArrayList<>(), "...", 10, 2, new ArrayList<>(), false);
        when(mockCreateUseCase.execute(any(Recipe.class), anyList())).thenReturn(expectedRecipe);

        // ACT
        Recipe result = manager.createRecipeWithTags(name, ingredients, "Cook", "10", "2", new ArrayList<>());

        // ASSERT
        assertNotNull(result);
        verify(mockCreateUseCase).execute(any(Recipe.class), anyList());
    }

    @Test
    public void testCreateRecipe_TransformsIngredients() {
        // Arrange
        List<RawIngredientData> raw = getDummyIngredients();

        // Act
        manager.createRecipeWithTags("Soup", raw, "Cook", "10", "2", new ArrayList<>());

        // Assert/Verify
        // This proves the manager called the mapper service to transform DTOs into Domain Models
        verify(mockRecipeServices).mapToDomainIngredients(raw);
    }

    @Test
    public void testToggleFavorite_DelegatesToService() {
        // ACT
        manager.toggleFavorite(50);

        // ASSERT: Verify that manager talked to the right service
        verify(mockFavoriteServices).toggleFavorite(50);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateRecipe_NonNumericPrepTime_ThrowsException() {
        // ACT: Pass "abc" as prepTime
        manager.createRecipeWithTags("Cake", getDummyIngredients(), "Bake", "abc", "4", new ArrayList<>());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateRecipe_NegativeServings_ThrowsException() {
        // If your parseSafeInt doesn't check for negatives, you can add that check in manager
        manager.createRecipeWithTags("Smoothie", getDummyIngredients(), "Blend", "5", "-2", new ArrayList<>());
    }

    @Test(expected = com.example.cookbook.exceptions.RecipeNotFoundException.class)
    public void testUpdateRecipe_NonExistentId_ThrowsException() {
        // ARRANGE: Program the mock to throw an exception
        when(mockUpdateUseCase.execute(eq(999), anyString(), anyList(), anyString(), anyInt(), anyInt(), anyList()))
                .thenThrow(new com.example.cookbook.exceptions.RecipeNotFoundException("Recipe not found."));

        // ACT
        manager.updateRecipeWithTags(999, "Fake", getDummyIngredients(), "...", "10", "4", new ArrayList<>());
    }
}