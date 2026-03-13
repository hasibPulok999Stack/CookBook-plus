# Architecture Overview

This is a high-level overview of the system architecture for CookBook+.

![System Architecture](./Arch.jpeg)

## General Description

This application follows a layered architecture with clear separation of concerns between:

* **Presentation**
* **Business**
* **Models**
* **Persistence**

Each layer has a single responsibility and communicates only with the layer(s) directly beneath it.\
(We do not have an Application layer for iteration 1, but we will be adding it in iteration 2.)

### Layer Responsibilities

#### 1. Presentation

* UI layer.
* Includes:

  * `MainActivity`
  * `RecipeDetailActivity`

* Handling user interaction
* Delegating work to the Logic layer
* Rendering results

#### 2. Business

* Core business layer.
* Includes:

  * `Handler`
  * `Validator`

* Responsible for:
  * Enforcing business rules
  * Coordinating models
  * Using validators
  * Applying filters
  * Throwing domain-specific exceptions
  * Communicating with repositories

#### 3. Models

* Data layer.
* Includes:

  * `Recipe`

* Responsible for:
* Representing the data structure of recipes
* Providing getters and setters for recipe properties

#### 4. Persistence

* Data access layer.
* Includes:

  * `RecipeDataAccess`
  * `StubPersistence`

* Responsible for:
* Saving and retrieving recipes from stub database.
* Providing an interface for data operations.

## Dependency Direction

High-level dependency flow:

```cmd
Presentation
    ↓
Logic
    ↓
Persistence (via interfaces)
```

Models are shared across layers for data transfer
