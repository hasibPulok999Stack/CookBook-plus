package com.example.cookbook.persistence.StubDatabase;

import java.util.ArrayList;
import java.util.List;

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
        if (containsId(newTag.getTagId())) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.INVALID_TAG_ID);
        }
        if (containsName(newTag.getTagName())) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.DUPLICATE_TAG_NAME);
        }

        RecipeTag tagToStore = new RecipeTag(nextId++, newTag.getTagName());
        tags.add(tagToStore);
        return tagToStore;
    }

    @Override
    public RecipeTag deleteTag(RecipeTag targetTag) {
        if (targetTag == null) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.NULL_TAG);
        }
        if (targetTag.getTagId() <= 0) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.INVALID_TAG_ID);
        }

        for (int i = 0; i < tags.size(); i++) {
            if (tags.get(i).getTagId() == targetTag.getTagId()) {
                return tags.remove(i);
            }
        }
        throw new RecipeTagNotFoundException(PersistenceExceptionStrings.TAG_NOT_FOUND);
    }

    @Override
    public RecipeTag getTagById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.INVALID_TAG_ID);
        }

        for (RecipeTag tag : tags) {
            if (tag.getTagId() == id) {
                return tag;
            }
        }
        throw new RecipeTagNotFoundException(PersistenceExceptionStrings.TAG_NOT_FOUND);
    }

    @Override
    public RecipeTag getTagByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(PersistenceExceptionStrings.NULL_TAG);
        }
        for (RecipeTag tag : tags) {
            if (tag.getTagName().equals(name)) {
                return tag;
            }
        }
        throw new RecipeTagNotFoundException(PersistenceExceptionStrings.TAG_NOT_FOUND);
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

