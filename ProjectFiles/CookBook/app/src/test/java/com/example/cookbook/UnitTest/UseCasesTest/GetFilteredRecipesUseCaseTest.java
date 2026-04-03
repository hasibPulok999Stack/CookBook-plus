package com.example.cookbook.UnitTest.UseCasesTest;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import com.example.cookbook.business.services.FilterServices;
import com.example.cookbook.business.services.SearchServices;
import com.example.cookbook.business.usecases.GetFilteredRecipesUseCase;
import com.example.cookbook.models.Recipe;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GetFilteredRecipesUseCaseTest {

    private GetFilteredRecipesUseCase useCase;
    private SearchServices mockSearchServices;
    private FilterServices mockFilterServices;

    @Before
    public void setUp() {
        mockSearchServices = mock(SearchServices.class);
        mockFilterServices = mock(FilterServices.class);
        useCase = new GetFilteredRecipesUseCase(mockSearchServices, mockFilterServices);
    }

    // --- 1. VALID LOGIC: SEARCH & FILTER FLOW ---

    @Test
    public void testExecute_CoordinatesSearchAndFilter() {
        // Arrange
        String query = "Chicken";
        List<Integer> tagIds = Collections.singletonList(1);
        boolean favoritesOnly = false;

        // Use real empty lists as "Tokens". This avoids the "Unchecked assignment" warning
        // while still strictly testing Logic via assertSame.
        List<Recipe> searchPoolToken = new ArrayList<>();
        List<Recipe> finalResultsToken = new ArrayList<>();

        // Stubbing the logic flow
        when(mockSearchServices.searchRecipes(query, favoritesOnly)).thenReturn(searchPoolToken);
        when(mockFilterServices.getRecipesByTagIds(searchPoolToken, tagIds)).thenReturn(finalResultsToken);

        // Act
        List<Recipe> result = useCase.execute(query, tagIds, favoritesOnly);

        // ASSERT LOGIC: Verify the sequence and parameter hand-off
        verify(mockSearchServices).searchRecipes(query, favoritesOnly);
        verify(mockFilterServices).getRecipesByTagIds(searchPoolToken, tagIds);

        // ASSERT LOGIC: Verify Identity (Proves the use case didn't wrap or recreate the list)
        assertSame("The use case must return the exact list instance from FilterServices",
                finalResultsToken, result);
    }

    // --- 2. BRANCH LOGIC: FAVORITES ONLY ---

    @Test
    public void testExecute_PassesFavoritesFlagCorrectly() {
        // Arrange
        boolean favoritesOnly = true;
        // Stub to prevent NullPointerException during execution
        when(mockSearchServices.searchRecipes(anyString(), anyBoolean())).thenReturn(new ArrayList<>());

        // Act
        useCase.execute("", new ArrayList<>(), favoritesOnly);

        // ASSERT LOGIC: Verify the boolean flag logic reached the dependency
        verify(mockSearchServices).searchRecipes(anyString(), eq(true));
    }

    // --- 3. EDGE CASE: EMPTY INPUTS ---

    @Test
    public void testExecute_HandlesEmptyInputs() {
        // Arrange
        List<Recipe> emptyListToken = new ArrayList<>();
        when(mockSearchServices.searchRecipes(anyString(), anyBoolean())).thenReturn(emptyListToken);
        when(mockFilterServices.getRecipesByTagIds(anyList(), anyList())).thenReturn(emptyListToken);

        // Act
        List<Recipe> result = useCase.execute("", Collections.emptyList(), false);

        // Assert: Verify flow remains intact and parameters are passed correctly
        assertNotNull(result);
        verify(mockSearchServices).searchRecipes(eq(""), anyBoolean());
        verify(mockFilterServices).getRecipesByTagIds(eq(emptyListToken), anyList());
    }

    // --- 4. INVALID CASE: SERVICE FAILURE PROPAGATION ---

    @Test(expected = RuntimeException.class)
    public void testExecute_PropagatesSearchServiceExceptions() {
        // Logic: Errors in the first step must propagate immediately
        when(mockSearchServices.searchRecipes(anyString(), anyBoolean()))
                .thenThrow(new RuntimeException("Search Failed"));

        useCase.execute("error", Collections.emptyList(), false);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testExecute_PropagatesFilterServiceExceptions() {
        // Logic: Errors in the second step must propagate
        List<Recipe> mockPool = new ArrayList<>();
        when(mockSearchServices.searchRecipes(anyString(), anyBoolean())).thenReturn(mockPool);

        when(mockFilterServices.getRecipesByTagIds(anyList(), anyList()))
                .thenThrow(new IllegalArgumentException("Invalid Tags"));

        useCase.execute("query", Collections.singletonList(-1), false);
    }
}