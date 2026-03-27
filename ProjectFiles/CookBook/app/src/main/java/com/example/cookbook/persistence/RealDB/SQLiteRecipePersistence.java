package com.example.cookbook.persistence.RealDB;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.cookbook.exceptions.RecipeNotFoundException;
import com.example.cookbook.models.Ingredient;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.models.Unit;
import com.example.cookbook.persistence.constants.PersistenceExceptionStrings;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;

import java.util.ArrayList;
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
                null, null, null, null, null, null
        );

        if (cursor.moveToFirst()) {
            do {
                recipes.add(cursorToRecipe(cursor, db));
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

        // Insert the recipe row
        long newId = db.insert(
                DatabaseHelper.TABLE_RECIPES,
                null,
                recipeToContentValues(recipe)
        );

        // Insert each ingredient linked to the new recipe
        for (Ingredient ingredient : recipe.getIngredients()) {
            insertIngredient(db, newId, ingredient);
        }

        // Insert each tag link into recipe_tags
        for (RecipeTag tag : recipe.getRecipeTags()) {
            insertRecipeTag(db, newId, tag.getTagId());
        }

        return new Recipe(
                (int) newId,
                recipe.getName(),
                recipe.getIngredients(),
                recipe.getInstructions(),
                recipe.getCookingTime(),
                recipe.getServings(),
                recipe.getRecipeTags(),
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

        // ON DELETE CASCADE handles ingredients and recipe_tags automatically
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

        // Update the recipe row
        int rowsUpdated = db.update(
                DatabaseHelper.TABLE_RECIPES,
                recipeToContentValues(recipe),
                DatabaseHelper.COLUMN_ID + "=?",
                new String[]{String.valueOf(recipe.getId())}
        );

        if (rowsUpdated == 0) {
            throw new RecipeNotFoundException(PersistenceExceptionStrings.RECIPE_NOT_FOUND);
        }

        // Replace ingredients — delete old ones, insert new ones
        db.delete(
                DatabaseHelper.TABLE_INGREDIENTS,
                DatabaseHelper.COLUMN_RECIPE_ID + "=?",
                new String[]{String.valueOf(recipe.getId())}
        );
        for (Ingredient ingredient : recipe.getIngredients()) {
            insertIngredient(db, recipe.getId(), ingredient);
        }

        // Replace recipe_tags — delete old links, insert new ones
        db.delete(
                DatabaseHelper.TABLE_RECIPE_TAGS,
                DatabaseHelper.COLUMN_RECIPE_ID + "=?",
                new String[]{String.valueOf(recipe.getId())}
        );
        for (RecipeTag tag : recipe.getRecipeTags()) {
            insertRecipeTag(db, recipe.getId(), tag.getTagId());
        }

        return getRecipeById(recipe.getId());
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
                null, null, null
        );

        if (cursor.moveToFirst()) {
            Recipe recipe = cursorToRecipe(cursor, db);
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
                null, null, null
        );

        if (cursor.moveToFirst()) {
            do {
                recipes.add(cursorToRecipe(cursor, db));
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
                null, null, null
        );

        if (cursor.moveToFirst()) {
            do {
                recipes.add(cursorToRecipe(cursor, db));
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
                DatabaseHelper.COLUMN_NAME + " LIKE ? AND " +
                        DatabaseHelper.COLUMN_IS_FAVORITE + "=?",
                new String[]{"%" + name + "%", "1"},
                null, null, null
        );

        if (cursor.moveToFirst()) {
            do {
                recipes.add(cursorToRecipe(cursor, db));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return recipes;
    }

    @Override
    public List<Recipe> getRecipesByTags(List<RecipeTag> tags) {
        if (tags == null || tags.isEmpty()) {
            return getAllRecipes();
        }

        // Build a query that returns only recipes which have ALL specified tags
        // using a GROUP BY + HAVING COUNT trick
        StringBuilder placeholders = new StringBuilder();
        String[] args = new String[tags.size() + 1];

        for (int i = 0; i < tags.size(); i++) {
            if (i > 0) placeholders.append(",");
            placeholders.append("?");
            args[i] = String.valueOf(tags.get(i).getTagId());
        }
        args[tags.size()] = String.valueOf(tags.size());

        String query =
                "SELECT r.* FROM " + DatabaseHelper.TABLE_RECIPES + " r " +
                        "JOIN " + DatabaseHelper.TABLE_RECIPE_TAGS + " rt ON r." +
                        DatabaseHelper.COLUMN_ID + " = rt." + DatabaseHelper.COLUMN_RECIPE_ID + " " +
                        "WHERE rt." + DatabaseHelper.COLUMN_TAG_ID + " IN (" + placeholders + ") " +
                        "GROUP BY r." + DatabaseHelper.COLUMN_ID + " " +
                        "HAVING COUNT(DISTINCT rt." + DatabaseHelper.COLUMN_TAG_ID + ") = ?";

        List<Recipe> recipes = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, args);

        if (cursor.moveToFirst()) {
            do {
                recipes.add(cursorToRecipe(cursor, db));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return recipes;
    }


    private ContentValues recipeToContentValues(Recipe recipe) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_NAME,         recipe.getName());
        values.put(DatabaseHelper.COLUMN_INSTRUCTIONS, recipe.getInstructions());
        values.put(DatabaseHelper.COLUMN_COOKING_TIME, recipe.getCookingTime());
        values.put(DatabaseHelper.COLUMN_SERVINGS,     recipe.getServings());
        values.put(DatabaseHelper.COLUMN_IS_FAVORITE,  recipe.isFavorite() ? 1 : 0);
        return values;
    }

    private void insertIngredient(SQLiteDatabase db, long recipeId, Ingredient ingredient) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_RECIPE_ID, recipeId);
        values.put(DatabaseHelper.COLUMN_NAME,      ingredient.getName());
        values.put(DatabaseHelper.COLUMN_QUANTITY,  ingredient.getQuantity());
        values.put(DatabaseHelper.COLUMN_UNIT,      ingredient.getUnit().name());
        db.insert(DatabaseHelper.TABLE_INGREDIENTS, null, values);
    }

    private void insertRecipeTag(SQLiteDatabase db, long recipeId, int tagId) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_RECIPE_ID, recipeId);
        values.put(DatabaseHelper.COLUMN_TAG_ID,    tagId);
        db.insert(DatabaseHelper.TABLE_RECIPE_TAGS, null, values);
    }

    // Converts a cursor row into a Recipe, loading its ingredients and tags
    private Recipe cursorToRecipe(Cursor cursor, SQLiteDatabase db) {
        int     id           = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
        String  name         = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME));
        String  instructions = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_INSTRUCTIONS));
        int     cookingTime  = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_COOKING_TIME));
        int     servings     = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SERVINGS));
        boolean isFavorite   = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_IS_FAVORITE)) == 1;

        List<Ingredient> ingredients = getIngredientsForRecipe(db, id);
        List<RecipeTag>  tags        = getTagsForRecipe(db, id);

        return new Recipe(id, name, ingredients, instructions, cookingTime, servings, tags, isFavorite);
    }

    // Loads all ingredients for a given recipe id
    private List<Ingredient> getIngredientsForRecipe(SQLiteDatabase db, int recipeId) {
        List<Ingredient> ingredients = new ArrayList<>();

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_INGREDIENTS,
                null,
                DatabaseHelper.COLUMN_RECIPE_ID + "=?",
                new String[]{String.valueOf(recipeId)},
                null, null, null
        );

        if (cursor.moveToFirst()) {
            do {
                String name     = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME));
                double quantity = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_QUANTITY));
                Unit   unit     = Unit.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_UNIT)));
                ingredients.add(new Ingredient(name, quantity, unit));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return ingredients;
    }

    // Loads all tags for a given recipe id via the recipe_tags join table
    private List<RecipeTag> getTagsForRecipe(SQLiteDatabase db, int recipeId) {
        List<RecipeTag> tags = new ArrayList<>();

        String query =
                "SELECT t." + DatabaseHelper.COLUMN_ID + ", t." + DatabaseHelper.COLUMN_NAME +
                        " FROM " + DatabaseHelper.TABLE_TAGS + " t " +
                        " JOIN " + DatabaseHelper.TABLE_RECIPE_TAGS + " rt ON t." +
                        DatabaseHelper.COLUMN_ID + " = rt." + DatabaseHelper.COLUMN_TAG_ID +
                        " WHERE rt." + DatabaseHelper.COLUMN_RECIPE_ID + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(recipeId)});

        if (cursor.moveToFirst()) {
            do {
                int    tagId   = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
                String tagName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME));
                tags.add(new RecipeTag(tagId, tagName));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return tags;
    }
}