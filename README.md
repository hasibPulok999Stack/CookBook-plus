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

---

## Iteration 1 Status

### Completed Features

In Iteration 1, we successfully implemented the core functionality of CookBook+:

- **Add Recipe** - Create and save recipes with basic details (name, ingredients, instructions)
- **View Recipe** - Display the full details of saved recipes
- **Edit Recipe** - Modify existing recipe information
- **Delete Recipe** - Remove recipes from the collection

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
│   │   │   │   ├── models/          - Data models (Recipe)
│   │   │   │   ├── persistence/     - Data access layer
│   │   │   │   └── presentation/    - UI Activities
│   │   │   └── res/                 - UI resources
│   │   ├── test/                    - Unit tests
│   │   └── androidTest/             - Instrumented tests
│   └── build.gradle.kts             - Build configuration
└── gradle/
```

### Technology Stack

- **Language:** Java
- **Build Tool:** Gradle
- **Platform:** Android

---

## Iteration 2 Plans

### Planned Features

- **Search Recipe by Name** - Allow users to search recipes by name
- **User Accounts** - Create accounts and manage personal recipe collections
- **Recipe Tags** - Organize recipes with categories (vegan, chicken, lunch, etc.)

### Known Issues & Improvements

Improvements identified for future iterations:

- Refactor task ID system from counter-based to unique identifiers for better efficiency

---

## Getting Started

### Prerequisites

- Android Studio
- Java Development Kit (JDK)
- Gradle (included with Android Studio)

### Building the Project

```bash
cd ProjectFiles/CookBook
./gradlew build
```

### Running Tests

```bash
./gradlew test                    # Unit tests
./gradlew connectedAndroidTest    # Instrumented tests
```

---
