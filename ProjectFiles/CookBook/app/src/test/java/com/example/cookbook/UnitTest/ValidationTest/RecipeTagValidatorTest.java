package com.example.cookbook.UnitTest.ValidationTest;

import static org.mockito.Mockito.*;

import com.example.cookbook.business.constants.BusinessRuleConstants;
import com.example.cookbook.business.validation.RecipeTagValidator;
import com.example.cookbook.exceptions.BusinessRuleException;
import com.example.cookbook.models.RecipeTag;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RecipeTagValidatorTest {

    // --- 1. TAG NAME LOGIC (validateTagName) ---

    @Test
    public void testValidateTagName_ValidName_Passes() {
        // Logic: Standard alphanumeric name
        RecipeTagValidator.validateTagName("Healthy 123");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValidateTagName_NullOrEmpty_ThrowsException() {
        RecipeTagValidator.validateTagName(null);
        RecipeTagValidator.validateTagName("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValidateTagName_TooLong_ThrowsException() {
        // Boundary: MAX + 1
        String longName = String.join("", Collections.nCopies(BusinessRuleConstants.MAX_TAG_NAME_LENGTH + 1, "a"));
        RecipeTagValidator.validateTagName(longName);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValidateTagName_NoLetters_ThrowsException() {
        // Logic: Regex check (must contain at least one letter)
        RecipeTagValidator.validateTagName("12345!@#");
    }

    @Test
    public void testValidateTagName_BoundaryLength_Passes() {
        // Boundary: Exactly MAX length
        String edgeName = String.join("", Collections.nCopies(BusinessRuleConstants.MAX_TAG_NAME_LENGTH, "x"));
        RecipeTagValidator.validateTagName(edgeName);
    }

    // --- 2. DUPLICATE LOGIC (validateNoDuplicate) ---

    @Test
    public void testValidateNoDuplicate_UniqueName_Passes() {
        List<RecipeTag> existing = new ArrayList<>();
        RecipeTag mockTag = mock(RecipeTag.class);
        when(mockTag.getTagName()).thenReturn("Dinner");
        existing.add(mockTag);

        RecipeTagValidator.validateNoDuplicate("Lunch", existing);
        verify(mockTag, atLeastOnce()).getTagName();
    }

    @Test(expected = BusinessRuleException.class)
    public void testValidateNoDuplicate_CaseInsensitiveMatch_ThrowsException() {
        List<RecipeTag> existing = new ArrayList<>();
        RecipeTag mockTag = mock(RecipeTag.class);
        when(mockTag.getTagName()).thenReturn("VEGAN");
        existing.add(mockTag);

        // Logic: "vegan" should match "VEGAN"
        RecipeTagValidator.validateNoDuplicate("  vegan  ", existing);
    }

    // --- 3. SYSTEM LIMIT LOGIC (validateSystemTagLimit) ---

    @Test
    public void testValidateSystemTagLimit_BelowLimit_Passes() {
        // Logic: Size is exactly one less than max
        List<RecipeTag> existing = new ArrayList<>(Collections.nCopies(BusinessRuleConstants.MAX_SYSTEM_TAGS - 1, mock(RecipeTag.class)));
        RecipeTagValidator.validateSystemTagLimit(existing);
    }

    @Test(expected = BusinessRuleException.class)
    public void testValidateSystemTagLimit_AtLimit_ThrowsException() {
        // Logic: Validator uses >=, so hitting the MAX should block new additions
        List<RecipeTag> existing = new ArrayList<>(Collections.nCopies(BusinessRuleConstants.MAX_SYSTEM_TAGS, mock(RecipeTag.class)));
        RecipeTagValidator.validateSystemTagLimit(existing);
    }

    @Test(expected = BusinessRuleException.class)
    public void testValidateSystemTagLimit_OverLimit_ThrowsException() {
        List<RecipeTag> existing = new ArrayList<>(Collections.nCopies(BusinessRuleConstants.MAX_SYSTEM_TAGS + 1, mock(RecipeTag.class)));
        RecipeTagValidator.validateSystemTagLimit(existing);
    }
}