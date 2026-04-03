package com.example.cookbook;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import com.example.cookbook.IntegrationTest.CreateRecipeWithTagsIntegrationTest;
import com.example.cookbook.IntegrationTest.FavoriteServiceIntegrationTest;
import com.example.cookbook.IntegrationTest.GetFilteredRecipesIntegrationTest;
import com.example.cookbook.IntegrationTest.RecipeServiceIntegrationTest;
import com.example.cookbook.IntegrationTest.RecipeTagServiceIntegrationTest;
import com.example.cookbook.IntegrationTest.SearchServiceIntegrationTest;

@RunWith(Suite.class)
@Suite.SuiteClasses({
        RecipeServiceIntegrationTest.class,
        RecipeTagServiceIntegrationTest.class,
        FavoriteServiceIntegrationTest.class,
        SearchServiceIntegrationTest.class,
        CreateRecipeWithTagsIntegrationTest.class,
        GetFilteredRecipesIntegrationTest.class
})
public class AllIntegrationTests {
}
