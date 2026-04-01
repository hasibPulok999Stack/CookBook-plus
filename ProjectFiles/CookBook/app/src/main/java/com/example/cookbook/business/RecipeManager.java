package com.example.cookbook.business;

import com.example.cookbook.DataTransferObject.RawIngredientData;
import com.example.cookbook.business.constants.BusinessExceptionStrings;
import com.example.cookbook.business.services.*;
import com.example.cookbook.business.usecases.*;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.Ingredient;
import com.example.cookbook.models.RecipeTag;
import java.util.ArrayList;
import java.util.List;

/**
 * The central manager for the CookBook+ business domain.
 * Acts as a Facade that coordinates specialized services and complex use cases.
 */
public class RecipeManager {

    private final RecipeServices recipeServices;
    private final RecipeTagServices tagServices;
    private final FavoriteServices favoriteServices;

    private final GetFilteredRecipesUseCase filteredRecipesUseCase;
    private final CreateRecipeWithTagsUseCase createRecipeWithTagsUseCase;
    private final UpdateRecipeWithTagsUseCase updateRecipeWithTagsUseCase;


    /**
     * Dependency Injection Constructor: Receives its internal components
     * pre-constructed from the Composition Root (Services.java).
     */
    public RecipeManager(RecipeServices recipeServices,
                         RecipeTagServices tagServices,
                         FavoriteServices favoriteServices,
                         GetFilteredRecipesUseCase filteredRecipesUseCase,
                         CreateRecipeWithTagsUseCase createRecipeWithTagsUseCase,
                         UpdateRecipeWithTagsUseCase updateRecipeWithTagsUseCase) {
        
        this.recipeServices = recipeServices;
        this.tagServices = tagServices;
        this.favoriteServices = favoriteServices;
        this.filteredRecipesUseCase = filteredRecipesUseCase;
        this.createRecipeWithTagsUseCase = createRecipeWithTagsUseCase;
        this.updateRecipeWithTagsUseCase = updateRecipeWithTagsUseCase;
    }

    // --- High-Level Orchestrated Use Cases ---

    public List<Recipe> getFilteredResults(String query, List<Integer> tagIds, boolean favsOnly) {
        return filteredRecipesUseCase.execute(query, tagIds, favsOnly);
    }

    public Recipe createRecipeWithTags(String name, List<RawIngredientData> rawIngredients, String instructions,
                                       String prepTime, String servings, List<Integer> tagIds) {

        int time = parseSafeInt(prepTime, BusinessExceptionStrings.FIELD_PREP_TIME);
        int serves = parseSafeInt(servings, BusinessExceptionStrings.FIELD_SERVINGS);

        List<Ingredient> ingredients = recipeServices.mapToDomainIngredients(rawIngredients);


        Recipe draft = new Recipe(0, name, ingredients, instructions, time, serves, new ArrayList<>(), false);

        return createRecipeWithTagsUseCase.execute(draft, tagIds);
    }

    public Recipe updateRecipeWithTags(int recipeId, String name, List<RawIngredientData> rawIngredients, String instructions,
                                       String prepTime, String servings, List<Integer> tagIds)  {

        List<Ingredient> ingredients = recipeServices.mapToDomainIngredients(rawIngredients);
        int time = parseSafeInt(prepTime, BusinessExceptionStrings.FIELD_PREP_TIME);
        int serves = parseSafeInt(servings, BusinessExceptionStrings.FIELD_SERVINGS);

        return updateRecipeWithTagsUseCase.execute(recipeId, name, ingredients, instructions, time, serves, tagIds);
    }

    public List<Integer> getTagIdsFromNames(List<String> names) {
        return tagServices.getIdsFromNames(names); // Pure delegation
    }


    public Recipe toggleFavorite(int id) {
        return favoriteServices.toggleFavorite(id);
    }

    public List<Recipe> getAllRecipes() {
        return recipeServices.getAllRecipes();
    }

    public Recipe getRecipeById(int id) {
        return recipeServices.getRecipeById(id);
    }

    public Recipe deleteRecipe(int id) {
        return recipeServices.deleteRecipe(id);
    }

    public List<RecipeTag> getAvailableTags() {
        return tagServices.getAllTags();
    }

    public RecipeTag createNewTag(String name) {
        return tagServices.createTag(name);
    }
    public void deleteTag(int tagId) {
        tagServices.deleteTag(tagId);
    }

    private int parseSafeInt(String value, String fieldName) {
        try {
            int result = Integer.parseInt(value);
            if (result < 0) {
                throw new IllegalArgumentException(String.format("%s cannot be negative", fieldName));
            }
            return result;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(String.format(BusinessExceptionStrings.INVALID_INTEGER_FORMAT, fieldName));
        }
    }

}
