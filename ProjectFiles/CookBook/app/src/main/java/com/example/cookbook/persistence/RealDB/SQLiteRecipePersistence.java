package com.example.cookbook.persistence.RealDB;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.cookbook.exceptions.DataAccessException;
import com.example.cookbook.exceptions.RecipeNotFoundException;
import com.example.cookbook.models.Ingredient;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.models.Unit;
import com.example.cookbook.persistence.constants.PersistenceExceptionStrings;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SQLiteRecipePersistence implements RecipeDataAccess {

    private final DatabaseHelper dbHelper;

    public SQLiteRecipePersistence(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }


    @Override
    public List<Recipe> getAllRecipes() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(DatabaseHelper.TABLE_RECIPES, null, null, null, null, null, null)) {
            return cursorToRecipeList(cursor, db);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        }
    }

    @Override
    public Recipe addRecipe(Recipe recipe) {
        if (recipe == null) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.NULL_RECIPE);
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            long newId = db.insert(DatabaseHelper.TABLE_RECIPES, null, recipeToContentValues(recipe));
            if (newId == -1) {
                throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
            }

            for (Ingredient ingredient : recipe.getIngredients()) {
                insertIngredient(db, newId, ingredient);
            }

            for (RecipeTag tag : recipe.getRecipeTags()) {
                insertRecipeTag(db, newId, tag.getTagId());
            }

            db.setTransactionSuccessful();
            return new Recipe((int) newId, recipe.getName(), recipe.getIngredients(), recipe.getInstructions(),
                    recipe.getCookingTime(), recipe.getServings(), recipe.getRecipeTags(), recipe.isFavorite());
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        } finally {
            db.endTransaction();
        }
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
        db.beginTransaction();
        try {
            int rowsDeleted = db.delete(DatabaseHelper.TABLE_RECIPES, DatabaseHelper.COLUMN_ID + "=?",
                    new String[]{String.valueOf(recipe.getId())});

            if (rowsDeleted == 0) {
                throw new RecipeNotFoundException(PersistenceExceptionStrings.RECIPE_NOT_FOUND);
            }
            db.setTransactionSuccessful();
            return recipe;
        } catch (RecipeNotFoundException | IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        } finally {
            db.endTransaction();
        }
    }

    @Override
    public Recipe updateRecipe(Recipe recipe) {
        if (recipe == null) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.NULL_RECIPE);
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            int rowsUpdated = db.update(DatabaseHelper.TABLE_RECIPES, recipeToContentValues(recipe),
                    DatabaseHelper.COLUMN_ID + "=?", new String[]{String.valueOf(recipe.getId())});

            if (rowsUpdated == 0) {
                throw new RecipeNotFoundException(PersistenceExceptionStrings.RECIPE_NOT_FOUND);
            }

            db.delete(DatabaseHelper.TABLE_INGREDIENTS, DatabaseHelper.COLUMN_RECIPE_ID + "=?",
                    new String[]{String.valueOf(recipe.getId())});
            for (Ingredient ingredient : recipe.getIngredients()) {
                insertIngredient(db, recipe.getId(), ingredient);
            }

            db.delete(DatabaseHelper.TABLE_RECIPE_TAGS, DatabaseHelper.COLUMN_RECIPE_ID + "=?",
                    new String[]{String.valueOf(recipe.getId())});
            for (RecipeTag tag : recipe.getRecipeTags()) {
                insertRecipeTag(db, recipe.getId(), tag.getTagId());
            }

            db.setTransactionSuccessful();
            return getRecipeById(recipe.getId());
        } catch (RecipeNotFoundException | IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        } finally {
            db.endTransaction();
        }
    }

    @Override
    public Recipe getRecipeById(int id) {
        if (id <= 0) throw new IllegalArgumentException(PersistenceExceptionStrings.INVALID_RECIPE_ID);

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(DatabaseHelper.TABLE_RECIPES, null,
                DatabaseHelper.COLUMN_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null)) {

            if (cursor.moveToFirst()) {
                return cursorToRecipe(cursor, db);
            }
            throw new RecipeNotFoundException(String.format(PersistenceExceptionStrings.RECIPE_NOT_FOUND_ID, id));
        } catch (RecipeNotFoundException | IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        }
    }

    @Override
    public List<Recipe> getFavoriteRecipes() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(DatabaseHelper.TABLE_RECIPES, null,
                DatabaseHelper.COLUMN_IS_FAVORITE + "=?",
                new String[]{"1"}, null, null, null)) {
            return cursorToRecipeList(cursor, db);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        }
    }

    @Override
    public List<Recipe> searchRecipesByName(String name) {
        if (name == null) name = "";
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(DatabaseHelper.TABLE_RECIPES, null,
                DatabaseHelper.COLUMN_NAME + " LIKE ?",
                new String[]{"%" + name + "%"}, null, null, null)) {
            return cursorToRecipeList(cursor, db);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        }
    }

    @Override
    public List<Recipe> searchFavoriteRecipesByName(String name) {
        if (name == null) name = "";
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(DatabaseHelper.TABLE_RECIPES, null,
                DatabaseHelper.COLUMN_NAME + " LIKE ? AND " + DatabaseHelper.COLUMN_IS_FAVORITE + "=?",
                new String[]{"%" + name + "%", "1"}, null, null, null)) {
            return cursorToRecipeList(cursor, db);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        }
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

    private List<Recipe> cursorToRecipeList(Cursor cursor, SQLiteDatabase db) {
        List<Recipe> recipes = new ArrayList<>();
        List<Integer> recipeIds = new ArrayList<>();
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
                recipeIds.add(id);
            } while (cursor.moveToNext());
        }

        if (recipeIds.isEmpty()) return recipes;

        Map<Integer, List<Ingredient>> ingredientsMap = getAllIngredientsForRecipes(db, recipeIds);
        Map<Integer, List<RecipeTag>> tagsMap = getAllTagsForRecipes(db, recipeIds);

        cursor.moveToFirst();
        do {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME));
            String instructions = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_INSTRUCTIONS));
            int cookingTime = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_COOKING_TIME));
            int servings = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SERVINGS));
            boolean isFavorite = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_IS_FAVORITE)) == 1;

            List<Ingredient> ingredients = ingredientsMap.getOrDefault(id, new ArrayList<>());
            List<RecipeTag> tags = tagsMap.getOrDefault(id, new ArrayList<>());

            recipes.add(new Recipe(id, name, ingredients, instructions, cookingTime, servings, tags, isFavorite));
        } while (cursor.moveToNext());

        return recipes;
    }

    private Map<Integer, List<Ingredient>> getAllIngredientsForRecipes(SQLiteDatabase db, List<Integer> recipeIds) {
        Map<Integer, List<Ingredient>> map = new HashMap<>();
        StringBuilder placeholders = new StringBuilder();
        String[] args = new String[recipeIds.size()];
        for (int i = 0; i < recipeIds.size(); i++) {
            if (i > 0) placeholders.append(",");
            placeholders.append("?");
            args[i] = String.valueOf(recipeIds.get(i));
        }

        try (Cursor cursor = db.query(DatabaseHelper.TABLE_INGREDIENTS, null, DatabaseHelper.COLUMN_RECIPE_ID + " IN (" + placeholders + ")", args, null, null, null)) {
            if (cursor.moveToFirst()) {
                do {
                    int recipeId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RECIPE_ID));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME));
                    double quantity = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_QUANTITY));
                    Unit unit = Unit.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_UNIT)));
                    map.computeIfAbsent(recipeId, k -> new ArrayList<>()).add(new Ingredient(name, quantity, unit));
                } while (cursor.moveToNext());
            }
        }
        return map;
    }

    private Map<Integer, List<RecipeTag>> getAllTagsForRecipes(SQLiteDatabase db, List<Integer> recipeIds) {
        Map<Integer, List<RecipeTag>> map = new HashMap<>();
        StringBuilder placeholders = new StringBuilder();
        String[] args = new String[recipeIds.size()];
        for (int i = 0; i < recipeIds.size(); i++) {
            if (i > 0) placeholders.append(",");
            placeholders.append("?");
            args[i] = String.valueOf(recipeIds.get(i));
        }

        String query = "SELECT rt." + DatabaseHelper.COLUMN_RECIPE_ID + ", t." + DatabaseHelper.COLUMN_ID + ", t." + DatabaseHelper.COLUMN_NAME +
                " FROM " + DatabaseHelper.TABLE_TAGS + " t " +
                " JOIN " + DatabaseHelper.TABLE_RECIPE_TAGS + " rt ON t." + DatabaseHelper.COLUMN_ID + " = rt." + DatabaseHelper.COLUMN_TAG_ID +
                " WHERE rt." + DatabaseHelper.COLUMN_RECIPE_ID + " IN (" + placeholders + ")";

        try (Cursor cursor = db.rawQuery(query, args)) {
            if (cursor.moveToFirst()) {
                do {
                    int recipeId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RECIPE_ID));
                    int tagId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
                    String tagName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME));
                    map.computeIfAbsent(recipeId, k -> new ArrayList<>()).add(new RecipeTag(tagId, tagName));
                } while (cursor.moveToNext());
            }
        }
        return map;
    }

    private Recipe cursorToRecipe(Cursor cursor, SQLiteDatabase db) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME));
        String instructions = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_INSTRUCTIONS));
        int cookingTime = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_COOKING_TIME));
        int servings = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_SERVINGS));
        boolean isFavorite = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_IS_FAVORITE)) == 1;

        List<Ingredient> ingredients = getIngredientsForRecipe(db, id);
        List<RecipeTag> tags = getTagsForRecipe(db, id);

        return new Recipe(id, name, ingredients, instructions, cookingTime, servings, tags, isFavorite);
    }

    private List<Ingredient> getIngredientsForRecipe(SQLiteDatabase db, int recipeId) {
        List<Ingredient> ingredients = new ArrayList<>();
        try (Cursor cursor = db.query(DatabaseHelper.TABLE_INGREDIENTS, null,
                DatabaseHelper.COLUMN_RECIPE_ID + "=?",
                new String[]{String.valueOf(recipeId)}, null, null, null)) {

            if (cursor.moveToFirst()) {
                do {
                    String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME));
                    double quantity = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_QUANTITY));
                    Unit unit = Unit.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_UNIT)));
                    ingredients.add(new Ingredient(name, quantity, unit));
                } while (cursor.moveToNext());
            }
        }
        return ingredients;
    }

    private List<RecipeTag> getTagsForRecipe(SQLiteDatabase db, int recipeId) {
        List<RecipeTag> tags = new ArrayList<>();
        String query = "SELECT t." + DatabaseHelper.COLUMN_ID + ", t." + DatabaseHelper.COLUMN_NAME +
                " FROM " + DatabaseHelper.TABLE_TAGS + " t " +
                " JOIN " + DatabaseHelper.TABLE_RECIPE_TAGS + " rt ON t." + DatabaseHelper.COLUMN_ID + " = rt." + DatabaseHelper.COLUMN_TAG_ID +
                " WHERE rt." + DatabaseHelper.COLUMN_RECIPE_ID + " = ?";

        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(recipeId)})) {
            if (cursor.moveToFirst()) {
                do {
                    int tagId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
                    String tagName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME));
                    tags.add(new RecipeTag(tagId, tagName));
                } while (cursor.moveToNext());
            }
        }
        return tags;
    }
}
