package com.example.cookbook;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

import com.example.cookbook.business.RecipeServices;
import com.example.cookbook.business.SortCriteria;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.persistence.StubDatabase.StubPersistence;

import java.util.List;

public class RecipeSorterTest {

    private RecipeServices recipeServices;

    @Before
    public void setUp() {
        recipeServices = new RecipeServices(new StubPersistence());
    }

    // -------------------------------------------------------------------------
    // General
    // -------------------------------------------------------------------------

    @Test
    public void testGetSortedRecipes_ReturnsSameCount() {
        int total = recipeServices.getAllRecipes().size();
        assertEquals(total, recipeServices.getSortedRecipes(SortCriteria.NAME_ASC).size());
    }

    @Test
    public void testGetSortedRecipes_DoesNotModifyOriginalList() {
        List<Recipe> original = recipeServices.getAllRecipes();
        recipeServices.getSortedRecipes(SortCriteria.NAME_ASC);
        assertEquals(original.get(0).getName(), recipeServices.getAllRecipes().get(0).getName());
    }

    // -------------------------------------------------------------------------
    // NAME_ASC
    // -------------------------------------------------------------------------

    @Test
    public void testNameAsc_FirstRecipe() {
        List<Recipe> sorted = recipeServices.getSortedRecipes(SortCriteria.NAME_ASC);
        assertEquals("Chicken Curry", sorted.get(0).getName());
    }

    @Test
    public void testNameAsc_LastRecipe() {
        List<Recipe> sorted = recipeServices.getSortedRecipes(SortCriteria.NAME_ASC);
        assertEquals("Vegetable Fried Rice", sorted.get(sorted.size() - 1).getName());
    }

    @Test
    public void testNameAsc_FullOrder() {
        List<Recipe> sorted = recipeServices.getSortedRecipes(SortCriteria.NAME_ASC);
        for (int i = 0; i < sorted.size() - 1; i++) {
            assertTrue(
                sorted.get(i).getName().compareToIgnoreCase(sorted.get(i + 1).getName()) <= 0
            );
        }
    }

    // -------------------------------------------------------------------------
    // NAME_DESC
    // -------------------------------------------------------------------------

    @Test
    public void testNameDesc_FirstRecipe() {
        List<Recipe> sorted = recipeServices.getSortedRecipes(SortCriteria.NAME_DESC);
        assertEquals("Vegetable Fried Rice", sorted.get(0).getName());
    }

    @Test
    public void testNameDesc_LastRecipe() {
        List<Recipe> sorted = recipeServices.getSortedRecipes(SortCriteria.NAME_DESC);
        assertEquals("Chicken Curry", sorted.get(sorted.size() - 1).getName());
    }

    @Test
    public void testNameDesc_FullOrder() {
        List<Recipe> sorted = recipeServices.getSortedRecipes(SortCriteria.NAME_DESC);
        for (int i = 0; i < sorted.size() - 1; i++) {
            assertTrue(
                sorted.get(i).getName().compareToIgnoreCase(sorted.get(i + 1).getName()) >= 0
            );
        }
    }

    // -------------------------------------------------------------------------
    // COOK_TIME_ASC
    // -------------------------------------------------------------------------

    @Test
    public void testCookTimeAsc_FirstRecipe() {
        List<Recipe> sorted = recipeServices.getSortedRecipes(SortCriteria.COOK_TIME_ASC);
        // Pancakes has the shortest cooking time (15 min)
        assertEquals("Pancakes", sorted.get(0).getName());
    }

    @Test
    public void testCookTimeAsc_LastRecipe() {
        List<Recipe> sorted = recipeServices.getSortedRecipes(SortCriteria.COOK_TIME_ASC);
        // Chicken Curry has the longest cooking time (40 min)
        assertEquals("Chicken Curry", sorted.get(sorted.size() - 1).getName());
    }

    @Test
    public void testCookTimeAsc_FullOrder() {
        List<Recipe> sorted = recipeServices.getSortedRecipes(SortCriteria.COOK_TIME_ASC);
        for (int i = 0; i < sorted.size() - 1; i++) {
            assertTrue(sorted.get(i).getCookingTime() <= sorted.get(i + 1).getCookingTime());
        }
    }

    // -------------------------------------------------------------------------
    // COOK_TIME_DESC
    // -------------------------------------------------------------------------

    @Test
    public void testCookTimeDesc_FirstRecipe() {
        List<Recipe> sorted = recipeServices.getSortedRecipes(SortCriteria.COOK_TIME_DESC);
        // Chicken Curry has the longest cooking time (40 min)
        assertEquals("Chicken Curry", sorted.get(0).getName());
    }

    @Test
    public void testCookTimeDesc_LastRecipe() {
        List<Recipe> sorted = recipeServices.getSortedRecipes(SortCriteria.COOK_TIME_DESC);
        // Pancakes has the shortest cooking time (15 min)
        assertEquals("Pancakes", sorted.get(sorted.size() - 1).getName());
    }

    @Test
    public void testCookTimeDesc_FullOrder() {
        List<Recipe> sorted = recipeServices.getSortedRecipes(SortCriteria.COOK_TIME_DESC);
        for (int i = 0; i < sorted.size() - 1; i++) {
            assertTrue(sorted.get(i).getCookingTime() >= sorted.get(i + 1).getCookingTime());
        }
    }
}
