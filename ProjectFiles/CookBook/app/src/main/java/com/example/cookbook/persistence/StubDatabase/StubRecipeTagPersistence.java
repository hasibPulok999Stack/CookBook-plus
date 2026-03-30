package com.example.cookbook.persistence.StubDatabase;

import java.util.ArrayList;
import java.util.List;

import com.example.cookbook.exceptions.DataAccessException;
import com.example.cookbook.exceptions.RecipeTagNotFoundException;
import com.example.cookbook.models.RecipeTag;
import com.example.cookbook.persistence.constants.PersistenceExceptionStrings;
import com.example.cookbook.persistence.interfaces.RecipeTagDataAccess;

public class StubRecipeTagPersistence implements RecipeTagDataAccess {

    private final List<RecipeTag> tags;
    private int nextId;

    public StubRecipeTagPersistence() {
        this.tags = new ArrayList<>();
        this.nextId = 1;
        this.initializeTags();
    }
    @Override
    public List<RecipeTag> getAllTags() {
        return new ArrayList<>(tags);
    }

    @Override
    public RecipeTag addTag(RecipeTag newTag) {
        if (newTag == null) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.NULL_TAG);
        }

        try {
            // Business Rule: Check for ID and Name duplicates
            if (containsId(newTag.getTagId())) {
                throw new IllegalArgumentException(PersistenceExceptionStrings.INVALID_TAG_ID);
            }
            if (containsName(newTag.getTagName())) {
                throw new IllegalArgumentException(PersistenceExceptionStrings.DUPLICATE_TAG_NAME);
            }

            RecipeTag tagToStore = new RecipeTag(nextId++, newTag.getTagName());
            tags.add(tagToStore);
            return tagToStore;
        } catch (IllegalArgumentException e) {
            throw e; // Pass through validation issues
        } catch (Exception e) {
            // Catch-all for unexpected memory/collection issues
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        }
    }

    @Override
    public RecipeTag deleteTag(RecipeTag targetTag) {
        if (targetTag == null) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.NULL_TAG);
        }
        if (targetTag.getTagId() <= 0) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.INVALID_TAG_ID);
        }

        try {
            for (int i = 0; i < tags.size(); i++) {
                if (tags.get(i).getTagId() == targetTag.getTagId()) {
                    return tags.remove(i);
                }
            }
            throw new RecipeTagNotFoundException(PersistenceExceptionStrings.TAG_NOT_FOUND);
        } catch (RecipeTagNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        }
    }

    @Override
    public RecipeTag getTagById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.INVALID_TAG_ID);
        }

        try {
            for (RecipeTag tag : tags) {
                if (tag.getTagId() == id) {
                    return tag;
                }
            }
            throw new RecipeTagNotFoundException(PersistenceExceptionStrings.TAG_NOT_FOUND);
        } catch (RecipeTagNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        }
    }

    @Override
    public RecipeTag getTagByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.NULL_TAG);
        }

        try {
            for (RecipeTag tag : tags) {
                if (tag.getTagName().equalsIgnoreCase(name)) {
                    return tag;
                }
            }
            throw new RecipeTagNotFoundException(PersistenceExceptionStrings.TAG_NOT_FOUND);
        } catch (RecipeTagNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new DataAccessException(PersistenceExceptionStrings.DATABASE_ERROR);
        }
    }

    private boolean containsId(int id) {
        for (RecipeTag tag : tags) {
            if (tag.getTagId() == id) {
                return true;
            }
        }
        return false;
    }

    private boolean containsName(String name) {
        for (RecipeTag tag : tags) {
            if (tag.getTagName().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }
    private void initializeTags() {
        addTag(new RecipeTag(0, "Dinner"));
        addTag(new RecipeTag(0, "Quick Meal"));
        addTag(new RecipeTag(0, "Vegetarian"));
        addTag(new RecipeTag(0, "Breakfast"));
        addTag(new RecipeTag(0, "Soup"));
    }
}

