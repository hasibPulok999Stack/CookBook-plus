package com.example.cookbook;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;
import com.example.cookbook.business.RecipeServicesTest;
import com.example.cookbook.business.RecipeValidatorTest;

@RunWith(Suite.class)
@Suite.SuiteClasses({
        RecipeServicesTest.class,
        RecipeValidatorTest.class
})
public class AllTests {
}
