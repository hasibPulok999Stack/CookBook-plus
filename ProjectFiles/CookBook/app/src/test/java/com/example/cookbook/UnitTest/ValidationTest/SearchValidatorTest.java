package com.example.cookbook.UnitTest.ValidationTest;

import static org.junit.Assert.*;

import com.example.cookbook.business.constants.BusinessRuleConstants;
import com.example.cookbook.business.validation.SearchValidator;

import org.junit.Test;

public class SearchValidatorTest {

    // --- 1. VALIDATION LOGIC (validate) ---

    @Test(expected = IllegalArgumentException.class)
    public void testProcess_NullQuery_ThrowsException() {
        // Logic: The orchestrator should fail at Step 1
        SearchValidator.process(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testProcess_QueryTooLong_ThrowsException() {
        // Boundary Logic: MAX + 1
        StringBuilder longQuery = new StringBuilder();
        for (int i = 0; i <= BusinessRuleConstants.MAX_SEARCH_LENGTH; i++) {
            longQuery.append("a");
        }

        SearchValidator.process(longQuery.toString());
    }

    // --- 2. NORMALIZATION LOGIC (normalize) ---

    @Test
    public void testProcess_ValidQueryWithWhitespace_ReturnsTrimmed() {
        // Logic: Step 2 should clean up the string if Step 1 passes
        String input = "   Chicken Parmesan   ";
        String expected = "Chicken Parmesan";

        String result = SearchValidator.process(input);

        assertEquals("The orchestrator must return a trimmed version of the valid query",
                expected, result);
    }

    @Test
    public void testProcess_EmptyString_ReturnsEmptyString() {
        // Logic: An empty string is technically valid (length 0 <= MAX)
        // and trimming it should still result in an empty string.
        String result = SearchValidator.process("   ");
        assertEquals("", result);
    }

    // --- 3. BOUNDARY LOGIC ---

    @Test
    public void testProcess_ExactMaxLength_Passes() {
        // Boundary Logic: Exactly MAX length
        StringBuilder edgeQuery = new StringBuilder();
        for (int i = 0; i < BusinessRuleConstants.MAX_SEARCH_LENGTH; i++) {
            edgeQuery.append("x");
        }

        String input = edgeQuery.toString();
        String result = SearchValidator.process(input);

        assertEquals(input, result);
    }
}
