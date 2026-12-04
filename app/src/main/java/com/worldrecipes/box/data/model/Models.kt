package com.worldrecipes.box.data.model

enum class Difficulty { EASY, MEDIUM, HARD }

data class Country(
    val id: String,
    val name: String,
    val flag: String,
    val bannerUrl: String,
    /** TheMealDB area name, or null if not available (we use local seed data then). */
    val mealDbArea: String? = null
)

data class FoodCategory(
    val id: String,
    val name: String,
    val icon: String
)

data class Recipe(
    val id: String,
    val countryId: String,
    val categoryId: String,
    val name: String,
    val imageUrl: String,            // REAL photo (Unsplash seed or TheMealDB live)
    val ingredients: List<String>,
    val procedure: List<String>,
    val cookingTimeMinutes: Int,
    val difficulty: Difficulty,
    val tips: List<String>,
    val makeHealthy: String,         // "How to Make It Healthy" section
    val calories: Int,
    /** When set, full details (ingredients/steps/photo) are fetched live from TheMealDB. */
    val mealDbId: String? = null
)
