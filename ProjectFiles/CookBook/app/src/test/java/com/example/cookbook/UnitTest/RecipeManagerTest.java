package com.example.cookbook.UnitTest;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;

import com.example.cookbook.business.RecipeManager;
import com.example.cookbook.business.services.*;
import com.example.cookbook.business.usecases.*;
import com.example.cookbook.exceptions.RecipeNotFoundException;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.DataTransferObject.RawIngredientData;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RecipeManagerTest {
    private RecipeManager manager;

    // MOCKED DEPENDENCIES
    private RecipeServices mockRecipeServices;
    private RecipeTagServices mockTagServices;
    private FavoriteServices mockFavoriteServices;
    private GetFilteredRecipesUseCase mockFilteredUseCase;
    private CreateRecipeWithTagsUseCase mockCreateUseCase;
    private UpdateRecipeWithTagsUseCase mockUpdateUseCase;

    @Before
    public void setUp() {
        mockRecipeServices = mock(RecipeServices.class);
        mockTagServices = mock(RecipeTagServices.class);
        mockFavoriteServices = mock(FavoriteServices.class);
        mockFilteredUseCase = mock(GetFilteredRecipesUseCase.class);
        mockCreateUseCase = mock(CreateRecipeWithTagsUseCase.class);
        mockUpdateUseCase = mock(UpdateRecipeWithTagsUseCase.class);

        manager = new RecipeManager(
                mockRecipeServices, mockTagServices, mockFavoriteServices,
                mockFilteredUseCase, mockCreateUseCase, mockUpdateUseCase
        );
    }

    private List<RawIngredientData> getDummyIngredients() {
        List<RawIngredientData> ingredients = new ArrayList<>();
        ingredients.add(new RawIngredientData("Salt", "1", com.example.cookbook.models.Unit.GRAM));
        return ingredients;
    }

    // --- 1. COORDINATION / DELEGATION LOGIC ---

    @Test
    public void testCreateRecipe_CoordinatesServices() {
        List<RawIngredientData> rawData = getDummyIngredients();

        try (MockedConstruction<Recipe> mocked = mockConstruction(Recipe.class)) {
            manager.createRecipeWithTags("Soup", rawData, "Boil", "10", "4", new ArrayList<>());

            // Verify mapping call
            verify(mockRecipeServices).mapToDomainIngredients(rawData);

            // Verify use case execution with the constructed mock
            assertEquals(1, mocked.constructed().size());
            verify(mockCreateUseCase).execute(eq(mocked.constructed().get(0)), anyList());
        }
    }

    @Test
    public void testToggleFavorite_DelegatesToService() {
        manager.toggleFavorite(50);
        verify(mockFavoriteServices).toggleFavorite(50);
    }

    @Test
    public void testGetFilteredResults_CoordinatesUseCase() {
        List<Integer> tagIds = Arrays.asList(1, 2);
        manager.getFilteredResults("Chicken", tagIds, true);
        verify(mockFilteredUseCase).execute("Chicken", tagIds, true);
    }

    @Test
    public void testDeleteRecipe_DelegatesToService() {
        manager.deleteRecipe(10);
        verify(mockRecipeServices).deleteRecipe(10);
    }

    @Test
    public void testGetRecipeById_DelegatesToService() {
        manager.getRecipeById(5);
        verify(mockRecipeServices).getRecipeById(5);
    }

    @Test
    public void testGetAllRecipes_DelegatesToService() {
        // 1. ARRANGE: Create a unique reference
        List<Recipe> expectedList = new ArrayList<>();
        when(mockRecipeServices.getAllRecipes()).thenReturn(expectedList);

        // 2. ACT
        List<Recipe> result = manager.getAllRecipes();

        // 3. ASSERT: Logic Check
        verify(mockRecipeServices).getAllRecipes();

        assertSame(expectedList, result);
    }

    @Test
    public void testUpdateRecipe_CoordinatesServices() {
        List<RawIngredientData> rawData = getDummyIngredients();
        List<Integer> tagIds = Arrays.asList(1, 2);

        // Act
        manager.updateRecipeWithTags(101, "New Name", rawData, "Steps", "20", "2", tagIds);

        // Assert: Verify orchestration logic
        verify(mockRecipeServices).mapToDomainIngredients(rawData);
        verify(mockUpdateUseCase).execute(eq(101), eq("New Name"), anyList(), eq("Steps"), eq(20), eq(2), eq(tagIds));
    }

    @Test
    public void testGetTagIdsFromNames_DelegatesToService() {
        List<String> names = Arrays.asList("Vegan", "Gluten-Free");
        manager.getTagIdsFromNames(names);
        verify(mockTagServices).getIdsFromNames(names);
    }

    @Test
    public void testGetAvailableTags_DelegatesToService() {
        manager.getAvailableTags();
        verify(mockTagServices).getAllTags();
    }

    // --- 2. INPUT VALIDATION & PARSING LOGIC (Edge Cases) ---

    @Test
    public void testCreateRecipe_BoundaryZero_IsAccepted() {
        try (MockedConstruction<Recipe> mocked = mockConstruction(Recipe.class)) {
            manager.createRecipeWithTags("Water", getDummyIngredients(), "Step 1", "0", "0", new ArrayList<>());

            // Verify the Recipe mock was created and passed to the use case
            assertEquals(1, mocked.constructed().size());
            verify(mockCreateUseCase).execute(eq(mocked.constructed().get(0)), anyList());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateRecipe_NonNumericPrepTime_ThrowsException() {
        manager.createRecipeWithTags("Cake", getDummyIngredients(), "Bake", "abc", "4", new ArrayList<>());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateRecipe_NegativeServings_ThrowsException() {
        manager.createRecipeWithTags("Smoothie", getDummyIngredients(), "Blend", "5", "-2", new ArrayList<>());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateRecipe_NegativePrepTime_ThrowsException() {
        manager.createRecipeWithTags("Soup", getDummyIngredients(), "...", "-10", "4", new ArrayList<>());
    }

    @Test(expected = RecipeNotFoundException.class)
    public void testUpdateRecipe_UseCaseThrowsException_Propagates() {
        when(mockUpdateUseCase.execute(anyInt(), anyString(), anyList(), anyString(), anyInt(), anyInt(), anyList()))
                .thenThrow(new RecipeNotFoundException("Not found"));

        manager.updateRecipeWithTags(999, "Fake", getDummyIngredients(), "...", "10", "4", new ArrayList<>());
    }

    // --- 3. TAG MANAGEMENT DELEGATION ---

    @Test
    public void testCreateNewTag_DelegatesToService() {
        manager.createNewTag("Keto");
        verify(mockTagServices).createTag("Keto");
    }

    @Test
    public void testDeleteTag_DelegatesToService() {
        manager.deleteTag(1);
        verify(mockTagServices).deleteTag(1);
    }
}
