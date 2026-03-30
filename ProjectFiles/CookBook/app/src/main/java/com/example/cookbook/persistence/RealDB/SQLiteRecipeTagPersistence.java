package com.example.cookbook.persistence.RealDB;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.cookbook.exceptions.DataAccessException;
import com.example.cookbook.exceptions.RecipeTagNotFoundException;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.persistence.constants.PersistenceExceptionStrings;
import com.example.cookbook.persistence.interfaces.RecipeTagDataAccess;

import java.util.ArrayList;
import java.util.List;

public class SQLiteRecipeTagPersistence implements RecipeTagDataAccess {

    private final DatabaseHelper dbHelper;

    public SQLiteRecipeTagPersistence(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    @Override
    public List<RecipeTag> getAllTags() {
        List<RecipeTag> tags = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Using try-with-resources ensures the cursor closes even if tags.add() fails
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_TAGS,
                null, null, null, null, null, null
        )) {
            if (cursor.moveToFirst()) {
                do {
                    tags.add(cursorToTag(cursor));
                } while (cursor.moveToNext());
            }
            return tags;
        } catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        }
    }

    @Override
    public RecipeTag addTag(RecipeTag tag) {
        if (tag == null) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.NULL_TAG);
        }

        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COLUMN_NAME, tag.getTagName());

            long newId = db.insert(DatabaseHelper.TABLE_TAGS, null, values);

            if (newId == -1) {
                // UNIQUE constraint violation or general failure
                throw new IllegalArgumentException(PersistenceExceptionStrings.DUPLICATE_TAG_NAME);
            }

            return new RecipeTag((int) newId, tag.getTagName());
        } catch (IllegalArgumentException e) {
            throw e; // Pass through our intentional "Duplicate" or "Null" errors
        } catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        }
    }

    @Override
    public RecipeTag deleteTag(RecipeTag tag) {
        if (tag == null) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.NULL_TAG);
        }
        if (tag.getTagId() <= 0) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.INVALID_TAG_ID);
        }

        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            int rowsDeleted = db.delete(
                    DatabaseHelper.TABLE_TAGS,
                    DatabaseHelper.COLUMN_ID + "=?",
                    new String[]{String.valueOf(tag.getTagId())}
            );

            if (rowsDeleted == 0) {
                throw new RecipeTagNotFoundException(PersistenceExceptionStrings.TAG_NOT_FOUND);
            }
            return tag;
        } catch (RecipeTagNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        }
    }

    @Override
    public RecipeTag getTagById(int id) {
        if (id <= 0) throw new IllegalArgumentException(PersistenceExceptionStrings.INVALID_TAG_ID);

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(DatabaseHelper.TABLE_TAGS, null,
                DatabaseHelper.COLUMN_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null)) {

            if (cursor.moveToFirst()) {
                return cursorToTag(cursor);
            }
            throw new RecipeTagNotFoundException(PersistenceExceptionStrings.TAG_NOT_FOUND + " ID: " + id);
        }
    }

    @Override
    public RecipeTag getTagByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.NULL_TAG);
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        // Using try-with-resources for the cursor here as well!
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_TAGS,
                null,
                "LOWER(" + DatabaseHelper.COLUMN_NAME + ") = LOWER(?)",
                new String[]{name},
                null, null, null
        )) {

            if (cursor.moveToFirst()) {
                return cursorToTag(cursor);
            }
            throw new RecipeTagNotFoundException(PersistenceExceptionStrings.TAG_NOT_FOUND);
        } catch (RecipeTagNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        }
    }


    private RecipeTag cursorToTag(Cursor cursor) {
        int    id   = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME));
        return new RecipeTag(id, name);
    }
}
