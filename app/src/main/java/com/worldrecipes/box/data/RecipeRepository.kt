package com.worldrecipes.box.data

import android.content.Context
import com.worldrecipes.box.data.local.AppDatabase
import com.worldrecipes.box.data.model.Difficulty
import com.worldrecipes.box.data.model.Recipe
import com.worldrecipes.box.data.remote.MealDbClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Single source of truth.
 *  - Local catalog (SampleData) -> guarantees >=10 dishes per category per country.
 *  - TheMealDB (live) -> REAL food photos + real ingredients/steps for supported countries.
 *  - Room DB -> Saved recipes persist across sessions.
 */
object RecipeRepository {

    lateinit var db: AppDatabase
        private set

    private val api = MealDbClient.api

    private val _savedIds = MutableStateFlow<Set<String>>(emptySet())
    val savedIds: StateFlow<Set<String>> = _savedIds.asStateFlow()

    private val _savedRecipes = MutableStateFlow<List<Recipe>>(emptyList())
    val savedRecipes: StateFlow<List<Recipe>> = _savedRecipes

    val countries = SampleData.countries
    val categories = SampleData.categories
    private val catalog = SampleData.catalog

    // In-memory cache of any recipe the UI has shown (so Save works for live items too).
    private val seen = mutableMapOf<String, Recipe>()

    fun init(context: Context) {
        db = AppDatabase.get(context)
        CoroutineScope(Dispatchers.IO).launch { refreshSaved() }
    }

    fun remember(r: Recipe) { seen[r.id] = r }

    // ---- local catalog queries ----
    fun recipesByCountry(countryId: String): Map<String, List<Recipe>> =
        catalog.filter { it.countryId == countryId }.groupBy { it.categoryId }

    fun recipesByCategory(categoryId: String): List<Recipe> =
        catalog.filter { it.categoryId == categoryId }

    fun recipeById(id: String): Recipe? = seen[id] ?: catalog.find { it.id == id }

    fun randomDishes(n: Int = 10): List<Recipe> = catalog.shuffled().take(n)

    fun filter(
        query: String = "",
        difficulty: Difficulty? = null,
        maxTime: Int? = null,
        categoryIds: Set<String> = emptySet()
    ): List<Recipe> = catalog.filter { r ->
        (query.isBlank() || r.name.contains(query, true)) &&
        (difficulty == null || r.difficulty == difficulty) &&
        (maxTime == null || r.cookingTimeMinutes <= maxTime) &&
        (categoryIds.isEmpty() || categoryIds.contains(r.categoryId))
    }

    // ---- Saved (Room) ----
    private fun refreshSaved() {
        val list = db.savedDao().all().map { it.toRecipe() }
        _savedRecipes.value = list
        _savedIds.value = list.map { it.id }.toSet()
    }

    fun isSaved(id: String) = _savedIds.value.contains(id)

    fun toggleSave(id: String) {
        val r = seen[id] ?: catalog.find { it.id == id } ?: return
        CoroutineScope(Dispatchers.IO).launch {
            val dao = db.savedDao()
            if (dao.byId(id) != null) dao.delete(r.toEntity()) else dao.insert(r.toEntity())
            refreshSaved()
        }
    }

    // ---- live TheMealDB ----
    suspend fun loadRandomDishes(n: Int = 10): List<Recipe> = try {
        val cats = listOf("Dessert", "Seafood", "Chicken", "Vegetarian", "Beef", "Pasta")
        val meals = cats.flatMap { api.filterByCategory(it).meals.orEmpty() }
        meals.shuffled().take(n).map { it.toRecipe() }
    } catch (e: Exception) {
        randomDishes(n)
    }

    suspend fun loadCountryLive(countryId: String): List<Recipe> {
        val area = countries.find { it.id == countryId }?.mealDbArea ?: return emptyList()
        return try {
            api.filterByArea(area).meals.orEmpty().map { it.toRecipe(countryId) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun loadFullRecipe(id: String): Recipe? {
        val base = recipeById(id) ?: return null
        val tdbId = base.mealDbId ?: return base
        return try {
            api.lookup(tdbId).meals?.firstOrNull()?.toRecipe(base.countryId)
                ?.copy(id = base.id, countryId = base.countryId, categoryId = base.categoryId)
                ?: base
        } catch (e: Exception) {
            base
        }
    }
}
