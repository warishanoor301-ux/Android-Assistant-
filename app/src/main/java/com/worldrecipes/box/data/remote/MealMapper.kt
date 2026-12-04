package com.worldrecipes.box.data.remote

import com.worldrecipes.box.data.model.Difficulty
import com.worldrecipes.box.data.model.Recipe

fun areaToCountryId(area: String?): String = when (area?.lowercase()) {
    "indian" -> "india"
    "italian" -> "italy"
    "japanese" -> "japan"
    "chinese" -> "china"
    "mexican" -> "mexico"
    "french" -> "france"
    "spanish" -> "spain"
    "thai" -> "thailand"
    "turkish" -> "turkey"
    else -> "international"
}

private fun mapCategory(c: String?): String = when (c?.lowercase()) {
    "dessert" -> "sweets"
    "breakfast" -> "breakfast"
    "vegan", "vegetarian" -> "healthy"
    else -> "traditional"
}

private fun Meal.ingredientsList(): List<String> {
    val pairs = listOf(
        i1 to m1, i2 to m2, i3 to m3, i4 to m4, i5 to m5,
        i6 to m6, i7 to m7, i8 to m8, i9 to m9, i10 to m10,
        i11 to m11, i12 to m12, i13 to m13, i14 to m14, i15 to m15,
        i16 to m16, i17 to m17, i18 to m18, i19 to m19, i20 to m20
    )
    return pairs.mapNotNull { (ing, measure) ->
        val name = ing?.trim().orEmpty()
        if (name.isBlank()) null
        else {
            val amt = measure?.trim().orEmpty()
            if (amt.isBlank()) name else "$amt $name"
        }
    }
}

private fun Meal.stepsList(): List<String> {
    val raw = strInstructions?.trim().orEmpty()
    if (raw.isBlank()) return listOf("See original recipe for step-by-step instructions.")
    val byNewline = raw.split(Regex("[\r\n]+")).map { it.trim() }.filter { it.isNotBlank() }
    if (byNewline.size > 1) return byNewline
    return raw.split(Regex("(?<=\\.)\\s+")).map { it.trim() }.filter { it.isNotBlank() }
}

fun Meal.toRecipe(countryId: String? = null): Recipe = Recipe(
    id = "tdb_${idMeal}",
    countryId = countryId ?: areaToCountryId(strArea),
    categoryId = mapCategory(strCategory),
    name = strMeal,
    imageUrl = strMealThumb,
    ingredients = ingredientsList(),
    procedure = stepsList(),
    cookingTimeMinutes = 45,
    difficulty = Difficulty.MEDIUM,
    tips = listOf(
        "Use fresh, high-quality ingredients.",
        "Taste as you cook and adjust seasoning."
    ),
    makeHealthy = "Use lean protein, load up on vegetables, and cut back on oil, butter and sugar.",
    calories = 500,
    mealDbId = idMeal
)
