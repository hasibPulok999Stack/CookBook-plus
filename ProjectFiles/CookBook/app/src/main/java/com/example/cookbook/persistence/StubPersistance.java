package com.example.cookbook.persistence;

import java.util.ArrayList;
import java.util.List;

import com.example.cookbook.models.Recipe;

public class StubPersistance implements RecipeDataAccess {
    private static List<Recipe> recipes = new ArrayList<>();

    public StubPersistance() {
            recipes.add(new Recipe("Spaghetti Bolognese", "400g Spaghetti, 500g Ground Beef, 700ml Tomato Sauce, 1 Onion (diced), 3 Garlic Cloves (minced), 2 tbsp Olive Oil, Salt and Pepper to taste",
                    "Bring 4L salted water to boil and cook spaghetti for 8-10 minutes until al dente. Heat olive oil in large pan over medium-high heat. Sauté diced onion for 3 minutes, add minced garlic and cook 1 minute. Add ground beef, breaking it apart, and brown for 5-7 minutes. Drain excess fat. Pour in tomato sauce, season with salt and pepper, and simmer on low for 15 minutes. Drain pasta and combine with sauce.", 30, false));
            recipes.add(new Recipe("Chicken Curry", "500g Chicken Breast (cubed), 2 tbsp Curry Powder, 400ml Coconut Milk, 1 Onion (chopped), 3 Garlic Cloves (minced), 1 tbsp Fresh Ginger (grated), 2 tbsp Vegetable Oil, 1 tsp Cumin, Salt to taste",
                    "Heat vegetable oil in large pot over medium heat. Add chopped onion and cook for 4 minutes until softened. Add minced garlic and grated ginger, cook for 1 minute until fragrant. Increase heat to medium-high and add cubed chicken. Cook for 6-8 minutes until browned on all sides. Sprinkle curry powder and cumin over chicken, stir for 1 minute to toast spices. Pour in coconut milk, reduce heat to low, and simmer uncovered for 20 minutes, stirring occasionally. Season with salt and serve over rice.", 40, false));
            recipes.add(new Recipe("Grilled Cheese Sandwich", "2 Slices Bread (white or sourdough), 2 Slices Cheddar Cheese, 1 tbsp Butter (softened)",
                    "Spread softened butter evenly on one side of each bread slice. Place one slice butter-side down in cold non-stick pan. Layer cheese slices on bread in pan. Top with second bread slice, butter-side up. Turn heat to medium-low. Cook for 3-4 minutes until bottom is golden brown. Flip carefully with spatula and cook second side for 3 minutes until golden and cheese is melted. Remove from heat and let rest 1 minute before cutting diagonally.", 10, false));
            recipes.add(new Recipe("Beef Tacos", "500g Ground Beef (80/20), 8 Taco Shells, 2 cups Lettuce (shredded), 1 cup Cheddar Cheese (shredded), 1 packet Taco Seasoning, 1/4 cup Water, Salsa and Sour Cream for topping",
                    "Preheat oven to 180°C (350°F). Place taco shells on baking sheet and warm in oven for 5 minutes. Meanwhile, heat large skillet over medium-high heat. Add ground beef and cook for 6-8 minutes, breaking apart with wooden spoon until browned. Drain excess fat. Add taco seasoning and water to beef, stir well. Reduce heat to low and simmer for 4-5 minutes until liquid is absorbed. Remove taco shells from oven. Fill each shell with 2-3 tablespoons beef mixture. Top with shredded lettuce, cheese, salsa, and sour cream.", 25, false));
            recipes.add(new Recipe("Chicken Alfredo Pasta", "300g Fettuccine Pasta, 400g Chicken Breast (sliced), 200ml Heavy Cream, 100g Parmesan Cheese (grated), 3 Garlic Cloves (minced), 3 tbsp Butter, 2 tbsp Olive Oil, Salt and Pepper to taste, Fresh Parsley (chopped)",
                    "Bring large pot of salted water to boil. Cook fettuccine for 10-12 minutes until al dente, drain and set aside. Season chicken slices with salt and pepper. Heat olive oil in large skillet over medium-high heat. Cook chicken for 4-5 minutes per side until golden and cooked through (internal temp 165°F). Remove and set aside. In same skillet, melt butter over medium heat. Add minced garlic and sauté for 1 minute. Pour in heavy cream and bring to gentle simmer. Reduce heat to low, gradually whisk in grated parmesan until smooth, about 3 minutes. Add cooked pasta and chicken to sauce, toss to coat. Garnish with fresh parsley and serve immediately.", 35, false));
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
        return null; // Not Found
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
