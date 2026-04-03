package com.example.cookbook.UnitTest.UseCasesTest;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import com.example.cookbook.business.services.RecipeServices;
import com.example.cookbook.business.services.RecipeTagServices;
import com.example.cookbook.business.usecases.CreateRecipeWithTagsUseCase;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CreateRecipeWithTagsUseCaseTest {

    private CreateRecipeWithTagsUseCase useCase;
    private RecipeServices mockRecipeServices;
    private RecipeTagServices mockTagServices;

    @Before
    public void setUp() {
        mockRecipeServices = mock(RecipeServices.class);
        mockTagServices = mock(RecipeTagServices.class);
        useCase = new CreateRecipeWithTagsUseCase(mockRecipeServices, mockTagServices);
    }

    @Test
    public void testExecute_OrchestratesCreationFlow() {
        // Arrange
        Recipe draftRecipe = mock(Recipe.class);
        List<Integer> tagIds = Arrays.asList(1, 2);
        List<RecipeTag> resolvedTags = new ArrayList<>();
        resolvedTags.add(mock(RecipeTag.class));

        when(mockTagServices.getTagsByIds(tagIds)).thenReturn(resolvedTags);

        // Act
        try (MockedConstruction<Recipe> mockedRecipe = mockConstruction(Recipe.class)) {
            useCase.execute(draftRecipe, tagIds);

            // Logic Check: Did we resolve tags?
            verify(mockTagServices).getTagsByIds(tagIds);

            // Logic Check: Did we construct the new Recipe and pass it to the service?
            assertEquals(1, mockedRecipe.constructed().size());
            Recipe constructed = mockedRecipe.constructed().get(0);
            verify(mockRecipeServices).createRecipe(constructed);
        }
    }

    @Test
    public void testExecute_VerifyConstructorLogic() {
        // Arrange
        Recipe draftRecipe = mock(Recipe.class);
        when(draftRecipe.getName()).thenReturn("Logic Test Recipe");

        List<Integer> tagIds = Collections.singletonList(10); // Fixed "asList" warning
        List<RecipeTag> mockTags = new ArrayList<>();
        when(mockTagServices.getTagsByIds(tagIds)).thenReturn(mockTags);

        // We use an ArgumentCaptor to inspect the Recipe that was actually SENT to the service
        ArgumentCaptor<Recipe> recipeCaptor = ArgumentCaptor.forClass(Recipe.class);

        // Act
        try (MockedConstruction<Recipe> mockedRecipe = mockConstruction(Recipe.class)) {
            useCase.execute(draftRecipe, tagIds);

            // Assert
            verify(mockRecipeServices).createRecipe(recipeCaptor.capture());
            Recipe savedRecipe = recipeCaptor.getValue();

            // Logic Check: Was the constructed recipe the one we saved?
            assertEquals(mockedRecipe.constructed().get(0), savedRecipe);

            // Note: Since Recipe is mocked, we verify the COORDINATION logic:
            // The Use Case correctly pulled the name from draft and passed it to the new instance
            verify(draftRecipe).getName();
            verify(draftRecipe).getIngredients();
        }
    }

    @Test
    public void testExecute_HandlesEmptyTags_EdgeCase() {
        Recipe draftRecipe = mock(Recipe.class);
        List<Integer> emptyIds = Collections.emptyList(); // More idiomatic than new ArrayList()

        when(mockTagServices.getTagsByIds(emptyIds)).thenReturn(new ArrayList<>());

        try (MockedConstruction<Recipe> mockedRecipe = mockConstruction(Recipe.class)) {
            useCase.execute(draftRecipe, emptyIds);

            assertEquals(1, mockedRecipe.constructed().size());
            verify(mockRecipeServices).createRecipe(any(Recipe.class));
        }
    }

    @Test(expected = RuntimeException.class)
    public void testExecute_PropagatesExceptions_InvalidCase() {
        // Logic: Errors from dependencies should bubble up
        when(mockTagServices.getTagsByIds(anyList())).thenThrow(new RuntimeException("Service Failure"));

        useCase.execute(mock(Recipe.class), Collections.singletonList(1));
    }
}