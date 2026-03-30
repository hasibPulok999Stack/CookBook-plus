package com.example.cookbook.business;

import com.example.cookbook.DataTransferObject.RawIngredientData;
import com.example.cookbook.business.services.*;
import com.example.cookbook.business.usecases.*;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.Ingredient;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;
import com.example.cookbook.persistence.interfaces.RecipeTagDataAccess;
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
    private final SearchServices searchServices;
    private final FilterServices filterServices;

    private final GetFilteredRecipesUseCase filteredRecipesUseCase;
    private final CreateRecipeWithTagsUseCase createRecipeWithTagsUseCase;
    private final UpdateRecipeWithTagsUseCase updateRecipeWithTagsUseCase;


    /**
     * INTERNAL WIRING: The Manager receives the Data Access interfaces
     * and constructs the entire internal business logic tree.
     */
    public RecipeManager(RecipeDataAccess recipeDB, RecipeTagDataAccess tagDB) {
        this.recipeServices = new RecipeServices(recipeDB);
        this.tagServices = new RecipeTagServices(tagDB);
        this.favoriteServices = new FavoriteServices(recipeDB);

        this.searchServices = new SearchServices(recipeDB);
        this.filterServices = new FilterServices(recipeDB, tagDB);

        this.filteredRecipesUseCase = new GetFilteredRecipesUseCase(searchServices, filterServices, favoriteServices, recipeServices);
        this.createRecipeWithTagsUseCase = new CreateRecipeWithTagsUseCase(recipeServices, tagServices);
        this.updateRecipeWithTagsUseCase = new UpdateRecipeWithTagsUseCase(recipeServices, tagServices);
    }

    // --- High-Level Orchestrated Use Cases ---

    public List<Recipe> getFilteredResults(String query, List<Integer> tagIds, boolean favsOnly) {
        return filteredRecipesUseCase.execute(query, tagIds, favsOnly);
    }

    public List<Recipe> getFavoriteRecipes() {
        return filteredRecipesUseCase.execute("", new ArrayList<>(), true);
    }

    public Recipe createRecipeWithTags(String name, List<RawIngredientData> rawIngredients, String instructions,
                                       String prepTime, String servings, List<Integer> tagIds) {

        validateRecipeData(name, prepTime, servings);
        List<Ingredient> ingredients = mapToDomainIngredients(rawIngredients);
        int time = Integer.parseInt(prepTime);
        int serves = Integer.parseInt(servings);

        Recipe draft = new Recipe(0, name, ingredients, instructions, time, serves, new ArrayList<>(), false);

        return createRecipeWithTagsUseCase.execute(draft, tagIds);
    }

    public Recipe updateRecipeWithTags(int recipeId, String name, List<RawIngredientData> rawIngredients, String instructions,
                                       String prepTime, String servings, List<Integer> tagIds)  {

        List<Ingredient> ingredients = mapToDomainIngredients(rawIngredients);
        int time = Integer.parseInt(prepTime);
        int serves = Integer.parseInt(servings);

        return updateRecipeWithTagsUseCase.execute(recipeId, name, ingredients, instructions, time, serves, tagIds);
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

    private void validateRecipeData(String name, String prepTime, String servings) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Recipe name is required.");
        }
        if (!prepTime.matches("\\d+")) {
            throw new IllegalArgumentException("Preparation time must be a positive number.");
        }
        if (!servings.matches("\\d+")) {
            throw new IllegalArgumentException("Servings must be a positive number.");
        }
    }
    private List<Ingredient> mapToDomainIngredients(List<RawIngredientData> raw) {
        List<Ingredient> domainList = new ArrayList<>();
        for (RawIngredientData dto : raw) {
            domainList.add(new Ingredient(
                    dto.getNameStr(),
                    Double.parseDouble(dto.getQuantityStr()),
                    dto.getUnit()
            ));
        }
        return domainList;
    }

}
