package com.example.cookbook.persistence.RealDB;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.ContactsContract;

import com.example.cookbook.exceptions.RecipeNotFoundException;
import com.example.cookbook.persistence.constants.PersistenceExceptionStrings;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;
import com.example.cookbook.models.Recipe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SQLiteRecipePersistence implements RecipeDataAccess {

    private final DatabaseHelper dbHelper;

    public SQLiteRecipePersistence(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    @Override
    public List<Recipe> getAllRecipes() {
        List<Recipe> recipes = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_RECIPES,
                null,
                null,
                null,
                null,
                null,
                null
        );

        if (cursor.moveToFirst()) {
            do {
                recipes.add(cursorToRecipe(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();

        return recipes;
    }

    @Override
    public Recipe addRecipe(Recipe recipe) {

        if (recipe == null) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.NULL_RECIPE);
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        long rowId = db.insert(
                DatabaseHelper.TABLE_RECIPES,
                null,
                recipeToContentValues(recipe)
        );

        return new Recipe(
                (int) rowId,
                recipe.getName(),
                recipe.getIngredients(),
                recipe.getInstructions(),
                recipe.getCookingTime(),
                recipe.getServings(),
                recipe.isFavorite()
        );
    }

    @Override
    public Recipe deleteRecipe(Recipe recipe) {

        if (recipe == null) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.NULL_RECIPE);
        }
        if (recipe.getId() <= 0) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.INVALID_RECIPE_ID);
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsDeleted = db.delete(
                DatabaseHelper.TABLE_RECIPES,
                DatabaseHelper.COLUMN_ID + "=?",
                new String[]{String.valueOf(recipe.getId())}
        );

        if (rowsDeleted == 0) {
            throw new RecipeNotFoundException(PersistenceExceptionStrings.RECIPE_NOT_FOUND);
        }
        return recipe;
    }

    @Override
    public Recipe updateRecipe(Recipe recipe) {

        if (recipe == null) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.NULL_RECIPE);
        }
        if (recipe.getId() <= 0) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.INVALID_RECIPE_ID);
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        int rowsUpdated = db.update(
                DatabaseHelper.TABLE_RECIPES,
                recipeToContentValues(recipe),
                DatabaseHelper.COLUMN_ID + "=?",
                new String[]{String.valueOf(recipe.getId())}
        );

        if (rowsUpdated == 0) {
            throw new RecipeNotFoundException(PersistenceExceptionStrings.RECIPE_NOT_FOUND);
        }
        return recipe;
    }

    @Override
    public Recipe getRecipeById(int id) {

        if (id <= 0) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.INVALID_RECIPE_ID);
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_RECIPES,
                null,
                DatabaseHelper.COLUMN_ID + "=?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );

        if (cursor.moveToFirst()) {
            Recipe recipe = cursorToRecipe(cursor);
            cursor.close();
            return recipe;
        }

        cursor.close();

        throw new RecipeNotFoundException(PersistenceExceptionStrings.RECIPE_NOT_FOUND);
    }

    @Override
    public List<Recipe> getFavoriteRecipes() {

        List<Recipe> recipes = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_RECIPES,
                null,
                DatabaseHelper.COLUMN_IS_FAVORITE + "=?",
                new String[]{"1"},
                null,
                null,
                null
        );

        if (cursor.moveToFirst()) {
            do {
                recipes.add(cursorToRecipe(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();

        return recipes;
    }

    @Override
    public List<Recipe> searchRecipesByName(String name) {
        List<Recipe> recipes = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_RECIPES,
                null,
                DatabaseHelper.COLUMN_NAME + " LIKE ?",
                new String[]{"%" + name + "%"},
                null,
                null,
                null
        );

        if (cursor.moveToFirst()) {
            do {
                recipes.add(cursorToRecipe(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return recipes;
    }

    @Override
    public List<Recipe> searchFavoriteRecipesByName(String name) {
        List<Recipe> recipes = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_RECIPES,
                null,
                DatabaseHelper.COLUMN_NAME + " LIKE ? AND " + DatabaseHelper.COLUMN_IS_FAVORITE + "=?",
                new String[]{"%" + name + "%", "1"},
                null,
                null,
                null
        );

        if (cursor.moveToFirst()) {
            do {
                recipes.add(cursorToRecipe(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return recipes;
    }

    private ContentValues recipeToContentValues(Recipe recipe) {
        ContentValues  values = new ContentValues();

        values.put(DatabaseHelper.COLUMN_NAME, recipe.getName());
        values.put(DatabaseHelper.COLUMN_INGREDIENTS, listToString(recipe.getIngredients()));
        values.put(DatabaseHelper.COLUMN_INSTRUCTIONS, recipe.getInstructions());
        values.put(DatabaseHelper.COLUMN_COOKING_TIME, recipe.getCookingTime());
        values.put(DatabaseHelper.COLUMN_SERVINGS, recipe.getServings());
        values.put(DatabaseHelper.COLUMN_IS_FAVORITE, recipe.isFavorite() ? 1 : 0);

        return values;
    }

    // List -> String
    private String listToString(List<String> list) {
        if (list == null || list.isEmpty()) {
            return "";
        }
        return String.join(",", list);
    }

    // Convert database row -> Recipe object
    private Recipe cursorToRecipe(Cursor cursor) {

        int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
        String name = cursor.getString(cursor.getColumnIndexOrThrow((DatabaseHelper.COLUMN_NAME)));
        String ingredientsStr = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_INGREDIENTS));
        String instructions = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_INSTRUCTIONS));
        int cookingTime = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_COOKING_TIME));
        int servings = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SERVINGS));
        boolean isFavorite = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_IS_FAVORITE)) == 1;

        return new Recipe(
                id,
                name,
                stringToList(ingredientsStr),
                instructions,
                cookingTime,
                servings,
                isFavorite
        );
    }

    // String -> List
    private List<String> stringToList(String data) {
        if (data == null || data.isEmpty()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(Arrays.asList(data.split(",")));
    }
}
