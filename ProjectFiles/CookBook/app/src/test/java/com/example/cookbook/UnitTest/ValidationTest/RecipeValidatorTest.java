package com.example.cookbook.UnitTest.ValidationTest;

import static org.mockito.Mockito.*;

import com.example.cookbook.business.constants.BusinessRuleConstants;
import com.example.cookbook.business.validation.RecipeValidator;
import com.example.cookbook.exceptions.BusinessRuleException;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.models.Ingredient;

import org.junit.Before;
import org.junit.Test;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RecipeValidatorTest {

    private Recipe mockRecipe;

    @Before
    public void setUp() {
        mockRecipe = mock(Recipe.class);

        // Create a single valid mock ingredient to satisfy IngredientValidator
        Ingredient mockIngredient = mock(Ingredient.class);
        when(mockIngredient.getName()).thenReturn("Salt");
        when(mockIngredient.getQuantity()).thenReturn(1.0); // Assuming 1.0 is within valid range

        List<Ingredient> validIngredients = new ArrayList<>();
        validIngredients.add(mockIngredient);

        // Default valid behavior for mocks
        when(mockRecipe.getName()).thenReturn("Valid Name");
        when(mockRecipe.getInstructions()).thenReturn("This is a long enough instruction set for validation.");
        when(mockRecipe.getCookingTime()).thenReturn(30);
        when(mockRecipe.getServings()).thenReturn(4);

        when(mockRecipe.getIngredients()).thenReturn(validIngredients);
        when(mockRecipe.getRecipeTags()).thenReturn(new ArrayList<>());
    }

    // --- 1. BASIC FIELD LOGIC ---

    @Test(expected = IllegalArgumentException.class)
    public void testValidateRecipe_NullRecipe_ThrowsException() {
        RecipeValidator.validateRecipe(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValidateRecipe_EmptyName_ThrowsException() {
        when(mockRecipe.getName()).thenReturn("");
        RecipeValidator.validateRecipe(mockRecipe);
    }

    // --- 2. NUMERICAL BOUNDARY LOGIC ---

    @Test(expected = IllegalArgumentException.class)
    public void testValidateRecipe_CookingTimeTooHigh_ThrowsException() {
        when(mockRecipe.getCookingTime()).thenReturn(BusinessRuleConstants.MAX_COOKING_TIME_MINUTES + 1);
        RecipeValidator.validateRecipe(mockRecipe);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValidateRecipe_ServingsTooLow_ThrowsException() {
        when(mockRecipe.getServings()).thenReturn(BusinessRuleConstants.MIN_SERVINGS - 1);
        RecipeValidator.validateRecipe(mockRecipe);
    }

    // --- 3. DEEP LOGIC: INSTRUCTION DEPTH ---

    @Test(expected = IllegalArgumentException.class)
    public void testValidateRecipe_InstructionsTooShort_ThrowsException() {
        // String shorter than MIN_INSTRUCTION_LENGTH constant
        when(mockRecipe.getInstructions()).thenReturn("Short");
        RecipeValidator.validateRecipe(mockRecipe);
    }

    // --- 4. DEEP LOGIC: SERVINGS CONSISTENCY (Cross-Field) ---

    @Test(expected = BusinessRuleException.class)
    public void testValidateRecipe_InconsistentServings_ThrowsException() {
        // 1. Create a list that exceeds the threshold
        List<Ingredient> manyIngredients = new ArrayList<>();
        for (int i = 0; i < BusinessRuleConstants.INGREDIENT_COUNT_THRESHOLD + 1; i++) {
            Ingredient ing = mock(Ingredient.class);
            when(ing.getName()).thenReturn("Ingredient " + i); // Unique names to avoid Duplicate Exception
            when(ing.getQuantity()).thenReturn(1.0);
            manyIngredients.add(ing);
        }

        when(mockRecipe.getIngredients()).thenReturn(manyIngredients);
        when(mockRecipe.getServings()).thenReturn(BusinessRuleConstants.MIN_SERVINGS_FOR_COMPLEX_RECIPE - 1);

        RecipeValidator.validateRecipe(mockRecipe);
    }

    // --- 5. DEEP LOGIC: TAG COUNT & CONSISTENCY ---

    @Test(expected = BusinessRuleException.class)
    public void testValidateTagCount_TooManyTags_ThrowsException() {
        List<RecipeTag> tooManyTags = new ArrayList<>(Collections.nCopies(BusinessRuleConstants.MAX_TAGS_PER_RECIPE + 1, mock(RecipeTag.class)));
        RecipeValidator.validateTagCount(tooManyTags);
    }

    @Test(expected = BusinessRuleException.class)
    public void testValidateRecipe_InconsistentQuickMeal_ThrowsException() {
        // Ensure we still have the valid ingredient from setUp() or add one here
        // Ingredients are already set in @Before, so we focus on the Tags and Time

        RecipeTag quickTag = mock(RecipeTag.class);
        when(quickTag.getTagName()).thenReturn(BusinessRuleConstants.QUICK_MEAL_TAG_NAME);
        when(mockRecipe.getRecipeTags()).thenReturn(Collections.singletonList(quickTag));

        when(mockRecipe.getCookingTime()).thenReturn(BusinessRuleConstants.QUICK_MEAL_THRESHOLD + 1);

        RecipeValidator.validateRecipe(mockRecipe);
    }

    // --- 6. UPDATE LOGIC & ORCHESTRATION ---

    @Test
    public void testValidateRecipeForUpdate_ValidIdAndRecipe_Passes() {
        when(mockRecipe.getId()).thenReturn(1); // Positive ID for BaseValidator
        RecipeValidator.validateRecipeForUpdate(mockRecipe);

        verify(mockRecipe).getId(); // Verify logic reached the ID check
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValidateRecipeForUpdate_InvalidId_ThrowsException() {
        when(mockRecipe.getId()).thenReturn(0); // Should fail BaseValidator.validateId
        RecipeValidator.validateRecipeForUpdate(mockRecipe);
    }

    // --- 7. SUCCESS PATH (Logic Coverage) ---

    @Test
    public void testValidateRecipe_FullValidRecipe_PassesAllChecks() {
        // Using the @Before defaults
        RecipeValidator.validateRecipe(mockRecipe);

        // Verify cross-field logic was executed
        verify(mockRecipe, atLeastOnce()).getIngredients();
        verify(mockRecipe, atLeastOnce()).getRecipeTags();
    }
}
