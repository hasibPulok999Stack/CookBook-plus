package com.example.cookbook.UnitTest.ValidationTest;

import static org.mockito.Mockito.*;

import com.example.cookbook.business.constants.BusinessRuleConstants;
import com.example.cookbook.business.validation.IngredientValidator;
import com.example.cookbook.exceptions.BusinessRuleException;
import com.example.cookbook.models.Ingredient;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;


public class IngredientValidatorTest {

    // --- 1. LIST LEVEL LOGIC (validateIngredientList) ---

    @Test(expected = IllegalArgumentException.class)
    public void testValidateIngredientList_NullList_ThrowsException() {
        IngredientValidator.validateIngredientList(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValidateIngredientList_EmptyList_ThrowsException() {
        IngredientValidator.validateIngredientList(Collections.emptyList());
    }

    @Test(expected = BusinessRuleException.class)
    public void testValidateIngredientList_DuplicateNames_ThrowsException() {
        // Logic: Should fail even if casing or spacing is different
        Ingredient ing1 = mock(Ingredient.class);
        when(ing1.getName()).thenReturn("Salt");
        when(ing1.getQuantity()).thenReturn(1.0);

        Ingredient ing2 = mock(Ingredient.class);
        when(ing2.getName()).thenReturn("  salt  "); // Normalized duplicate
        when(ing2.getQuantity()).thenReturn(2.0);

        IngredientValidator.validateIngredientList(Arrays.asList(ing1, ing2));
    }

    @Test
    public void testValidateIngredientList_ValidList_Passes() {
        Ingredient ing1 = mock(Ingredient.class);
        when(ing1.getName()).thenReturn("Sugar");
        when(ing1.getQuantity()).thenReturn(1.0);

        Ingredient ing2 = mock(Ingredient.class);
        when(ing2.getName()).thenReturn("Flour");
        when(ing2.getQuantity()).thenReturn(2.0);

        IngredientValidator.validateIngredientList(Arrays.asList(ing1, ing2));

        // Changed verify to atLeastOnce() to account for internal validator calls
        verify(ing1, atLeastOnce()).getName();
        verify(ing2, atLeastOnce()).getName();
    }

    // --- 2. SINGLE ITEM LOGIC (validateIngredient) ---

    @Test(expected = IllegalArgumentException.class)
    public void testValidateIngredient_NullItem_ThrowsException() {
        IngredientValidator.validateIngredient(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValidateIngredient_EmptyName_ThrowsException() {
        Ingredient mockIng = mock(Ingredient.class);
        when(mockIng.getName()).thenReturn("");
        IngredientValidator.validateIngredient(mockIng);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValidateIngredient_NullName_ThrowsException() {
        Ingredient mockIng = mock(Ingredient.class);
        when(mockIng.getName()).thenReturn(null);
        IngredientValidator.validateIngredient(mockIng);
    }

    // --- 3. NUMERICAL BOUNDARY LOGIC ---

    @Test
    public void testValidateIngredient_BoundaryQuantities_Passes() {
        Ingredient mockIng = mock(Ingredient.class);
        when(mockIng.getName()).thenReturn("Water");

        // Edge Case: Minimum allowed
        when(mockIng.getQuantity()).thenReturn(BusinessRuleConstants.MIN_INGREDIENT_QUANTITY);
        IngredientValidator.validateIngredient(mockIng);

        // Edge Case: Maximum allowed
        when(mockIng.getQuantity()).thenReturn(BusinessRuleConstants.MAX_INGREDIENT_QUANTITY);
        IngredientValidator.validateIngredient(mockIng);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValidateIngredient_QuantityTooLow_ThrowsException() {
        Ingredient mockIng = mock(Ingredient.class);
        when(mockIng.getName()).thenReturn("Pepper");
        // Logic: Below threshold
        when(mockIng.getQuantity()).thenReturn(BusinessRuleConstants.MIN_INGREDIENT_QUANTITY - 0.1);

        IngredientValidator.validateIngredient(mockIng);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValidateIngredient_QuantityTooHigh_ThrowsException() {
        Ingredient mockIng = mock(Ingredient.class);
        when(mockIng.getName()).thenReturn("Pepper");
        // Logic: Above threshold
        when(mockIng.getQuantity()).thenReturn(BusinessRuleConstants.MAX_INGREDIENT_QUANTITY + 1.0);

        IngredientValidator.validateIngredient(mockIng);
    }
}