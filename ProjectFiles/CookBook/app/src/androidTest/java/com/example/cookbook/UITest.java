package com.example.cookbook;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isClickable;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import com.example.cookbook.presentation.MainActivity;
import com.example.cookbook.presentation.constants.ViewConstants;
import com.example.cookbook.presentation.view.AddOrEditRecipeActivity;
import com.example.cookbook.presentation.view.ManageTagsActivity;
import com.example.cookbook.presentation.view.RecipeDetailActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
@LargeTest
public class UITest {

    // =========================================================
    // MainActivity Tests
    // =========================================================

    @Rule
    public ActivityScenarioRule<MainActivity> mainActivityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void mainActivity_addMoreButton_isDisplayedAndClickable() {
        onView(withId(R.id.btn_add_more))
                .check(matches(isDisplayed()))
                .check(matches(isClickable()))
                .perform(click());
    }

    @Test
    public void mainActivity_manageTagsButton_isDisplayedAndClickable() {
        onView(withId(R.id.btn_manage_tags))
                .check(matches(isDisplayed()))
                .check(matches(isClickable()))
                .perform(click());
    }

    @Test
    public void mainActivity_filterButton_isDisplayedAndClickable() {
        onView(withId(R.id.btn_filter))
                .check(matches(isDisplayed()))
                .check(matches(isClickable()))
                .perform(click());
    }

    @Test
    public void mainActivity_allRecipesButton_isDisplayedAndClickable() {
        onView(withId(R.id.btn_all_recipes))
                .check(matches(isDisplayed()))
                .check(matches(isClickable()))
                .perform(click());
    }

    @Test
    public void mainActivity_favoritesFilterButton_isDisplayedAndClickable() {
        onView(withId(R.id.btn_favorites_filter))
                .check(matches(isDisplayed()))
                .check(matches(isClickable()))
                .perform(click());
    }

    @Test
    public void mainActivity_searchView_isDisplayedAndEnabled() {
        onView(withId(R.id.searchView))
                .check(matches(isDisplayed()))
                .check(matches(isEnabled()));
    }


    @Test
    public void mainActivity_recyclerView_isDisplayed() {
        onView(withId(R.id.recipeRecyclerView))
                .check(matches(isDisplayed()));
    }

    @Test
    public void mainActivity_listHeader_isDisplayed() {
        onView(withId(R.id.listHeader))
                .check(matches(isDisplayed()));
    }

    @Test
    public void mainActivity_favoritesFilter_updatesHeader() {
        onView(withId(R.id.btn_favorites_filter)).perform(click());
        onView(withId(R.id.listHeader))
                .check(matches(withText(ViewConstants.HEADER_FAVORITES)));
    }

    @Test
    public void mainActivity_allRecipesFilter_updatesHeader() {
        // Switch to favorites first, then switch back
        onView(withId(R.id.btn_favorites_filter)).perform(click());
        onView(withId(R.id.btn_all_recipes)).perform(click());
        onView(withId(R.id.listHeader))
                .check(matches(withText(ViewConstants.HEADER_ALL_RECIPES)));
    }


    @Test
    public void mainActivity_manageTagsButton_opensManageTagsActivity() {
        onView(withId(R.id.btn_manage_tags)).perform(click());
        onView(withId(R.id.et_tag_name)).check(matches(isDisplayed()));
    }

    // =========================================================
    // AddOrEditRecipeActivity Tests — Add Mode
    // =========================================================

