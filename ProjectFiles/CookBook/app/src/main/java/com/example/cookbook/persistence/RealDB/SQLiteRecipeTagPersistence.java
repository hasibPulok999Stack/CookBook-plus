package com.example.cookbook.persistence.RealDB;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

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

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_TAGS,
                null, null, null, null, null, null
        );

        if (cursor.moveToFirst()) {
            do {
                tags.add(cursorToTag(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return tags;
    }

    @Override
    public RecipeTag addTag(RecipeTag tag) {
        if (tag == null) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.NULL_TAG);
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_NAME, tag.getTagName());

        long newId = db.insert(DatabaseHelper.TABLE_TAGS, null, values);

        if (newId == -1) {
            // insert returns -1 when UNIQUE constraint on name is violated
            throw new IllegalArgumentException(PersistenceExceptionStrings.DUPLICATE_TAG_NAME);
        }

        return new RecipeTag((int) newId, tag.getTagName());
    }

    @Override
    public RecipeTag deleteTag(RecipeTag tag) {
        if (tag == null) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.NULL_TAG);
        }
        if (tag.getTagId() <= 0) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.INVALID_TAG_ID);
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // ON DELETE CASCADE in recipe_tags removes all recipe-tag links automatically
        int rowsDeleted = db.delete(
                DatabaseHelper.TABLE_TAGS,
                DatabaseHelper.COLUMN_ID + "=?",
                new String[]{String.valueOf(tag.getTagId())}
        );

        if (rowsDeleted == 0) {
            throw new RecipeTagNotFoundException(PersistenceExceptionStrings.TAG_NOT_FOUND);
        }
        return tag;
    }

    @Override
    public RecipeTag getTagById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.INVALID_TAG_ID);
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_TAGS,
                null,
                DatabaseHelper.COLUMN_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null
        );

        if (cursor.moveToFirst()) {
            RecipeTag tag = cursorToTag(cursor);
            cursor.close();
            return tag;
        }

        cursor.close();
        throw new RecipeTagNotFoundException(PersistenceExceptionStrings.TAG_NOT_FOUND);
    }

    @Override
    public RecipeTag getTagByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.NULL_TAG);
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_TAGS,
                null,
                "LOWER(" + DatabaseHelper.COLUMN_NAME + ") = LOWER(?)",
                new String[]{name},
                null, null, null
        );

        if (cursor.moveToFirst()) {
            RecipeTag tag = cursorToTag(cursor);
            cursor.close();
            return tag;
        }

        cursor.close();
        throw new RecipeTagNotFoundException(PersistenceExceptionStrings.TAG_NOT_FOUND);
    }


    private RecipeTag cursorToTag(Cursor cursor) {
        int    id   = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NAME));
        return new RecipeTag(id, name);
    }
}
