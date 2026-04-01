package com.example.cookbook.business.services;

import com.example.cookbook.DataTransferObject.RawIngredientData;
import com.example.cookbook.business.constants.BusinessExceptionStrings;
import com.example.cookbook.business.constants.BusinessRuleConstants;
import com.example.cookbook.business.validation.BaseValidator;
import com.example.cookbook.business.validation.RecipeValidator;
import com.example.cookbook.exceptions.BusinessRuleException;
import com.example.cookbook.models.Ingredient;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.Unit;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles core recipe CRUD operations.
 * Search is handled by SearchServices.
 * Favorites are handled by FavoriteServices.
 * Filtering by tags is handled by FilterServices.
 */
public class RecipeServices {

    private final RecipeDataAccess recipeDataAccess;

    public RecipeServices(RecipeDataAccess recipeDataAccess) {
        if (recipeDataAccess == null) {
            throw new IllegalArgumentException(BusinessExceptionStrings.NULL_DATA_ACCESS);
        }
        this.recipeDataAccess = recipeDataAccess;
    }

    public List<Recipe> getAllRecipes() {
        return recipeDataAccess.getAllRecipes();
    }

    public Recipe getRecipeById(int id) {
        BaseValidator.validateId(id);
        return recipeDataAccess.getRecipeById(id);
    }

    public Recipe createRecipe(Recipe recipe) {
        RecipeValidator.validateRecipe(recipe);
        // 2. Business Rule: System Capacity
        List<Recipe> currentRecipes = recipeDataAccess.getAllRecipes();
        if (currentRecipes.size() >= BusinessRuleConstants.MAX_TOTAL_RECIPES) {
            throw new BusinessRuleException(BusinessExceptionStrings.RECIPE_LIMIT_REACHED);
        }
        // 3. Business Rule: Duplicate Name
        checkDuplicateName(recipe.getName(), BusinessRuleConstants.NEW_RECIPE_ID);
        return recipeDataAccess.addRecipe(recipe);
    }

    public Recipe updateRecipe(Recipe recipe) {
        RecipeValidator.validateRecipeForUpdate(recipe);
        checkDuplicateName(recipe.getName(), recipe.getId());
        return recipeDataAccess.updateRecipe(recipe);
    }

    public Recipe deleteRecipe(int id) {
        Recipe existingRecipe = this.getRecipeById(id);
        return recipeDataAccess.deleteRecipe(existingRecipe);
    }

    /**
     * Transforms DTO data from the UI into domain-specific Ingredient objects.
     * This centralizes the parsing logic and ensures consistent data types.
     */
    public List<Ingredient> mapToDomainIngredients(List<RawIngredientData> raw) {
        List<Ingredient> domainList = new ArrayList<>();
        if (raw == null) {
            return domainList;
        }
        for (RawIngredientData dto : raw) {
            try {
                domainList.add(new Ingredient(
                        dto.getNameStr(),
                        Double.parseDouble(dto.getQuantityStr()),
                        dto.getUnit()
                ));
            } catch (NumberFormatException e) {
                // Provide a clear message about which ingredient is the problem
                throw new IllegalArgumentException(String.format(BusinessExceptionStrings.INVALID_QUANTITY_FORMAT, dto.getNameStr()));
            }
        }
        return domainList;
    }

    // ── Private Helpers ───────────────────────────────────────────────────────

    /**
     * Checks whether a recipe with the given name already exists.
     * Excludes the recipe with {@code excludeId} so that updating a recipe
     * with its own name does not trigger a false duplicate error.
     *
     * @param name      the name to check
     * @param excludeId the ID of the recipe being updated, or -1 for new recipes
     */
    private void checkDuplicateName(String name, int excludeId) {
        List<Recipe> existing = recipeDataAccess.searchRecipesByName(name.trim());
        for (Recipe r : existing) {
            if (r.getName().equalsIgnoreCase(name.trim()) && r.getId() != excludeId) {
                throw new BusinessRuleException(
                        BusinessExceptionStrings.DUPLICATE_RECIPE_NAME);
            }
        }
    }
}
