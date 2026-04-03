package com.example.cookbook.UnitTest.ValidationTest;

import com.example.cookbook.business.validation.BaseValidator;
import com.example.cookbook.business.constants.BusinessExceptionStrings;
import org.junit.Test;
import static org.junit.Assert.*;

public class BaseValidatorTest {

    // --- 1. VALID LOGIC CASE ---

    @Test
    public void testValidateId_ValidPositiveId_DoesNotThrow() {
        // Logic: Any ID > 0 should pass through silently.
        // If this throws an exception, the test fails.
        BaseValidator.validateId(1);
        BaseValidator.validateId(999);
    }

    // --- 2. EDGE CASE (The exact boundary of the "if" statement) ---

    @Test
    public void testValidateId_ZeroId_ThrowsException() {
        // Logic: ID of 0 is the exact boundary of (id <= 0).
        try {
            BaseValidator.validateId(0);
            fail("Should have thrown IllegalArgumentException for ID 0");
        } catch (IllegalArgumentException e) {
            assertEquals(BusinessExceptionStrings.INVALID_ID, e.getMessage());
        }
    }

    // --- 3. INVALID CASE ---

    @Test(expected = IllegalArgumentException.class)
    public void testValidateId_NegativeId_ThrowsException() {
        // Logic: Negative numbers must trigger the branch.
        BaseValidator.validateId(-1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValidateId_LargeNegativeId_ThrowsException() {
        BaseValidator.validateId(Integer.MIN_VALUE);
    }
}
