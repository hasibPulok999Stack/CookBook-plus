# Architecture Overview

This is a high-level overview of the system architecture for CookBook+.

## Final Architecture

### Without Interaction

![Final Architecture Without Interaction](./FinalArchitectureWithoutInteraction.png)

### With Interaction

![Final Architecture With Interaction](./finalArchitectureWithInteraction.png)

## General Description

This application follows a layered architecture with clear separation of concerns between:

* **Application**
* **Presentation**
* **Business**
* **Models**
* **Persistence**

Each layer has a single responsibility and communicates only with the layer(s) directly beneath it.

### Layer Responsibilities

#### 1. Application

* Contains the composition root (`Services.java`), which wires the entire dependency graph and exposes factory methods for controllers and the manager.
* `Services.getRecipeManager(context)` builds the persistence layer, services, use cases, and `RecipeManager` in one place.
* Switching between the stub and SQLite persistence is done here by changing the implementation classes.
* Does not contain business logic.

#### 2. Presentation

* UI layer.
* Includes:

  * `MainActivity` (main screen with recipe list, search, and filter)
  * `RecipeDetailActivity` (view recipe details)
  * `AddOrEditRecipeActivity` (create or edit a recipe)
  * `ManageTagsActivity` (create and delete tags)
  * `RecipeController` (coordinates recipe list UI with business layer)
  * `AddOrEditRecipeController` (handles user input for adding/editing recipes)
  * `RecipeTagController` (handles tag management UI)
  * `RecipeViewModel` (holds UI state via LiveData)

* Responsible for:
  * Handling user interaction
  * Delegating work to the Business layer via controllers
  * Rendering results from the ViewModel

#### 3. Business

* Core business layer, split into services, use cases, validators, and a facade.
* Includes:

  * `RecipeManager` (facade — single entry point for the presentation layer)
  * `RecipeServices` (recipe CRUD and duplicate/capacity enforcement)
  * `RecipeTagServices` (tag lifecycle, cascade deletion, name-to-ID resolution)
  * `FavoriteServices` (toggle, mark, and remove favorites)
  * `SearchServices` (name-based search with favorites-only mode)
  * `FilterServices` (AND-logic tag filtering on a provided recipe list)
  * `CreateRecipeWithTagsUseCase` (orchestrates recipe creation with tag resolution)
  * `UpdateRecipeWithTagsUseCase` (orchestrates recipe updates preserving favorites)
  * `GetFilteredRecipesUseCase` (combines search and filter into one operation)
  * Validators: `RecipeValidator`, `IngredientValidator`, `RecipeTagValidator`, `SearchValidator`, `FilterValidator`, `FavoriteValidator`

* Responsible for:
  * Enforcing all business rules (capacity, duplicates, Quick Meal tag consistency, etc.)
  * Coordinating models across services
  * Running validation before persistence
  * Throwing domain-specific exceptions

#### 4. Models

* Immutable domain objects shared across layers.
* Includes:

  * `Recipe` (id, name, ingredients, instructions, cooking time, servings, tags, favorite)
  * `Ingredient` (name, quantity, unit)
  * `RecipeTag` (id, name)
  * `Unit` (enum: GRAM, MILLILITER, CUP, TABLESPOON, TEASPOON, PIECE, CLOVE)

* Responsible for:
  * Representing domain data with immutable fields and defensive copy constructors
  * Preventing unintended mutation across layers

#### 5. Persistence

* Data access layer with swappable implementations behind interfaces.
* Includes:

  * `RecipeDataAccess` (interface for recipe storage)
  * `RecipeTagDataAccess` (interface for tag storage)
  * `SQLiteRecipePersistence` (real SQLite implementation)
  * `SQLiteRecipeTagPersistence` (real SQLite implementation)
  * `StubRecipePersistence` (in-memory implementation with seeded data)
  * `StubRecipeTagPersistence` (in-memory implementation with seeded tags)
  * `DatabaseHelper` (SQLiteOpenHelper — schema definition and migrations)

* Responsible for:
  * Saving and retrieving recipes and tags from the data store
  * Providing a clean interface for the business layer to consume
  * Hiding storage details (SQL queries, in-memory lists, etc.)

## Dependency Direction

High-level dependency flow:

```
Presentation
    ↓
Business (RecipeManager → Services → Use Cases → Validators)
    ↓
Persistence (via interfaces)
```

Models are shared across all layers for data transfer.
