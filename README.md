# CookBook+

A virtual cookbook app that helps users store, manage, and discover recipes. CookBook+ enables users to add, view, edit, and delete recipes, with plans for advanced features like ingredient tracking, recipe tagging, and personalized recommendations.

**Course:** COMP 3350 (Software Engineering I)  
**Term:** Winter 2026  
**Team:** Binal Chhodavadiya, Hasib Pulok, Igor Beznosov, Yash Nanda

---

## Documentation

For more detailed information about the project, please refer to:

- [Vision Statement](Docs/vision-statements.md) - Project vision and long-term goals
- [Feature Documentation](Docs/Feature-document.md) - Complete feature list and development roadmap
- [Work Agreement](Docs/work-agreement.pdf) - Team responsibilities and commitments
- [Architecture Document](Docs/architecture-document.md) - System architecture and design decisions
- [Retrospective](Docs/RETROSPECTIVE.md) - Team retrospective across all three iterations
- [Coding standards](https://google.github.io/styleguide/javaguide.html) - Java coding style guide used for this project

---

## Iteration 3 Status

### Completed Features

#### Iteration 2 Feature Carried Over

- **Edit Recipe** - Modify existing recipes\
    Fully implemented and accessible in the UI via the Add/Edit Recipe screen.

#### New Iteration 3 Features

- **Recipe Tags** - Organize recipes with categories (e.g. Dinner, Quick Meal, Vegetarian)\
    Fully implemented. Users can create, assign, and delete tags. Deleting a tag automatically removes it from all associated recipes.

- **Filter Recipes by Tags** - Filter the recipe list by one or more tags using AND logic\
    Fully implemented and accessible in the UI. Works in combination with search and favorites.

#### Other Iteration 3 Improvements

- **SQLite Persistence** - Replaced the in-memory stub with a real SQLite database\
    All recipe and tag data is now persisted across sessions using Android's SQLiteOpenHelper.

- **Architecture Refactor** - Business layer restructured into services, use cases, validators, and a facade (RecipeManager)\
    Improves separation of concerns and makes the codebase easier to test and extend.

- **Integration Tests** - Added integration tests covering the full business layer wired to the in-memory StubDB\
    Tests cover recipe CRUD, tag lifecycle, favorites, search, and the CreateRecipe/GetFilteredRecipes use cases end-to-end without mocks.

### Features Not Completed — Moved to Future

- **Sort Recipes** - Sorting recipes by name, date added, cooking time, etc.
- **User Accounts** - Creating accounts and managing personal recipe collections
- **Track User Ingredients** - Maintaining a list of ingredients users have on hand
- **Search Recipe by Available Ingredients** - Finding recipes based on available ingredients

### Project Structure

The app is built with Android and follows a layered architecture:

```cmd
ProjectFiles/CookBook/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/cookbook/
│   │   │   │   ├── application/          - Composition root (Services.java)
│   │   │   │   ├── business/
│   │   │   │   │   ├── services/         - Core business services
│   │   │   │   │   ├── usecases/         - Multi-step orchestration use cases
│   │   │   │   │   ├── validation/       - Business rule validators
│   │   │   │   │   └── constants/        - Business rules and exception strings
│   │   │   │   ├── DataTransferObject/   - DTOs bridging UI and domain
│   │   │   │   ├── exceptions/           - Custom exception hierarchy
│   │   │   │   ├── models/               - Immutable domain models
│   │   │   │   ├── persistence/
│   │   │   │   │   ├── interfaces/       - Data access interfaces
│   │   │   │   │   ├── StubDB/           - In-memory stub (testing/demo)
│   │   │   │   │   └── RealDB/           - SQLite implementation
│   │   │   │   └── presentation/         - Activities, Controllers, ViewModels
│   │   │   └── res/                      - UI resources
│   │   ├── test/                         - Unit and integration tests
│   │   └── androidTest/                  - Instrumented UI tests
│   └── build.gradle.kts                  - Build configuration
└── gradle/
```

### Testing Strategies

**Location:** `src/test/java`

- **Unit Tests** - JUnit 4 tests for each service, use case, and validator in isolation using Mockito mocks
- **Integration Tests** - JUnit 4 tests wiring real services to the in-memory StubDB with no mocks, verifying that layers interact correctly end-to-end

### Technology Stack

- **Language:** Java
- **Build Tool:** Gradle
- **Platform:** Android

---

## Getting Started

### Prerequisites

- Android Studio (Medium Phone API 34)
- Java Development Kit (JDK 17)
- Gradle (included with Android Studio)

### Building the Project

If you are using Android Studio, open the `./ProjectFiles/CookBook` folder as a project and let it sync the Gradle files.

---
