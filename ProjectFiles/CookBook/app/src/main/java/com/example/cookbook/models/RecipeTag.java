package com.example.cookbook.models;

public class RecipeTag {
    private final int tagId;
    private final String tagName;

    public RecipeTag(int tagId, String tagName){
        this.tagId = tagId;
        this.tagName = tagName;
    }

    public int getTagId() {
        return this.tagId;
    }

    public String getTagName() {
        return this.tagName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RecipeTag)) {
            return false;
        }
        RecipeTag that = (RecipeTag) o;
        return this.tagId == that.tagId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(tagId);
    }
}

