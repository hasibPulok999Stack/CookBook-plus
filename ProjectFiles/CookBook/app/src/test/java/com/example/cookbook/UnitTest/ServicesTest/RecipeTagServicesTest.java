package com.example.cookbook.UnitTest.ServicesTest;

import static org.mockito.Mockito.*;
import static org.junit.Assert.*;

import com.example.cookbook.business.constants.BusinessRuleConstants;
import com.example.cookbook.business.services.RecipeTagServices;
import com.example.cookbook.exceptions.BusinessRuleException;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;
import com.example.cookbook.persistence.interfaces.RecipeTagDataAccess;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RecipeTagServicesTest {
    private RecipeTagServices service;
    private RecipeDataAccess mockRecipeRepo;
    private RecipeTagDataAccess mockTagRepo;

    @Before
    public void setUp() {
        mockRecipeRepo = mock(RecipeDataAccess.class);
        mockTagRepo = mock(RecipeTagDataAccess.class);
        service = new RecipeTagServices(mockRecipeRepo, mockTagRepo);
    }

    // --- 1. CONSTRUCTOR (Invalid Case) ---
    @Test(expected = IllegalArgumentException.class)
    public void testConstructor_NullRepo_ThrowsException() {
        new RecipeTagServices(null, mockTagRepo);
    }

    // --- 2. READ OPERATIONS (Valid & Edge Cases) ---
    @Test
    public void testGetAllTags_DelegatesToRepo() {
        service.getAllTags();
        verify(mockTagRepo).getAllTags();
    }

    @Test
    public void testGetTagById_ValidId() {
        service.getTagById(1); // Valid ID > 0
        verify(mockTagRepo).getTagById(1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetTagById_InvalidId_ThrowsException() {
        service.getTagById(0); // Edge case: triggers BaseValidator
    }

    @Test
    public void testGetTagsByIds_BranchCoverage() {
        // Null branch
        assertTrue(service.getTagsByIds(null).isEmpty());

        // Valid branch + loop + check if tag is null
        when(mockTagRepo.getTagById(1)).thenReturn(mock(RecipeTag.class));
        when(mockTagRepo.getTagById(2)).thenReturn(null); // Inner branch: if tag != null

        List<RecipeTag> results = service.getTagsByIds(Arrays.asList(1, 2));
        assertEquals(1, results.size());
    }

    // --- 3. MAPPING LOGIC (100% Branch Coverage) ---
    @Test
    public void testGetIdsFromNames_EdgeAndBranchCases() {
        // Case: Names null/empty (Early return branch)
        assertTrue(service.getIdsFromNames(null).isEmpty());
        assertTrue(service.getIdsFromNames(new ArrayList<>()).isEmpty());

        // Case: Successful matching + Case Insensitivity
        RecipeTag tag1 = mock(RecipeTag.class);
        when(tag1.getTagName()).thenReturn("Vegan");
        when(tag1.getTagId()).thenReturn(101);

        when(mockTagRepo.getAllTags()).thenReturn(List.of(tag1));

        List<Integer> ids = service.getIdsFromNames(List.of("  vegan  ")); // Test trim & case
        assertEquals(1, ids.size());
        assertEquals(Integer.valueOf(101), ids.get(0));
    }

    // --- 4. CREATE TAG (Valid, Invalid, and Business Rule Edge Cases) ---
    @Test
    public void testCreateTag_Success() {
        when(mockTagRepo.getAllTags()).thenReturn(new ArrayList<>());
        service.createTag("Gluten-Free");
        verify(mockTagRepo).addTag(any(RecipeTag.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateTag_InvalidName_ThrowsException() {
        // Triggers RecipeTagValidator: no letters
        service.createTag("123!!!");
    }

    @Test(expected = BusinessRuleException.class)
    public void testCreateTag_DuplicateName_ThrowsException() {
        RecipeTag existing = mock(RecipeTag.class);
        when(existing.getTagName()).thenReturn("Spicy");
        when(mockTagRepo.getAllTags()).thenReturn(List.of(existing));

        service.createTag("SPICY"); // Case-insensitive duplicate branch
    }

    @Test(expected = BusinessRuleException.class)
    public void testCreateTag_SystemLimit_ThrowsException() {
        List<RecipeTag> fullList = new ArrayList<>();
        for (int i = 0; i < BusinessRuleConstants.MAX_SYSTEM_TAGS; i++) {
            RecipeTag mockTag = mock(RecipeTag.class);
            when(mockTag.getTagName()).thenReturn("Tag" + i);
            fullList.add(mockTag);
        }
        when(mockTagRepo.getAllTags()).thenReturn(fullList);

        // This will now pass validateTagName and validateNoDuplicate,
        // and finally hit validateSystemTagLimit.
        service.createTag("NewUniqueTag");
    }

    // --- 5. DELETE TAG & ORCHESTRATION (The most complex branch) ---
    @Test
    public void testDeleteTag_OrchestratesRecipeCleanup() {
        RecipeTag tagToDelete = mock(RecipeTag.class);
        when(mockTagRepo.getTagById(1)).thenReturn(tagToDelete);

        // Recipe 1: Contains the tag (Should trigger cleanup branch)
        Recipe r1 = mock(Recipe.class);
        List<RecipeTag> r1Tags = spy(new ArrayList<>());
        r1Tags.add(tagToDelete);
        when(r1.getRecipeTags()).thenReturn(r1Tags);

        // Recipe 2: Does NOT contain the tag (Should skip cleanup branch)
        Recipe r2 = mock(Recipe.class);
        when(r2.getRecipeTags()).thenReturn(new ArrayList<>());

        when(mockRecipeRepo.getAllRecipes()).thenReturn(Arrays.asList(r1, r2));

        service.deleteTag(1);

        // Logic check: Verify cleanup logic
        verify(r1Tags).remove(tagToDelete);

        // CHANGE THIS LINE: Use any(Recipe.class) because the service
        // creates a NEW object via the copy constructor.
        verify(mockRecipeRepo).updateRecipe(any(Recipe.class));

        // Verify R2 was never touched
        verify(mockRecipeRepo, never()).updateRecipe(r2);
        verify(mockTagRepo).deleteTag(tagToDelete);
    }
}