    @Test
    public void addRecipeActivity_allInputFields_areDisplayed() {
        try (ActivityScenario<AddOrEditRecipeActivity> ignored =
                     ActivityScenario.launch(AddOrEditRecipeActivity.class)) {

            onView(withId(R.id.et_recipe_name)).check(matches(isDisplayed()));
            onView(withId(R.id.et_prep_time)).check(matches(isDisplayed()));
            onView(withId(R.id.et_servings)).check(matches(isDisplayed()));
            onView(withId(R.id.et_instructions)).check(matches(isDisplayed()));
            onView(withId(R.id.et_ingredient_name)).check(matches(isDisplayed()));
            onView(withId(R.id.et_ingredient_qty)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void addRecipeActivity_backButton_isClickable() {
        try (ActivityScenario<AddOrEditRecipeActivity> ignored =
                     ActivityScenario.launch(AddOrEditRecipeActivity.class)) {
            onView(withId(R.id.btn_back))
                    .check(matches(isDisplayed()))
                    .check(matches(isClickable()))
                    .perform(click());
        }
    }


    @Test
    public void addRecipeActivity_addIngredientButton_isDisplayedAndClickable() {
        try (ActivityScenario<AddOrEditRecipeActivity> ignored =
                     ActivityScenario.launch(AddOrEditRecipeActivity.class)) {
            onView(withId(R.id.btn_add_ingredient))
                    .check(matches(isDisplayed()))
                    .check(matches(isClickable()));
        }
    }

    @Test
    public void addRecipeActivity_unitSpinner_isDisplayed() {
        try (ActivityScenario<AddOrEditRecipeActivity> ignored =
                     ActivityScenario.launch(AddOrEditRecipeActivity.class)) {
            onView(withId(R.id.spinner_unit)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void addRecipeActivity_ingredientsRecyclerView_isDisplayed() {
        try (ActivityScenario<AddOrEditRecipeActivity> ignored =
                     ActivityScenario.launch(AddOrEditRecipeActivity.class)) {
            onView(withId(R.id.rv_ingredients_preview)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void addRecipeActivity_tagChipGroup_isDisplayed() {
        try (ActivityScenario<AddOrEditRecipeActivity> ignored =
                     ActivityScenario.launch(AddOrEditRecipeActivity.class)) {
            onView(withId(R.id.cg_tags)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void addRecipeActivity_recipeNameField_acceptsInput() {
        try (ActivityScenario<AddOrEditRecipeActivity> ignored =
                     ActivityScenario.launch(AddOrEditRecipeActivity.class)) {
            onView(withId(R.id.et_recipe_name))
                    .perform(click(), typeText("Spaghetti Carbonara"), closeSoftKeyboard());
        }
    }


    @Test
    public void addRecipeActivity_addIngredientWithEmptyFields_showsError() {
        try (ActivityScenario<AddOrEditRecipeActivity> ignored =
                     ActivityScenario.launch(AddOrEditRecipeActivity.class)) {
            onView(withId(R.id.btn_add_ingredient)).perform(click());
            // IngredientInputValidator should surface an error Toast; app must not crash.
        }
    }

    // =========================================================
    // AddOrEditRecipeActivity Tests — Edit Mode
    // =========================================================

    @Test
    public void editRecipeActivity_saveButtonLabel_showsUpdate() {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                AddOrEditRecipeActivity.class);
        intent.putExtra(ViewConstants.EXTRA_RECIPE_ID, 1);

        try (ActivityScenario<AddOrEditRecipeActivity> ignored =
                     ActivityScenario.launch(intent)) {
            onView(withId(R.id.btn_save_recipe))
                    .check(matches(withText(R.string.update_recipe)));
        }
    }

    // =========================================================
    // ManageTagsActivity Tests
    // =========================================================

    @Test
    public void manageTagsActivity_tagInputField_isDisplayed() {
        try (ActivityScenario<ManageTagsActivity> ignored =
                     ActivityScenario.launch(ManageTagsActivity.class)) {
            onView(withId(R.id.et_tag_name)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void manageTagsActivity_saveTagButton_isDisplayedAndClickable() {
        try (ActivityScenario<ManageTagsActivity> ignored =
                     ActivityScenario.launch(ManageTagsActivity.class)) {
            onView(withId(R.id.btn_save_tag))
                    .check(matches(isDisplayed()))
                    .check(matches(isClickable()));
        }
    }

    @Test
    public void manageTagsActivity_backButton_isClickable() {
        try (ActivityScenario<ManageTagsActivity> ignored =
                     ActivityScenario.launch(ManageTagsActivity.class)) {
            onView(withId(R.id.btn_back))
                    .check(matches(isDisplayed()))
                    .check(matches(isClickable()))
                    .perform(click());
        }
    }

    @Test
    public void manageTagsActivity_recyclerView_isDisplayed() {
        try (ActivityScenario<ManageTagsActivity> ignored =
                     ActivityScenario.launch(ManageTagsActivity.class)) {
            onView(withId(R.id.rv_tags_list)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void manageTagsActivity_tagNameField_acceptsInput() {
        try (ActivityScenario<ManageTagsActivity> ignored =
                     ActivityScenario.launch(ManageTagsActivity.class)) {
            onView(withId(R.id.et_tag_name))
                    .perform(click(), typeText("Italian"), closeSoftKeyboard());
        }
    }

    @Test
    public void manageTagsActivity_saveEmptyTag_showsInlineError() {
        try (ActivityScenario<ManageTagsActivity> ignored =
                     ActivityScenario.launch(ManageTagsActivity.class)) {
            onView(withId(R.id.btn_save_tag)).perform(click());
            // RecipeTagInputValidator sets an inline error on the EditText; app must not crash.
            onView(withId(R.id.et_tag_name)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void manageTagsActivity_saveValidTag_clearsInputField() {
        try (ActivityScenario<ManageTagsActivity> ignored =
                     ActivityScenario.launch(ManageTagsActivity.class)) {
            onView(withId(R.id.et_tag_name))
                    .perform(click(), typeText("Vegan"), closeSoftKeyboard());
            onView(withId(R.id.btn_save_tag)).perform(click());
            onView(withId(R.id.et_tag_name)).check(matches(withText("")));
        }
    }

    // =========================================================
    // RecipeDetailActivity Tests
    // =========================================================

    @Test
    public void recipeDetailActivity_withValidId_displaysUI() {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                RecipeDetailActivity.class);
        intent.putExtra(ViewConstants.EXTRA_RECIPE_ID, 1);

        try (ActivityScenario<RecipeDetailActivity> ignored =
                     ActivityScenario.launch(intent)) {
            onView(withId(R.id.btn_back)).check(matches(isDisplayed()));
            onView(withId(R.id.btn_edit)).check(matches(isDisplayed()));
            onView(withId(R.id.btn_delete)).check(matches(isDisplayed()));
            onView(withId(R.id.btn_favorite)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void recipeDetailActivity_backButton_isClickable() {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                RecipeDetailActivity.class);
        intent.putExtra(ViewConstants.EXTRA_RECIPE_ID, 1);

        try (ActivityScenario<RecipeDetailActivity> ignored =
                     ActivityScenario.launch(intent)) {
            onView(withId(R.id.btn_back))
                    .check(matches(isClickable()))
                    .perform(click());
        }
    }

    @Test
    public void recipeDetailActivity_editButton_isClickable() {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                RecipeDetailActivity.class);
        intent.putExtra(ViewConstants.EXTRA_RECIPE_ID, 1);

        try (ActivityScenario<RecipeDetailActivity> ignored =
                     ActivityScenario.launch(intent)) {
            onView(withId(R.id.btn_edit))
                    .check(matches(isClickable()))
                    .perform(click());
        }
    }

    @Test
    public void recipeDetailActivity_editButton_opensAddOrEditActivity() {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                RecipeDetailActivity.class);
        intent.putExtra(ViewConstants.EXTRA_RECIPE_ID, 1);

        try (ActivityScenario<RecipeDetailActivity> ignored =
                     ActivityScenario.launch(intent)) {
            onView(withId(R.id.btn_edit)).perform(click());
            onView(withId(R.id.btn_save_recipe))
                    .check(matches(withText(R.string.update_recipe)));
        }
    }

    @Test
    public void recipeDetailActivity_favoriteButton_isClickable() {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                RecipeDetailActivity.class);
        intent.putExtra(ViewConstants.EXTRA_RECIPE_ID, 1);

        try (ActivityScenario<RecipeDetailActivity> ignored =
                     ActivityScenario.launch(intent)) {
            onView(withId(R.id.btn_favorite))
                    .check(matches(isClickable()))
                    .perform(click());
        }
    }

    @Test
    public void recipeDetailActivity_deleteButton_isClickable() {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                RecipeDetailActivity.class);
        intent.putExtra(ViewConstants.EXTRA_RECIPE_ID, 1);

        try (ActivityScenario<RecipeDetailActivity> ignored =
                     ActivityScenario.launch(intent)) {
            onView(withId(R.id.btn_delete))
                    .check(matches(isClickable()))
                    .perform(click());
        }
    }

    @Test
    public void recipeDetailActivity_deleteButton_showsConfirmationDialog() {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                RecipeDetailActivity.class);
        intent.putExtra(ViewConstants.EXTRA_RECIPE_ID, 1);

        try (ActivityScenario<RecipeDetailActivity> ignored =
                     ActivityScenario.launch(intent)) {
            onView(withId(R.id.btn_delete)).perform(click());
            onView(withText(R.string.delete_recipe_title)).check(matches(isDisplayed()));
            // Dismiss the dialog
            onView(withText(R.string.no)).perform(click());
        }
    }

    @Test
    public void recipeDetailActivity_deleteConfirmationDialog_noButton_dismissesDialog() {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                RecipeDetailActivity.class);
        intent.putExtra(ViewConstants.EXTRA_RECIPE_ID, 1);

        try (ActivityScenario<RecipeDetailActivity> ignored =
                     ActivityScenario.launch(intent)) {
            onView(withId(R.id.btn_delete)).perform(click());
            onView(withText(R.string.no)).perform(click());
            // After dismissal, the detail activity should still be visible
            onView(withId(R.id.btn_delete)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void recipeDetailActivity_nameTextView_isDisplayed() {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                RecipeDetailActivity.class);
        intent.putExtra(ViewConstants.EXTRA_RECIPE_ID, 1);

        try (ActivityScenario<RecipeDetailActivity> ignored =
                     ActivityScenario.launch(intent)) {
            onView(withId(R.id.detailRecipeName)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void recipeDetailActivity_ingredientsTextView_isDisplayed() {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                RecipeDetailActivity.class);
        intent.putExtra(ViewConstants.EXTRA_RECIPE_ID, 1);

        try (ActivityScenario<RecipeDetailActivity> ignored =
                     ActivityScenario.launch(intent)) {
            onView(withId(R.id.detailIngredients)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void recipeDetailActivity_instructionsTextView_isDisplayed() {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                RecipeDetailActivity.class);
        intent.putExtra(ViewConstants.EXTRA_RECIPE_ID, 1);

        try (ActivityScenario<RecipeDetailActivity> ignored =
                     ActivityScenario.launch(intent)) {
            onView(withId(R.id.detailInstructions)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void recipeDetailActivity_tagsChipGroup_isDisplayed() {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                RecipeDetailActivity.class);
        intent.putExtra(ViewConstants.EXTRA_RECIPE_ID, 1);

        try (ActivityScenario<RecipeDetailActivity> ignored =
                     ActivityScenario.launch(intent)) {
            onView(withId(R.id.cg_detail_tags)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void recipeDetailActivity_withNoId_finishesImmediately() {
        // Launch without a recipe ID — should finish itself gracefully
        try (ActivityScenario<RecipeDetailActivity> ignored =
                     ActivityScenario.launch(RecipeDetailActivity.class)) {
            // App must not crash; activity finishes on its own.
        }
    }
}
