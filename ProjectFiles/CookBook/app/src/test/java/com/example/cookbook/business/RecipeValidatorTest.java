package com.example.cookbook.business;

import org.junit.Test;
import static org.junit.Assert.*;

import com.example.cookbook.business.validation.RecipeValidator;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.business.constants.BusinessExceptionStrings;

import java.util.List;
import java.util.ArrayList;

public class RecipeValidatorTest {

    // -------------------------------------------------------------------------
    // validateId
    // -------------------------------------------------------------------------

    @Test
    public void testValidateId_WhenIdIsPositive_ThenNoExceptionThrown() {
        RecipeValidator.validateId(1);
        RecipeValidator.validateId(Integer.MAX_VALUE);
    }

    @Test
    public void testValidateId_WhenIdIsZero_ThenThrowException() {
        assertThrows(IllegalArgumentException.class, () -> RecipeValidator.validateId(0));
    }

    @Test
    public void testValidateId_WhenIdIsNegative_ThenThrowException() {
        assertThrows(IllegalArgumentException.class, () -> RecipeValidator.validateId(-1));
    }

    // -------------------------------------------------------------------------
    // validateRecipe
    // -------------------------------------------------------------------------

    @Test
    public void testValidateRecipe_WhenRecipeIsValid_ThenNoExceptionThrown() {
        Recipe recipe = new Recipe(1, "Name", List.of("Ingredient"), "Instructions", 10, 1, false);
        RecipeValidator.validateRecipe(recipe);
    }

    @Test
    public void testValidateRecipe_WhenRecipeIsNull_ThenThrowException() {
        assertThrows(IllegalArgumentException.class, () -> RecipeValidator.validateRecipe(null));
    }

    @Test
    public void testValidateRecipe_WhenNameIsNull_ThenThrowException() {
        Recipe recipe = new Recipe(0, null, List.of("Ing"), "Inst", 10, 1, false);
        assertThrows(IllegalArgumentException.class, () -> RecipeValidator.validateRecipe(recipe));
    }

    @Test
    public void testValidateRecipe_WhenNameIsEmpty_ThenThrowException() {
        Recipe recipe = new Recipe(0, "", List.of("Ing"), "Inst", 10, 1, false);
        assertThrows(IllegalArgumentException.class, () -> RecipeValidator.validateRecipe(recipe));
    }

    @Test
    public void testValidateRecipe_WhenNameIsWhitespace_ThenThrowException() {
        Recipe recipe = new Recipe(0, "   ", List.of("Ing"), "Inst", 10, 1, false);
        assertThrows(IllegalArgumentException.class, () -> RecipeValidator.validateRecipe(recipe));
    }

    @Test
    public void testValidateRecipe_WhenIngredientsIsNull_ThenThrowException() {
        Recipe recipe = new Recipe(0, "Name", null, "Inst", 10, 1, false);
        assertThrows(IllegalArgumentException.class, () -> RecipeValidator.validateRecipe(recipe));
    }

    @Test
    public void testValidateRecipe_WhenIngredientsIsEmpty_ThenThrowException() {
        Recipe recipe = new Recipe(0, "Name", new ArrayList<>(), "Inst", 10, 1, false);
        assertThrows(IllegalArgumentException.class, () -> RecipeValidator.validateRecipe(recipe));
    }

    @Test
    public void testValidateRecipe_WhenInstructionsIsNull_ThenThrowException() {
        Recipe recipe = new Recipe(0, "Name", List.of("Ing"), null, 10, 1, false);
        assertThrows(IllegalArgumentException.class, () -> RecipeValidator.validateRecipe(recipe));
    }

    @Test
    public void testValidateRecipe_WhenInstructionsIsWhitespace_ThenThrowException() {
        Recipe recipe = new Recipe(0, "Name", List.of("Ing"), "  \n  ", 10, 1, false);
        assertThrows(IllegalArgumentException.class, () -> RecipeValidator.validateRecipe(recipe));
    }

    @Test
    public void testValidateRecipe_WhenCookingTimeIsZero_ThenThrowException() {
        Recipe recipe = new Recipe(0, "Name", List.of("Ing"), "Inst", 0, 1, false);
        assertThrows(IllegalArgumentException.class, () -> RecipeValidator.validateRecipe(recipe));
    }

    @Test
    public void testValidateRecipe_WhenCookingTimeIsNegative_ThenThrowException() {
        Recipe recipe = new Recipe(0, "Name", List.of("Ing"), "Inst", -5, 1, false);
        assertThrows(IllegalArgumentException.class, () -> RecipeValidator.validateRecipe(recipe));
    }

    @Test
    public void testValidateRecipe_WhenServingsIsZero_ThenThrowException() {
        Recipe recipe = new Recipe(0, "Name", List.of("Ing"), "Inst", 10, 0, false);
        assertThrows(IllegalArgumentException.class, () -> RecipeValidator.validateRecipe(recipe));
    }

    // -------------------------------------------------------------------------
    // validateRecipeForUpdate
    // -------------------------------------------------------------------------

    @Test
    public void testValidateRecipeForUpdate_WhenRecipeIsValid_ThenNoExceptionThrown() {
        Recipe recipe = new Recipe(1, "Name", List.of("Ing"), "Inst", 10, 1, false);
        RecipeValidator.validateRecipeForUpdate(recipe);
    }

    @Test
    public void testValidateRecipeForUpdate_WhenIdIsInvalid_ThenThrowException() {
        Recipe recipe = new Recipe(0, "Name", List.of("Ing"), "Inst", 10, 1, false);
        assertThrows(IllegalArgumentException.class, () -> RecipeValidator.validateRecipeForUpdate(recipe));
    }
}
