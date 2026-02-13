package com.example.cookbook.persistence;

import java.util.ArrayList;
import java.util.List;

import com.example.cookbook.models.Recipe;

public class StubPersistance implements RecipeDataAccess {
    private static List<Recipe> recipes = new ArrayList<>();

    public StubPersistance() {
        if (recipes.isEmpty()) {
            recipes.add(new Recipe("Spaghetti Bolognese", "Spaghetti, Ground Beef, Tomato Sauce",
                    "Cook spaghetti. Brown beef. Combine with sauce.", 30, false));
            recipes.add(new Recipe("Chicken Curry", "Chicken, Curry Powder, Coconut Milk",
                    "Cook chicken. Add curry powder. Stir in coconut milk.", 40, false));
            recipes.add(new Recipe("Grilled Cheese Sandwich", "Bread, Cheese, Butter",
                    "Butter bread. Place cheese between slices. Grill until golden.", 10, false));
        }
    }

    public List<Recipe> getAllRecipes() {
        return new ArrayList<>(recipes);
    }

    public Recipe addRecipe(Recipe recipe) {
        int index = recipes.indexOf(recipe);
        if (index >= 0) {
            return null;
        }

        recipes.add(recipe);
        return recipe;
    }

    public Recipe deleteRecipe(Recipe recipe) {
        int index = recipes.indexOf(recipe);
        if (index < 0) {
            return null;
        }
        recipes.remove(index);

        return recipe;
    }

    public void deleteAllRecipes() {
        recipes.clear();
    }


    public Recipe updateRecipe(Recipe newRecipe) {
        for (int i = 0; i < recipes.size(); i++) {
            if (recipes.get(i).getId() == newRecipe.getId()) {
                recipes.set(i, newRecipe);
                return newRecipe;
            }
        }
        return null;
    }

    public Recipe getRecipeById(int id) {
        for (Recipe recipe : recipes) {
            if (recipe.getId() == id) {
                return recipe;
            }
        }
        return null; // Not found
    }

}
