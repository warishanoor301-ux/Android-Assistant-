package com.worldrecipes.box.data.model

enum class Difficulty(val label: String) { EASY("Easy"), MEDIUM("Medium"), HARD("Hard") }

data class Country(
    val id: String,
    val name: String,
    /** ISO 3166 alpha-2 code, used to load the real flag image (flagcdn.com). */
    val iso: String,
    /** Wikipedia article of the country's signature dish (real photo on the country card). */
    val signatureWiki: String,
    val signatureDish: String,
    val cuisineWiki: String,
    val tagline: String
)

data class FoodCategory(
    val id: String,
    val name: String,
    val code: Char
)

data class Recipe(
    val id: String,
    val countryId: String,
    val name: String,
    val categories: Set<String>,
    val cookingTimeMinutes: Int,
    val difficulty: Difficulty,
    val calories: Int,
    val ingredients: List<String>,
    /** Wikipedia article title used to fetch a REAL photo + short description. */
    val wikiTitle: String
) {
    val primaryCategory: String get() = categories.firstOrNull() ?: "traditional"
}

/** Full detail shown on the recipe screen (real data when TheMealDB has the dish). */
data class RecipeDetail(
    val recipe: Recipe,
    val about: String?,
    val ingredients: List<String>,
    val steps: List<String>,
    val methodSource: String,
    val tips: List<String>,
    val healthy: List<String>
)

enum class MealSlot(val label: String) { BREAKFAST("Breakfast"), LUNCH("Lunch"), DINNER("Dinner"), SNACK("Snack") }
