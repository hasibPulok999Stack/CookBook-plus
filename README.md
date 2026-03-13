# CookBook+

A virtual cookbook app that helps users store, manage, and discover recipes. CookBook+ enables users to add, view, edit, and delete recipes, with plans for advanced features like ingredient tracking, recipe tagging, and personalized recommendations.

**Course:** COMP 3350 (Software Engineering I)  
**Term:** Winter 2026  
**Team:** Yash Nanda, Igor Beznosov, Hasib Pulok, Binal Chhodavadiya

---

## Documentation

For more detailed information about the project, please refer to:

- [Vision Statement](Docs/vision-statements.md) - Project vision and long-term goals
- [Feature Documentation](Docs/Feature-document.md) - Complete feature list and development roadmap
- [Work Agreement](Docs/work-agreement.pdf) - Team responsibilities and commitments
- [Architecture Document](Docs/architecture-document.md) - System architecture and design decisions
- [Coding standards](https://google.github.io/styleguide/javaguide.html) - Java coding style guide used for this project

---

## Iteration 2 Status

### Completed Features

#### Iteration 1 moved Features implemented in Iteration 2

In Iteration 2, we successfully implemented the UI aspects of these features in CookBook+ left over from Iteration 1:

- **Add Recipe** - Create and save recipes with basic details (name, ingredients, instructions)\
    This has been coded but not yet added to the UI, so it is not yet accessible to users.
- **Delete Recipe** - Remove recipes from the collection\
    This has been coded but not yet added to the UI, so it is not yet accessible to users.

#### New Iteration 2 Features

In iteration 2, we also implemented the following new feature:

- **Search Recipe by Name** - Users can search for recipes using their names\
    This feature is fully implemented and accessible in the UI.

- **Favorite Recipes** - Users can mark recipes as favorites for easy access\
    This feature is fully implemented and accessible in the UI.

#### Partially Completed Features moved to Iteration 3

- **Edit Recipe** - Modify existing recipes\
    The UI for editing recipes is yet to be implemented and this is getting moved to Iteration 3.

### Known Bugs

- **Delete Recipe** - Deleting a recipe does not remove it from the favorites list.

### Project Structure

The app is built with Android and follows this architecture pattern:

```cmd
ProjectFiles/CookBook/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/cookbook/
│   │   │   │   ├── application/     - Application logic
│   │   │   │   ├── business/        - Business logic (Handler, Validator)
│   │   │   │   ├── exceptions/      - Custom exceptions
│   │   │   │   ├── models/          - Data models (Recipe)
│   │   │   │   ├── persistence/     - Data access layer
│   │   │   │   └── presentation/    - UI Activities
│   │   │   └── res/                 - UI resources
│   │   ├── test/                    - Unit tests
│   │   └── androidTest/             - Instrumented tests
│   └── build.gradle.kts             - Build configuration
└── gradle/
```

### Testing strategies

**Location:** `src/test/java`

- **Unit Tests** - JUnit 4 tests for business logic using fake repositories

### Technology Stack

- **Language:** Java
- **Build Tool:** Gradle
- **Platform:** Android

---

## Iteration 3 Plans

### Planned Features

- **Edit Recipe** - Modify existing recipes (UI implementation)
- **Sort Recipes** - Implement sorting recipes by name, date added, cooking time, etc.
- **User Accounts** - Create accounts and manage personal recipe collections
- **Recipe Tags** - Organize recipes with categories (vegan, chicken, lunch, etc.)
- **Track User Ingredients** - Maintain a list of ingredients users have on hand
- **Filter Recipes by Tags** - Allow users to filter recipes based on tags
- **Search Recipe by Available Ingredients** - Let users find recipes they can make with their current ingredients

---

## Getting Started

### Prerequisites

- Android Studio (Medium Phone API 34)
- Java Development Kit (JDK 17)
- Gradle (included with Android Studio)

### Building the Project

If you are using Android Studio, open the `CookBook` folder as a project and let it sync the Gradle files.

---
