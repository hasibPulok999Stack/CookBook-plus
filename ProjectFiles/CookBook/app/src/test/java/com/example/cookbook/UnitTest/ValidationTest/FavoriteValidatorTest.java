package com.example.cookbook.UnitTest.ValidationTest;


import com.example.cookbook.business.constants.BusinessRuleConstants;
import com.example.cookbook.business.validation.FavoriteValidator;
import com.example.cookbook.exceptions.BusinessRuleException;

import org.junit.Test;

public class FavoriteValidatorTest {

    // --- 1. VALID LOGIC: BELOW LIMIT ---

    @Test
    public void testValidateFavoriteLimit_BelowLimit_Passes() {
        // Logic: currentCount < MAX should pass silently
        // Edge Case: exactly one less than the limit
        int count = BusinessRuleConstants.MAX_FAVORITES_COUNT - 1;
        FavoriteValidator.validateFavoriteLimit(count);
    }

    @Test
    public void testValidateFavoriteLimit_Zero_Passes() {
        // Logic: 0 is always a valid starting count
        FavoriteValidator.validateFavoriteLimit(0);
    }

    // --- 2. INVALID LOGIC: AT OR ABOVE LIMIT ---

    @Test(expected = BusinessRuleException.class)
    public void testValidateFavoriteLimit_AtExactLimit_ThrowsException() {
        // Logic: The validator uses >=, so hitting the MAX should block further additions
        // Edge Case: count is exactly equal to MAX
        int count = BusinessRuleConstants.MAX_FAVORITES_COUNT;
        FavoriteValidator.validateFavoriteLimit(count);
    }

    @Test(expected = BusinessRuleException.class)
    public void testValidateFavoriteLimit_AboveLimit_ThrowsException() {
        // Logic: Any value higher than the max must also trigger the exception
        int count = BusinessRuleConstants.MAX_FAVORITES_COUNT + 10;
        FavoriteValidator.validateFavoriteLimit(count);
    }

    // --- 3. EDGE CASE: LARGE INPUTS ---

    @Test(expected = BusinessRuleException.class)
    public void testValidateFavoriteLimit_MaxInteger_ThrowsException() {
        // Logic: Ensures the >= comparison handles the extreme end of the integer range
        FavoriteValidator.validateFavoriteLimit(Integer.MAX_VALUE);
    }
}
