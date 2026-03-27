package com.example.cookbook.persistence.interfaces;

import com.example.cookbook.models.RecipeTag;
import java.util.List;

/**
 * Interface for accessing recipe tag data from a data source.
 * Defines the operations that can be performed on recipe tags.
 */
public interface RecipeTagDataAccess {

    // Retrieves all tags from the data source.
    List<RecipeTag> getAllTags();

    // Adds a new tag to the data source and returns the added tag.
    RecipeTag addTag(RecipeTag newTag);

    // Deletes the specified tag from the data source and returns the deleted tag.
    RecipeTag deleteTag(RecipeTag targetTag);

    // Retrieves a tag by its unique identifier.
    // Throws RecipeTagNotFoundException if no tag with the given id exists.
    RecipeTag getTagById(int tagId);

    // Retrieves a tag by its name (case-insensitive)
    // Throws RecipeTagNotFoundException if not tag with the given name exists
    RecipeTag getTagByName(String tagName);
}
