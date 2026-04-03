package com.example.cookbook;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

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
        // Services
        FavoriteServicesTest.class,
        FilterServicesTest.class,
        RecipeServicesTest.class,
        RecipeTagServicesTest.class,
        SearchServicesTest.class,

        // Use Cases
        CreateRecipeWithTagsUseCaseTest.class,
        GetFilteredRecipesUseCaseTest.class,
        UpdateRecipeWithTagsUseCaseTest.class,

        // Validation
        BaseValidatorTest.class,
        FavoriteValidatorTest.class,
        FilterValidatorTest.class,
        IngredientValidatorTest.class,
        RecipeTagValidatorTest.class,
        RecipeValidatorTest.class,
        SearchValidatorTest.class,

        // Manager
        RecipeManagerTest.class
})
public class AllTests {
}
