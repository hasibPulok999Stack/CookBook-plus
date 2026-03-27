package com.example.cookbook.persistence.RealDB;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Information
    public static final String DATABASE_NAME = "cookbook.db";
    public static final int DATABASE_VERSION = 2;

    // Table name
    public static final String TABLE_RECIPES = "recipes";
    public static final String TABLE_INGREDIENTS = "ingredients";
    public static final String TABLE_TAGS = "tags";
    public static final String TABLE_RECIPE_TAGS = "recipe_tags";

    // Recipe Columns
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_INSTRUCTIONS = "instructions";
    public static final String COLUMN_COOKING_TIME = "cooking_time";
    public static final String COLUMN_SERVINGS = "servings";
    public static final String COLUMN_IS_FAVORITE = "is_favorite";

    // Ingredients Columns
    public static final String COLUMN_RECIPE_ID = "recipe_id";
    public static final String COLUMN_QUANTITY = "quantity";
    public static final String COLUMN_UNIT = "unit";

    // Tags Columns
    // reuses COLUMN_ID and COLUMN_NAME

    // Recipe Tags Columns
    public static final String COLUMN_TAG_ID = "tag_id";

    // Create Statements
    private static final String CREATE_TABLE_RECIPES =
            "CREATE TABLE " + TABLE_RECIPES + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NAME + " TEXT NOT NULL, " +
                    COLUMN_INSTRUCTIONS + " TEXT, " +
                    COLUMN_COOKING_TIME + " INTEGER, " +
                    COLUMN_SERVINGS + " INTEGER, " +
                    COLUMN_IS_FAVORITE + " INTEGER DEFAULT 0" +
                    ");";

    private static final String CREATE_TABLE_INGREDIENTS  =
            "CREATE TABLE " + TABLE_INGREDIENTS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_RECIPE_ID + " INTEGER NOT NULL, " +
                    COLUMN_NAME + " TEXT NOT NULL, " +
                    COLUMN_QUANTITY + " REAL NOT NULL, " +
                    COLUMN_UNIT + " TEXT NOT NULL, " +
                    "FOREIGN KEY(" + COLUMN_RECIPE_ID + ") REFERENCES " +
                    TABLE_RECIPES + "(" + COLUMN_ID + ") ON DELETE CASCADE" +
                    ");";

    private static final String CREATE_TABLE_TAGS =
            "CREATE TABLE " + TABLE_TAGS + " (" +
                    COLUMN_ID   + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NAME + " TEXT NOT NULL UNIQUE" +
                    ");";

    private static final String CREATE_TABLE_RECIPE_TAGS =
            "CREATE TABLE " + TABLE_RECIPE_TAGS + " (" +
                    COLUMN_RECIPE_ID + " INTEGER NOT NULL, " +
                    COLUMN_TAG_ID    + " INTEGER NOT NULL, " +
                    "PRIMARY KEY(" + COLUMN_RECIPE_ID + ", " + COLUMN_TAG_ID + "), " +
                    "FOREIGN KEY(" + COLUMN_RECIPE_ID + ") REFERENCES " +
                    TABLE_RECIPES + "(" + COLUMN_ID + ") ON DELETE CASCADE, " +
                    "FOREIGN KEY(" + COLUMN_TAG_ID + ") REFERENCES " +
                    TABLE_TAGS + "(" + COLUMN_ID + ") ON DELETE CASCADE" +
                    ");";


    public DatabaseHelper(Context context) {
        this(context, DATABASE_NAME);
    }

    public DatabaseHelper(Context context, String name) {
        super(context, name, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("PRAGMA foreign_keys = ON;");

        db.execSQL(CREATE_TABLE_RECIPES);
        db.execSQL(CREATE_TABLE_INGREDIENTS);
        db.execSQL(CREATE_TABLE_TAGS);
        db.execSQL(CREATE_TABLE_RECIPE_TAGS);

        insertDefaultTags(db);
        insertDefaultRecipes(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECIPE_TAGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INGREDIENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TAGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECIPES);
        onCreate(db);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        db.execSQL("PRAGMA foreign_keys = ON;");
    }

    private void insertDefaultTags(SQLiteDatabase db) {
        insertTag(db, "Dinner");
        insertTag(db, "Quick Meal");
        insertTag(db, "Vegetarian");
        insertTag(db, "Breakfast");
        insertTag(db, "Soup");
    }

    private void insertDefaultRecipes(SQLiteDatabase db) {

        long spaghettiId = insertRecipe(db,
                "Spaghetti Bolognese",
                "Boil salted water and cook spaghetti until al dente. In a separate pan, saute onion in oil, add beef and cook until browned. Pour tomato sauce, season, and simmer for 10-12 minutes. Drain pasta, mix with sauce, and rest for 1 minute before serving.",
                30, 4, 0);
        insertIngredient(db, spaghettiId, "Spaghetti",    400, "GRAM");
        insertIngredient(db, spaghettiId, "Ground Beef",  500, "GRAM");
        insertIngredient(db, spaghettiId, "Tomato Sauce", 700, "MILLILITER");
        insertIngredient(db, spaghettiId, "Onion",          1, "PIECE");
        insertRecipeTag(db, spaghettiId, getTagId(db, "Dinner"));

        long curryId = insertRecipe(db,
                "Chicken Curry",
                "Heat oil in a deep pan, cook chicken pieces until lightly golden, then add curry powder and stir for 30 seconds. Add coconut milk with a splash of water and simmer on low heat for 15-20 minutes. Stir occasionally until the sauce thickens and coats the chicken evenly.",
                40, 4, 1);
        insertIngredient(db, curryId, "Chicken",      500, "GRAM");
        insertIngredient(db, curryId, "Curry Powder",   2, "TABLESPOON");
        insertIngredient(db, curryId, "Coconut Milk", 400, "MILLILITER");
        insertRecipeTag(db, curryId, getTagId(db, "Dinner"));

        long friedRiceId = insertRecipe(db,
                "Vegetable Fried Rice",
                "Heat a wok with oil, scramble eggs, and set them aside. Stir-fry vegetables for 3-4 minutes over high heat, then add rice and break up clumps. Return eggs to the wok, add soy sauce, toss well, and cook for 2 more minutes so flavors blend.",
                20, 3, 0);
        insertIngredient(db, friedRiceId, "Cooked Rice",      3, "CUP");
        insertIngredient(db, friedRiceId, "Mixed Vegetables", 1, "CUP");
        insertIngredient(db, friedRiceId, "Eggs",             2, "PIECE");
        insertIngredient(db, friedRiceId, "Soy Sauce",        2, "TABLESPOON");
        insertRecipeTag(db, friedRiceId, getTagId(db, "Quick Meal"));
        insertRecipeTag(db, friedRiceId, getTagId(db, "Vegetarian"));

        long soupId = insertRecipe(db,
                "Creamy Tomato Soup",
                "Roast tomatoes, onion, and garlic until soft and slightly charred. Blend until smooth, transfer to a pot, and simmer for 8-10 minutes with salt and pepper. Stir in cream at the end on low heat and cook for 1 minute without boiling.",
                25, 4, 0);
        insertIngredient(db, soupId, "Tomatoes",      6,   "PIECE");
        insertIngredient(db, soupId, "Onion",         1,   "PIECE");
        insertIngredient(db, soupId, "Garlic Cloves", 2,   "CLOVE");
        insertIngredient(db, soupId, "Cream",         0.5, "CUP");
        insertRecipeTag(db, soupId, getTagId(db, "Soup"));
        insertRecipeTag(db, soupId, getTagId(db, "Vegetarian"));

        long pancakesId = insertRecipe(db,
                "Pancakes",
                "Whisk dry ingredients in one bowl and wet ingredients in another, then combine until just mixed. Heat a non-stick pan and lightly grease it. Pour small batter rounds, cook until bubbles form, flip, and cook the second side until golden.",
                15, 2, 1);
        insertIngredient(db, pancakesId, "Flour",         1, "CUP");
        insertIngredient(db, pancakesId, "Egg",           1, "PIECE");
        insertIngredient(db, pancakesId, "Milk",          1, "CUP");
        insertIngredient(db, pancakesId, "Sugar",         1, "TABLESPOON");
        insertIngredient(db, pancakesId, "Baking Powder", 1, "TEASPOON");
        insertRecipeTag(db, pancakesId, getTagId(db, "Breakfast"));
        insertRecipeTag(db, pancakesId, getTagId(db, "Quick Meal"));
    }
    private long insertRecipe(SQLiteDatabase db, String name, String instructions,
                              int cookingTime, int servings, int isFavorite) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME,         name);
        values.put(COLUMN_INSTRUCTIONS, instructions);
        values.put(COLUMN_COOKING_TIME, cookingTime);
        values.put(COLUMN_SERVINGS,     servings);
        values.put(COLUMN_IS_FAVORITE,  isFavorite);
        return db.insert(TABLE_RECIPES, null, values);
    }

    private void insertIngredient(SQLiteDatabase db, long recipeId,
                                  String name, double quantity, String unit) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_RECIPE_ID, recipeId);
        values.put(COLUMN_NAME,      name);
        values.put(COLUMN_QUANTITY,  quantity);
        values.put(COLUMN_UNIT,      unit);
        db.insert(TABLE_INGREDIENTS, null, values);
    }

    private void insertTag(SQLiteDatabase db, String name) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        db.insert(TABLE_TAGS, null, values);
    }

    private void insertRecipeTag(SQLiteDatabase db, long recipeId, long tagId) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_RECIPE_ID, recipeId);
        values.put(COLUMN_TAG_ID,    tagId);
        db.insert(TABLE_RECIPE_TAGS, null, values);
    }

    long getTagId(SQLiteDatabase db, String name) {
        android.database.Cursor cursor = db.query(
                TABLE_TAGS,
                new String[]{COLUMN_ID},
                COLUMN_NAME + "=?",
                new String[]{name},
                null, null, null
        );
        long id = -1;
        if (cursor.moveToFirst()) {
            id = cursor.getLong(0);
        }
        cursor.close();
        return id;
    }
}

