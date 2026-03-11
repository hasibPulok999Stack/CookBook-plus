package com.example.cookbook.application;

import android.content.Context;
import com.example.cookbook.persistence.RealDB.DatabaseHelper;
import com.example.cookbook.persistence.RealDB.SQLiteRecipePersistence;
import com.example.cookbook.persistence.StubDatabase.StubPersistence;
import com.example.cookbook.persistence.interfaces.RecipeDataAccess;

public class Services {
    private static DatabaseHelper dbHelper;
    private static SQLiteRecipePersistence sqlitePersistence;
    private Services() {
        // Factory class
    }

    /**
     * Switching between Stub and SQLite persistence is one line
     * @param context The Android Context used to initialize the SQLite database helper.
     * @return a RecipeDataAccess implementation
     */
    public static RecipeDataAccess getRecipeDataAccess(Context context) {

        // For SQLite persistence
        if (dbHelper == null) {
            dbHelper = new DatabaseHelper(context);
        }
        if (sqlitePersistence == null) {
            sqlitePersistence = new SQLiteRecipePersistence(dbHelper);
        }
        return sqlitePersistence;
        // To switch to Stub persistence (for testing locally)
        // return new StubPersistence();
    }
}
