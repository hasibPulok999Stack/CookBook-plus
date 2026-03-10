package com.example.cookbook.persistence.SQLdb;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Information
    private static final String DATABASE_NAME = "cookbook.db";

    // Table name
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_RECIPES = "recipes";

    // Column names
    private static final String COLUMN_ID = "id";
    private static final String  COLUMN_NAME = "name";
    private static final String COLUMN_INGREDIENTS = "ingredients";
    private static final String COLUMN_INSTRUCTIONS = "instructions";
    private static final String COLUMN_COOKING_TIME = "cooking_time";
    private static final String COLUMN_SERVINGS = "servings";
    private static final String COLUMN_IS_FAVORITE = "is_favorite";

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
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_RECIPES);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop old table
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECEIPTS);

        // Recreate database
        onCreate(db);
    }
}
