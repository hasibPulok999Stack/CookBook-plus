package com.example.cookbook.persistence.StubDatabase;

import java.util.ArrayList;
import java.util.List;

import com.example.cookbook.exceptions.RecipeNotFoundException;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.persistence.constants.PersistenceExceptionStrings;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;

public class StubPersistence implements RecipeDataAccess {

    private final List<Recipe> recipes;
    private int nextId;

    public StubPersistence() {
        this.recipes = new ArrayList<>();
        this.nextId = 1;
        this.initializeRecipes();
    }

    @Override
    public List<Recipe> getAllRecipes() {
        List<Recipe> recipeCopies = new ArrayList<>();
        for (Recipe recipe : recipes) {
            recipeCopies.add(new Recipe(recipe));
        }
        return recipeCopies;
    }

    @Override
    public Recipe addRecipe(Recipe recipe) {
        if (recipe == null) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.NULL_RECIPE);
        }
        if (recipe.getId() > 0 && containsId(recipe.getId())) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.INVALID_RECIPE_ID);
        }

        final Recipe recipeToStore;
        if (recipe.getId() <= 0) {
            recipeToStore = new Recipe(
                    nextId++,
                    recipe.getName(),
                    recipe.getIngredients(),
                    recipe.getInstructions(),
                    recipe.getCookingTime(),
                    recipe.getServings(),
                    recipe.isFavorite());
        } else {
            recipeToStore = new Recipe(recipe);
            nextId = Math.max(nextId, recipe.getId() + 1);
        }

        recipes.add(new Recipe(recipeToStore));
        return new Recipe(recipeToStore);
    }

    @Override
    public Recipe deleteRecipe(Recipe recipe) {
        if (recipe == null) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.NULL_RECIPE);
        }
        if (recipe.getId() <= 0) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.INVALID_RECIPE_ID);
        }

        for (int i = 0; i < recipes.size(); i++) {
            if (recipes.get(i).getId() == recipe.getId()) {
                return new Recipe(recipes.remove(i));
            }
        }
        throw new RecipeNotFoundException(PersistenceExceptionStrings.RECIPE_NOT_FOUND);
    }

    @Override
    public Recipe updateRecipe(Recipe recipe) {
        if (recipe == null) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.NULL_RECIPE);
        }
        if (recipe.getId() <= 0) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.INVALID_RECIPE_ID);
        }

        for (int i = 0; i < recipes.size(); i++) {
            if (recipes.get(i).getId() == recipe.getId()) {
                recipes.set(i, new Recipe(recipe));
                return new Recipe(recipe);
            }
        }
        throw new RecipeNotFoundException(PersistenceExceptionStrings.RECIPE_NOT_FOUND);
    }

    @Override
    public Recipe getRecipeById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.INVALID_RECIPE_ID);
        }

        for (Recipe recipe : recipes) {
            if (recipe.getId() == id) {
                return new Recipe(recipe);
            }
        }
        throw new RecipeNotFoundException(PersistenceExceptionStrings.RECIPE_NOT_FOUND);
    }

    @Override
    public List<Recipe> getFavoriteRecipes() {
        List<Recipe> favoriteRecipes = new ArrayList<>();
        for (Recipe recipe : recipes) {
            if (recipe.isFavorite()) {
                favoriteRecipes.add(new Recipe(recipe));
            }
        }
        return favoriteRecipes;
    }

    @Override
    public List<Recipe> searchRecipesByName(String name) {
        List<Recipe> results = new ArrayList<>();

        String searchTerm = name.toLowerCase();

        for (Recipe recipe : recipes) {
            if (recipe.getName().toLowerCase().contains(searchTerm)) {
                results.add(recipe);
            }
        }

        return results;
    }

    @Override
    public List<Recipe> searchFavoriteRecipesByName(String name) {
        List<Recipe> results = new ArrayList<>();

        String searchTerm = name.toLowerCase();

        for (Recipe recipe : recipes) {
            if (recipe.isFavorite() && recipe.getName().toLowerCase().contains(searchTerm)) {
                results.add(recipe);
            }
        }

        return results;
    }

    private void initializeRecipes() {
        addRecipe(new Recipe(
                0,
                "Spaghetti Bolognese",
                List.of("400g Spaghetti", "500g Ground Beef", "700ml Tomato Sauce", "1 Onion"),
                "Boil salted water and cook spaghetti until al dente. In a separate pan, saute onion in oil, add beef and cook until browned. Pour tomato sauce, season, and simmer for 10-12 minutes. Drain pasta, mix with sauce, and rest for 1 minute before serving.",
                30,
                4,
                false));
        addRecipe(new Recipe(
                0,
                "Chicken Curry",
                List.of("500g Chicken", "2 tbsp Curry Powder", "400ml Coconut Milk"),
                "Heat oil in a deep pan, cook chicken pieces until lightly golden, then add curry powder and stir for 30 seconds. Add coconut milk with a splash of water and simmer on low heat for 15-20 minutes. Stir occasionally until the sauce thickens and coats the chicken evenly.",
                40,
                4,
                true));
        addRecipe(new Recipe(
                0,
                "Vegetable Fried Rice",
                List.of("3 cups Cooked Rice", "1 cup Mixed Vegetables", "2 Eggs", "2 tbsp Soy Sauce"),
                "Heat a wok with oil, scramble eggs, and set them aside. Stir-fry vegetables for 3-4 minutes over high heat, then add rice and break up clumps. Return eggs to the wok, add soy sauce, toss well, and cook for 2 more minutes so flavors blend.",
                20,
                3,
                false));
        addRecipe(new Recipe(
                0,
                "Creamy Tomato Soup",
                List.of("6 Tomatoes", "1 Onion", "2 Garlic Cloves", "1/2 cup Cream"),
                "Roast tomatoes, onion, and garlic until soft and slightly charred. Blend until smooth, transfer to a pot, and simmer for 8-10 minutes with salt and pepper. Stir in cream at the end on low heat and cook for 1 minute without boiling.",
                25,
                4,
                false));
        addRecipe(new Recipe(
                0,
                "Pancakes",
                List.of("1 cup Flour", "1 Egg", "1 cup Milk", "1 tbsp Sugar", "1 tsp Baking Powder"),
                "Whisk dry ingredients in one bowl and wet ingredients in another, then combine until just mixed. Heat a non-stick pan and lightly grease it. Pour small batter rounds, cook until bubbles form, flip, and cook the second side until golden.",
                15,
                2,
                true));
    }

    private boolean containsId(int id) {
        for (Recipe recipe : recipes) {
            if (recipe.getId() == id) {
                return true;
            }
        }
        return false;
    }
}
