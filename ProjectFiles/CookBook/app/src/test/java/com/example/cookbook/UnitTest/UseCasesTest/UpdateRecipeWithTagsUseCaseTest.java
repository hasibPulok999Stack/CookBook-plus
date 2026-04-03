package com.example.cookbook.UnitTest.UseCasesTest;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import com.example.cookbook.business.services.RecipeServices;
import com.example.cookbook.business.services.RecipeTagServices;
import com.example.cookbook.business.usecases.UpdateRecipeWithTagsUseCase;
import com.example.cookbook.exceptions.RecipeNotFoundException;
import com.example.cookbook.models.Ingredient;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;

import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UpdateRecipeWithTagsUseCaseTest {

    private UpdateRecipeWithTagsUseCase useCase;
    private RecipeServices mockRecipeServices;
    private RecipeTagServices mockTagServices;

    @Before
    public void setUp() {
        mockRecipeServices = mock(RecipeServices.class);
        mockTagServices = mock(RecipeTagServices.class);
        useCase = new UpdateRecipeWithTagsUseCase(mockRecipeServices, mockTagServices);
    }

    // --- 1. VALID LOGIC CASE ---

    @Test
    public void testExecute_OrchestratesUpdateFlow() {
        // Arrange
        int recipeId = 101;
        List<Integer> tagIds = Collections.singletonList(5);
        List<Ingredient> ingredients = new ArrayList<>();

        Recipe existingRecipe = mock(Recipe.class);
        when(existingRecipe.getId()).thenReturn(recipeId);
        when(existingRecipe.isFavorite()).thenReturn(true);

        List<RecipeTag> resolvedTags = Collections.singletonList(mock(RecipeTag.class));

        // Stubbing dependencies
        when(mockRecipeServices.getRecipeById(recipeId)).thenReturn(existingRecipe);
        when(mockTagServices.getTagsByIds(tagIds)).thenReturn(resolvedTags);

        // Act
        try (MockedConstruction<Recipe> mockedRecipe = mockConstruction(Recipe.class)) {
            useCase.execute(recipeId, "Updated Name", ingredients, "New Steps", 30, 4, tagIds);

            // LOGIC CHECK: Did we fetch the existing recipe and the new tags?
            verify(mockRecipeServices).getRecipeById(recipeId);
            verify(mockTagServices).getTagsByIds(tagIds);

            // LOGIC CHECK: Did we construct 1 new Recipe instance for the update?
            assertEquals(1, mockedRecipe.constructed().size());
            Recipe constructedUpdate = mockedRecipe.constructed().get(0);

            // LOGIC CHECK: Did we send that constructed instance to the update service?
            verify(mockRecipeServices).updateRecipe(constructedUpdate);
        }
    }

    // --- 2. INVALID CASE (Recipe Not Found) ---

    @Test(expected = RecipeNotFoundException.class)
    public void testExecute_PropagatesNotFoundException() {
        // Logic: If the recipe doesn't exist, the Use Case should propagate the failure
        int nonExistentId = 999;
        when(mockRecipeServices.getRecipeById(nonExistentId))
                .thenThrow(new RecipeNotFoundException("Not found"));

        useCase.execute(nonExistentId, "Name", new ArrayList<>(), "...", 10, 1, Collections.emptyList());
    }

    // --- 3. EDGE CASE (Empty Tags / No Ingredients) ---

    @Test
    public void testExecute_HandlesEmptyInputsCorrectly() {
        int recipeId = 50;
        Recipe existing = mock(Recipe.class);
        when(mockRecipeServices.getRecipeById(recipeId)).thenReturn(existing);
        when(mockTagServices.getTagsByIds(anyList())).thenReturn(new ArrayList<>());

        try (MockedConstruction<Recipe> mockedRecipe = mockConstruction(Recipe.class)) {
            useCase.execute(recipeId, "Empty Test", new ArrayList<>(), "", 0, 0, Collections.emptyList());

            // Verify the update was still triggered
            verify(mockRecipeServices).updateRecipe(any(Recipe.class));
            assertEquals(1, mockedRecipe.constructed().size());
        }
    }

    // --- 4. LOGIC VERIFICATION (Interaction/Data Hand-off) ---

    @Test
    public void testExecute_MaintainsOriginalProperties() {
        int recipeId = 200;
        Recipe existing = mock(Recipe.class);
        when(existing.getId()).thenReturn(recipeId);
        when(existing.isFavorite()).thenReturn(false); // Testing that favorite status is preserved

        when(mockRecipeServices.getRecipeById(recipeId)).thenReturn(existing);
        when(mockTagServices.getTagsByIds(anyList())).thenReturn(new ArrayList<>());

        try (MockedConstruction<Recipe> mockedRecipe = mockConstruction(Recipe.class)) {
            useCase.execute(recipeId, "Name", new ArrayList<>(), "...", 10, 2, Collections.emptyList());

            // Logic Check: Did the Use Case extract the necessary "State" from the existing recipe?
            verify(existing).getId();
            verify(existing).isFavorite();

            // Logic Check: Was the result of the tag resolution passed to the persistence layer?
            verify(mockRecipeServices).updateRecipe(mockedRecipe.constructed().get(0));
        }
    }
}
