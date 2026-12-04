# World Recipes Box 🌍🍲

An international recipe discovery app built with **Kotlin + Jetpack Compose (Material 3)**,
**MVVM** architecture, and the **Warm Organic** UI/UX theme (solid colors, no gradients,
real food photography).

## Features
- **Home** — country chips, filter bar (Difficulty / Time / Party / BBQ / Breakfast…),
  info banner "View All", **Random Dishes** (real photos from TheMealDB live API).
- **Country** — categories as left-to-right scrollable rows (Breakfast, Lunch, Dinner,
  Healthy, Fast Food, Sweets, Ice Cream, Lazy Foods, Street Foods, BBQ, Beverages, Traditional),
  each row a horizontal list of dishes (**≥10 dishes per category per country** guaranteed).
  Plus a **"Live — real photos"** section powered by TheMealDB for supported countries.
- **Categories** (bottom tab) — grid of all categories with dish counts.
- **Recipe Detail** — REAL food photo, ingredients, step-by-step procedure, cooking time,
  difficulty, **Tips & Tricks**, and a **"How to Make It Healthy"** section. Save + Share.
- **Saved** (bottom tab) — bookmarked recipes, **persisted with Room DB** (survives restarts).
- **Profile** (bottom tab) — **Theme section** (Light/Dark + Terracotta/Sage/Olive swatches),
  English/Urdu language toggle.

## Real photos & data
- Dish photos are loaded from the internet with **Coil** (`AsyncImage`).
- The catalog is auto-generated (13 countries × 12 categories × 10 dishes = 1560 seed recipes)
  using real Unsplash photos.
- For the 9 countries TheMealDB supports (Indian, Italian, Japanese, Chinese, Mexican, French,
  Spanish, Thai, Turkish), the app fetches **live real photos + real ingredients/steps** from
  the free [TheMealDB](https://www.themealdb.com/api.php) API (Home Random, Country Live section,
  and Recipe Detail full lookup). Requires internet; falls back to seed data automatically.

## Tech stack
- Kotlin 1.9.24 · Jetpack Compose 1.6.8 · Material 3
- **Room 2.6.1** — Saved recipes persistence
- **Retrofit 2.11 + Gson** — TheMealDB live API
- **Coil** — image loading · **Navigation Compose** — screens
- **MVVM** — `HomeViewModel` + Composables with `LaunchedEffect` for live data

## How to run
1. Extract the zip. **Important:** open the folder that directly contains
   `settings.gradle`, `build.gradle`, `gradlew` and `app/`.
   Windows often extracts to `Android-Assistant--main\Android-Assistant--main\`,
   so open the **inner** folder, not the outer one.
2. Android Studio → **File → Open** → select that folder → **Trust Project**.
3. Wait for **Gradle sync** to finish (uses the included Gradle 8.9 wrapper; internet needed).
4. Pick the **app** run configuration → ▶️ Run on an emulator or device.

## Project structure
```
app/src/main/java/com/worldrecipes/box/
 ├─ WorldRecipesApp.kt              (Application: inits Room + repository)
 ├─ MainActivity.kt
 ├─ data/
 │   ├─ model/Models.kt
 │   ├─ SampleData.kt               (countries, categories, auto-generated catalog)
 │   ├─ RecipeRepository.kt         (single source: catalog + TheMealDB + Room Saved)
 │   ├─ remote/                     (MealDbApi, MealDbModels, MealMapper)
 │   └─ local/AppDatabase.kt        (Room: SavedRecipeEntity + DAO)
 ├─ viewmodel/SettingsViewModel.kt, HomeViewModel.kt
 ├─ ui/
 │   ├─ theme/Theme.kt
 │   ├─ components/Components.kt
 │   ├─ navigation/AppNavigation.kt
 │   └─ screens/  (Home, Country, Categories, RecipeDetail, Saved, Profile)
mockups/                         (UI/UX screenshots, real-food photos)
UI_UX_DESIGN_WARM_ORGANIC.md     (full design spec)
```
