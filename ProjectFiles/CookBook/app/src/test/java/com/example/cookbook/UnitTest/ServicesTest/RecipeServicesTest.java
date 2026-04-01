package com.example.cookbook.UnitTest.ServicesTest;

import static org.mockito.Mockito.*;
import static org.junit.Assert.*;

import com.example.cookbook.DataTransferObject.RawIngredientData;
import com.example.cookbook.business.services.RecipeServices;
import com.example.cookbook.models.Ingredient;
import com.example.cookbook.models.Unit;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

public class RecipeServicesTest {
    private RecipeServices service;
    private RecipeDataAccess mockDataAccess;

    @Before
    public void setUp() {
        mockDataAccess = mock(RecipeDataAccess.class);
        service = new RecipeServices(mockDataAccess);
    }

    @Test
    public void testMapToDomainIngredients_ValidData_Success() {
        List<RawIngredientData> raw = List.of(new RawIngredientData("Sugar", "2.5", Unit.GRAM));

        List<Ingredient> result = service.mapToDomainIngredients(raw);

        assertEquals(1, result.size());
        assertEquals(2.5, result.get(0).getQuantity(), 0.001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMapToDomainIngredients_InvalidFormat_ThrowsException() {
        List<RawIngredientData> raw = List.of(new RawIngredientData("Sugar", "not-a-number", Unit.GRAM));
        service.mapToDomainIngredients(raw);
    }
}
