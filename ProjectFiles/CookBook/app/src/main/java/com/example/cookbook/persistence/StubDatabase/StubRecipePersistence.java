package com.example.cookbook.persistence.StubDatabase;

import java.util.ArrayList;
import java.util.List;

import com.example.cookbook.exceptions.DataAccessException;
import com.example.cookbook.exceptions.RecipeNotFoundException;
import com.example.cookbook.exceptions.RecipeTagNotFoundException;
import com.example.cookbook.models.Ingredient;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.models.Unit;
import com.example.cookbook.persistence.constants.PersistenceExceptionStrings;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;
import com.example.cookbook.persistence.interfaces.RecipeTagDataAccess;

public class StubRecipePersistence implements RecipeDataAccess {

    private final List<Recipe> recipes;
    private int nextId;

    public StubRecipePersistence(RecipeTagDataAccess tagDataAccess) {
        this.recipes = new ArrayList<>();
        this.nextId = 1;
        this.initializeRecipes(tagDataAccess);
    }

    @Override
    public List<Recipe> getAllRecipes() {
        try {
            List<Recipe> recipeCopies = new ArrayList<>();
            for (Recipe recipe : recipes) {
                recipeCopies.add(new Recipe(recipe));
            }
            return recipeCopies;
        } catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        }
    }

    @Override
    public Recipe addRecipe(Recipe recipe) {
        if (recipe == null) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.NULL_RECIPE);
        }

        try {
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
                        recipe.getRecipeTags(),
                        recipe.isFavorite());
            } else {
                recipeToStore = new Recipe(recipe);
                nextId = Math.max(nextId, recipe.getId() + 1);
            }

            recipes.add(new Recipe(recipeToStore));
            return new Recipe(recipeToStore);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        }
    }

    @Override
    public Recipe deleteRecipe(Recipe recipe) {
        if (recipe == null) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.NULL_RECIPE);
        }

        try {
            for (int i = 0; i < recipes.size(); i++) {
                if (recipes.get(i).getId() == recipe.getId()) {
                    return new Recipe(recipes.remove(i));
                }
            }
            throw new RecipeNotFoundException(PersistenceExceptionStrings.RECIPE_NOT_FOUND);
        } catch (RecipeNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        }
    }

    @Override
    public Recipe updateRecipe(Recipe recipe) {
        if (recipe == null) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.NULL_RECIPE);
        }

        try {
            for (int i = 0; i < recipes.size(); i++) {
                if (recipes.get(i).getId() == recipe.getId()) {
                    recipes.set(i, new Recipe(recipe));
                    return new Recipe(recipe);
                }
            }
            throw new RecipeNotFoundException(PersistenceExceptionStrings.RECIPE_NOT_FOUND);
        } catch (RecipeNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        }
    }

    @Override
    public Recipe getRecipeById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.INVALID_RECIPE_ID);
        }

        try {
            for (Recipe recipe : recipes) {
                if (recipe.getId() == id) {
                    return new Recipe(recipe);
                }
            }
            throw new RecipeNotFoundException(PersistenceExceptionStrings.RECIPE_NOT_FOUND);
        } catch (RecipeNotFoundException | IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        }
    }

    @Override
    public List<Recipe> getFavoriteRecipes() {
        try {
            List<Recipe> favoriteRecipes = new ArrayList<>();
            for (Recipe recipe : recipes) {
                if (recipe.isFavorite()) {
                    favoriteRecipes.add(new Recipe(recipe));
                }
            }
            return favoriteRecipes;
        } catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        }
    }

    @Override
    public List<Recipe> searchRecipesByName(String name) {
        final String searchTerm = (name == null) ? "" : name.toLowerCase();

        try {
            List<Recipe> results = new ArrayList<>();
            for (Recipe recipe : recipes) {
                if (recipe.getName().toLowerCase().contains(searchTerm)) {
                    results.add(new Recipe(recipe));
                }
            }
            return results;
        } catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        }
    }

    @Override
    public List<Recipe> searchFavoriteRecipesByName(String name) {
        final String searchTerm = (name == null) ? "" : name.toLowerCase();

        try {
            List<Recipe> results = new ArrayList<>();
            for (Recipe recipe : recipes) {
                if (recipe.isFavorite() && recipe.getName().toLowerCase().contains(searchTerm)) {
                    results.add(new Recipe(recipe));
                }
            }
            return results;
        } catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        }
    }

    private void initializeRecipes(RecipeTagDataAccess tagDataAccess) {
        try {
            List<RecipeTag> allTags = tagDataAccess.getAllTags();
            // Tags
            RecipeTag dinner = findTag(allTags, "Dinner");
            RecipeTag quickMeal = findTag(allTags, "Quick Meal");
            RecipeTag vegetarian = findTag(allTags, "Vegetarian");
            RecipeTag breakfast = findTag(allTags, "Breakfast");
            RecipeTag soup = findTag(allTags, "Soup");

            addRecipe(new Recipe(
                    0,
                    "Spaghetti Bolognese",
                    List.of(
                            new Ingredient("Spaghetti", 400, Unit.GRAM),
                            new Ingredient("Ground Beef", 500, Unit.GRAM),
                            new Ingredient("Tomato Sauce", 700, Unit.MILLILITER),
                            new Ingredient("Onion", 1, Unit.PIECE)
                    ),
                    "Boil salted water and cook spaghetti until al dente. In a separate pan, saute onion in oil, add beef and cook until browned. Pour tomato sauce, season, and simmer for 10-12 minutes. Drain pasta, mix with sauce, and rest for 1 minute before serving.",
                    30,
                    4,
                    List.of(dinner),
                    false));
            addRecipe(new Recipe(
                    0,
                    "Chicken Curry",
                    List.of(
                            new Ingredient("Chicken", 500, Unit.GRAM),
                            new Ingredient("Curry Powder", 2, Unit.TABLESPOON),
                            new Ingredient("Coconut Milk", 400, Unit.MILLILITER)
                    ),
                    "Heat oil in a deep pan, cook chicken pieces until lightly golden, then add " +
                            "curry powder and stir for 30 seconds. Add coconut milk with a splash of water " +
                            "and simmer on low heat for 15-20 minutes. Stir occasionally until the sauce " +
                            "thickens and coats the chicken evenly.",
                    40, 4,
                    List.of(dinner),
                    true));


            addRecipe(new Recipe(
                    0,
                    "Vegetable Fried Rice",
                    List.of(
                            new Ingredient("Cooked Rice", 3, Unit.CUP),
                            new Ingredient("Mixed Vegetables", 1, Unit.CUP),
                            new Ingredient("Eggs", 2, Unit.PIECE),
                            new Ingredient("Soy Sauce", 2, Unit.TABLESPOON)
                    ),
                    "Heat a wok with oil, scramble eggs, and set them aside. Stir-fry vegetables " +
                            "for 3-4 minutes over high heat, then add rice and break up clumps. Return eggs " +
                            "to the wok, add soy sauce, toss well, and cook for 2 more minutes so flavors blend.",
                    20, 3,
                    List.of(quickMeal, vegetarian),
                    false));

            addRecipe(new Recipe(
                    0,
                    "Creamy Tomato Soup",
                    List.of(
                            new Ingredient("Tomatoes", 6, Unit.PIECE),
                            new Ingredient("Onion", 1, Unit.PIECE),
                            new Ingredient("Garlic Cloves", 2, Unit.CLOVE),
                            new Ingredient("Cream", 0.5, Unit.CUP)
                    ),
                    "Roast tomatoes, onion, and garlic until soft and slightly charred. Blend until " +
                            "smooth, transfer to a pot, and simmer for 8-10 minutes with salt and pepper. " +
                            "Stir in cream at the end on low heat and cook for 1 minute without boiling.",
                    25, 4,
                    List.of(soup, vegetarian),
                    false));


            addRecipe(new Recipe(
                    0,
                    "Pancakes",
                    List.of(
                            new Ingredient("Flour", 1, Unit.CUP),
                            new Ingredient("Egg", 1, Unit.PIECE),
                            new Ingredient("Milk", 1, Unit.CUP),
                            new Ingredient("Sugar", 1, Unit.TABLESPOON),
                            new Ingredient("Baking Powder", 1, Unit.TEASPOON)
                    ),
                    "Whisk dry ingredients in one bowl and wet ingredients in another, then combine " +
                            "until just mixed. Heat a non-stick pan and lightly grease it. Pour small batter " +
                            "rounds, cook until bubbles form, flip, and cook the second side until golden.",
                    15, 2,
                    List.of(breakfast, quickMeal),
                    true));
        }  catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        }

    }

    private boolean containsId(int id) {
        for (Recipe recipe : recipes) {
            if (recipe.getId() == id) {
                return true;
            }
        }
        return false;
    }

    private RecipeTag findTag(List<RecipeTag> tags, String name) {
        for (RecipeTag tag : tags) {
            if (tag.getTagName().equalsIgnoreCase(name)) {
                return tag;
            }
        }
        throw new RecipeTagNotFoundException(String.format(PersistenceExceptionStrings.TAG_NOT_FOUND_NAME, name));
    }
}
