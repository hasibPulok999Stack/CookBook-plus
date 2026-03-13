# Architecture Overview

This is a high-level overview of the system architecture for CookBook+.

![System Architecture](./Arch.jpeg)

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

* Contains the entry point (`CookBookApplication.java`) and the services (`Services.java` which switches between a stub persistence and a fully fledged database).
* `CookBookApplication` creates and exposes a single `RecipeServices` instance using `Services.getRecipeDataAccess(...)`.
* Responsible for wiring dependencies and launching the application.
* Does not contain business logic.

#### 2. Presentation

* UI layer.
* Includes:

  * `MainActivity` (main screen with recipe list)
  * `RecipeDetailActivity` (recipe details and edit)
  * `AddRecipeActivity` (creates new recipes)
  * `RecipeController` (coordinates UI + business layer)
  * `AddRecipeController` (handles user input for adding recipes)
  * `RecipeViewModel` (holds UI data via LiveData)

* Handling user interaction
* Delegating work to the Business layer
* Rendering results

#### 3. Business

* Core business layer.
* Includes:

  * `RecipeServices` (business use cases)
  * `RecipeValidator` (input validation)

* Responsible for:
  * Enforcing business rules
  * Coordinating models
  * Running validation before persistence
  * Applying filters
  * Throwing domain-specific exceptions
  * Communicating with repositories via interfaces

#### 4. Models

* Data layer.
* Includes:

  * `Recipe`

* Responsible for:
  * Representing the data structure of recipes (id, name, ingredients, instructions, cook time, servings, favorite)
  * Providing getters/setters and copy constructors for safe data transfer

#### 5. Persistence

* Data access layer.
* Includes:

  * `RecipeDataAccess` (interface)
  * `SQLiteRecipePersistence` (real DB implementation)
  * `StubPersistence` (in-memory implementation for tests)
  * `DatabaseHelper` (SQLite schema + helper)

* Responsible for:
  * Saving and retrieving recipes from the data store
  * Providing a clean interface for business logic to consume
  * Hiding storage details (SQL, in-memory lists, etc.)

## Dependency Direction

High-level dependency flow:

```cmd
Presentation
    ↓
Business
    ↓
Persistence (via interfaces)
```

Models are shared across layers for data transfer
