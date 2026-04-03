package com.example.cookbook;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import com.example.cookbook.IntegrationTest.CreateRecipeWithTagsIntegrationTest;
import com.example.cookbook.IntegrationTest.FavoriteServiceIntegrationTest;
import com.example.cookbook.IntegrationTest.GetFilteredRecipesIntegrationTest;
import com.example.cookbook.IntegrationTest.RecipeServiceIntegrationTest;
import com.example.cookbook.IntegrationTest.RecipeTagServiceIntegrationTest;
import com.example.cookbook.IntegrationTest.SearchServiceIntegrationTest;
import com.example.cookbook.UnitTest.RecipeManagerTest;
import com.example.cookbook.UnitTest.ServicesTest.FavoriteServicesTest;
import com.example.cookbook.UnitTest.ServicesTest.FilterServicesTest;
import com.example.cookbook.UnitTest.ServicesTest.RecipeServicesTest;
import com.example.cookbook.UnitTest.ServicesTest.RecipeTagServicesTest;
import com.example.cookbook.UnitTest.ServicesTest.SearchServicesTest;
import com.example.cookbook.UnitTest.UseCasesTest.CreateRecipeWithTagsUseCaseTest;
import com.example.cookbook.UnitTest.UseCasesTest.GetFilteredRecipesUseCaseTest;
import com.example.cookbook.UnitTest.UseCasesTest.UpdateRecipeWithTagsUseCaseTest;
import com.example.cookbook.UnitTest.ValidationTest.BaseValidatorTest;
import com.example.cookbook.UnitTest.ValidationTest.FavoriteValidatorTest;
import com.example.cookbook.UnitTest.ValidationTest.FilterValidatorTest;
import com.example.cookbook.UnitTest.ValidationTest.IngredientValidatorTest;
import com.example.cookbook.UnitTest.ValidationTest.RecipeTagValidatorTest;
import com.example.cookbook.UnitTest.ValidationTest.RecipeValidatorTest;
import com.example.cookbook.UnitTest.ValidationTest.SearchValidatorTest;

@RunWith(Suite.class)
@Suite.SuiteClasses({
        // Unit Tests — Services
        FavoriteServicesTest.class,
        FilterServicesTest.class,
        RecipeServicesTest.class,
        RecipeTagServicesTest.class,
        SearchServicesTest.class,

        // Unit Tests — Use Cases
        CreateRecipeWithTagsUseCaseTest.class,
        GetFilteredRecipesUseCaseTest.class,
        UpdateRecipeWithTagsUseCaseTest.class,

        // Unit Tests — Validation
        BaseValidatorTest.class,
        FavoriteValidatorTest.class,
        FilterValidatorTest.class,
        IngredientValidatorTest.class,
        RecipeTagValidatorTest.class,
        RecipeValidatorTest.class,
        SearchValidatorTest.class,

        // Unit Tests — Manager
        RecipeManagerTest.class,

        // Integration Tests
        RecipeServiceIntegrationTest.class,
        RecipeTagServiceIntegrationTest.class,
        FavoriteServiceIntegrationTest.class,
        SearchServiceIntegrationTest.class,
        CreateRecipeWithTagsIntegrationTest.class,
        GetFilteredRecipesIntegrationTest.class
})
public class AllTests {
}
