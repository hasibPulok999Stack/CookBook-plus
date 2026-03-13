package com.example.cookbook.persistence.RealDB;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Information
    public static final String DATABASE_NAME = "cookbook.db";

    // Table name
    public static final int DATABASE_VERSION = 1;
    public static final String TABLE_RECIPES = "recipes";

    // Column names
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_INGREDIENTS = "ingredients";
    public static final String COLUMN_INSTRUCTIONS = "instructions";
    public static final String COLUMN_COOKING_TIME = "cooking_time";
    public static final String COLUMN_SERVINGS = "servings";
    public static final String COLUMN_IS_FAVORITE = "is_favorite";

    // SQL to create table
    private static final String CREATE_TABLE_RECIPES =
            "CREATE TABLE " + TABLE_RECIPES + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NAME + " TEXT NOT NULL, " +
                    COLUMN_INGREDIENTS + " TEXT, " +
                    COLUMN_INSTRUCTIONS + " TEXT, " +
                    COLUMN_COOKING_TIME + " INTEGER, " +
                    COLUMN_SERVINGS + " INTEGER, " +
                    COLUMN_IS_FAVORITE + " INTEGER" +
                    ");";

    public DatabaseHelper(Context context) {
        this(context, DATABASE_NAME);
    }

    public DatabaseHelper(Context context, String name) {
        super(context, name, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_RECIPES);
        insertDefaultRecipes(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop old table
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECIPES);

        // Recreate database
        onCreate(db);
    }

    private void insertDefaultRecipes(SQLiteDatabase db) {

        insertRecipe(db,
                "Spaghetti Bolognese",
                "400g Spaghetti,500g Ground Beef,700ml Tomato Sauce,1 Onion",
                "Boil salted water and cook spaghetti until al dente. In a separate pan, saute onion in oil, add beef and cook until browned. Pour tomato sauce, season, and simmer for 10-12 minutes. Drain pasta, mix with sauce, and rest for 1 minute before serving.",
                30,
                4,
                0);

        insertRecipe(db,
                "Chicken Curry",
                "500g Chicken,2 tbsp Curry Powder,400ml Coconut Milk",
                "Heat oil in a deep pan, cook chicken pieces until lightly golden, then add curry powder and stir for 30 seconds. Add coconut milk with a splash of water and simmer on low heat for 15-20 minutes.",
                40,
                4,
                1);

        insertRecipe(db,
                "Vegetable Fried Rice",
                "3 cups Cooked Rice,1 cup Mixed Vegetables,2 Eggs,2 tbsp Soy Sauce",
                "Heat a wok with oil, scramble eggs, and set them aside. Stir-fry vegetables for 3-4 minutes over high heat, then add rice and break up clumps.",
                20,
                3,
                0);

        insertRecipe(db,
                "Creamy Tomato Soup",
                "6 Tomatoes,1 Onion,2 Garlic Cloves,1/2 cup Cream",
                "Roast tomatoes, onion, and garlic until soft and slightly charred. Blend until smooth, transfer to a pot, and simmer for 8-10 minutes.",
                25,
                4,
                0);

        insertRecipe(db,
                "Pancakes",
                "1 cup Flour,1 Egg,1 cup Milk,1 tbsp Sugar,1 tsp Baking Powder",
                "Whisk dry ingredients in one bowl and wet ingredients in another, then combine until just mixed.",
                15,
                2,
                1);
    }

    private void insertRecipe(SQLiteDatabase db, String name, String ingredients, String instructions, int cookingTime, int servings, int isFavorite) {
        ContentValues values = new ContentValues();

        values.put(COLUMN_NAME, name);
        values.put(COLUMN_INGREDIENTS, ingredients);
        values.put(COLUMN_INSTRUCTIONS, instructions);
        values.put(COLUMN_COOKING_TIME, cookingTime);
        values.put(COLUMN_SERVINGS, servings);
        values.put(COLUMN_IS_FAVORITE, isFavorite);

        db.insert(TABLE_RECIPES, null, values);
    }
}
