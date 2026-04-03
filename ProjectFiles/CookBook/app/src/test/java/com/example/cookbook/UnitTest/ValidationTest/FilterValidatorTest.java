package com.example.cookbook.UnitTest.ValidationTest;


import com.example.cookbook.business.constants.BusinessRuleConstants;
import com.example.cookbook.business.validation.FilterValidator;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class FilterValidatorTest {

    // --- 1. NULL & SIZE LOGIC (validateFilterIds) ---

    @Test(expected = IllegalArgumentException.class)
    public void testValidateFilterIds_NullList_ThrowsException() {
        FilterValidator.validateFilterIds(null);
    }

    @Test
    public void testValidateFilterIds_EmptyList_Passes() {
        // Logic: An empty filter is valid (returns all recipes)
        FilterValidator.validateFilterIds(new ArrayList<>());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValidateFilterIds_TooManyTags_ThrowsException() {
        // Boundary: MAX + 1
        List<Integer> tooMany = new ArrayList<>(Collections.nCopies(
                BusinessRuleConstants.MAX_TAGS_PER_FILTER + 1, 1));

        FilterValidator.validateFilterIds(tooMany);
    }

    // --- 2. STRUCTURAL LOGIC (ID Integrity) ---

    @Test(expected = IllegalArgumentException.class)
    public void testValidateFilterIds_NullIdInList_ThrowsException() {
        // Logic: List exists, but contains a null Integer object
        List<Integer> listWithNull = Arrays.asList(1, null, 3);
        FilterValidator.validateFilterIds(listWithNull);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValidateFilterIds_InvalidIdValue_ThrowsException() {
        // Logic: Delegates to BaseValidator. Negative IDs are invalid.
        FilterValidator.validateFilterIds(Collections.singletonList(-5));
    }

    // --- 3. DUPLICATE LOGIC (validateFilterIds) ---

    @Test(expected = IllegalArgumentException.class)
    public void testValidateFilterIds_DuplicateIds_ThrowsException() {
        // Logic: [5, 10, 5] should be detected by the Set size comparison
        List<Integer> duplicates = Arrays.asList(5, 10, 5);
        FilterValidator.validateFilterIds(duplicates);
    }

    // --- 4. SUCCESS & BOUNDARY PATH ---

    @Test
    public void testValidateFilterIds_ValidUniqueIds_Passes() {
        // Logic: Unique IDs within size limits
        List<Integer> validIds = Arrays.asList(1, 2, 3, 4, 5);
        FilterValidator.validateFilterIds(validIds);
    }

    @Test
    public void testValidateFilterIds_ExactMaxSize_Passes() {
        // Boundary: Exactly at the limit with unique IDs
        List<Integer> edgeList = new ArrayList<>();
        for (int i = 1; i <= BusinessRuleConstants.MAX_TAGS_PER_FILTER; i++) {
            edgeList.add(i);
        }
        FilterValidator.validateFilterIds(edgeList);
    }
}