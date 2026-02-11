package com.example.cookbook.persistence;

import java.util.ArrayList;
import java.util.List;

import com.example.cookbook.models.Recipe;

public class StubPersistance implements RecipeDataAccess {
    private List<Recipe> recipes;

    public StubPersistance() {

        this.recipes = new ArrayList<>();

        // Add some sample recipes
        recipes.add(new Recipe("Spaghetti Bolognese", "Spaghetti, Ground Beef, Tomato Sauce",
                "Cook spaghetti. Brown beef. Combine with sauce.", 30, "spaghetti.jpg"));
        recipes.add(new Recipe("Chicken Curry", "Chicken, Curry Powder, Coconut Milk",
                "Cook chicken. Add curry powder. Stir in coconut milk.", 40, "chicken_curry.jpg"));
        recipes.add(new Recipe("Grilled Cheese Sandwich", "Bread, Cheese, Butter",
                "Butter bread. Place cheese between slices. Grill until golden.", 10, "grilled_cheese.jpg"));
    }

    public List<Recipe> getAllRecipes() {
        return recipes;
    }

    public Recipe addRecipe(Recipe recipe) {
        int index = recipes.indexOf(recipe);
        if (index >= 0) {
            return null;
        } else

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

    public Recipe updateRecipe(Recipe oldRecipe, Recipe newRecipe) {
        int index = recipes.indexOf(oldRecipe);
        if (index < 0) {
            return null;
        }

        recipes.set(index, newRecipe);
        return newRecipe;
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
