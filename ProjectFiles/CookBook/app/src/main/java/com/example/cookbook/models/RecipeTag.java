package com.example.cookbook.models;

public class RecipeTag {
    private final int tagId;
    private final String name;

    public RecipeTag(int tagId, String name){
        this.tagId = tagId;
        this.name = name;
    }

    public int getId() {
        return this.tagId;
    }

    public String getName() {
        return this.name;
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

