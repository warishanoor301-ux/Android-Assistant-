package com.worldrecipes.box.data

import android.content.Context
import com.worldrecipes.box.data.local.AppDatabase
import com.worldrecipes.box.data.local.toEntity
import com.worldrecipes.box.data.local.toRecipe
import com.worldrecipes.box.data.model.Country
import com.worldrecipes.box.data.model.Difficulty
import com.worldrecipes.box.data.model.FoodCategory
import com.worldrecipes.box.data.model.Recipe
import com.worldrecipes.box.data.remote.MealDbClient
import com.worldrecipes.box.data.remote.toRecipe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

/**
 * Single source of truth.
 *  - Local catalog (SampleData) -> guarantees >=10 dishes per category per country.
 *  - TheMealDB (live) -> REAL food photos + real ingredients/steps for supported countries.
 *  - Room DB -> Saved recipes persist across sessions.
 */
object RecipeRepository {

    private var db: AppDatabase? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val api by lazy { MealDbClient.api }

    private val _savedIds = MutableStateFlow<Set<String>>(emptySet())
    val savedIds: StateFlow<Set<String>> = _savedIds.asStateFlow()

    private val _savedRecipes = MutableStateFlow<List<Recipe>>(emptyList())
    val savedRecipes: StateFlow<List<Recipe>> = _savedRecipes.asStateFlow()

    private val catalog: List<Recipe> get() = SampleData.catalog

    // Cache of every recipe the UI has shown (so Save works for live TheMealDB items too).
    private val seen = ConcurrentHashMap<String, Recipe>()

    fun init(context: Context) {
        db = AppDatabase.get(context)
        scope.launch { refreshSaved() }
    }

    fun countries(): List<Country> = SampleData.countries
    fun categories(): List<FoodCategory> = SampleData.categories

    fun remember(r: Recipe) { seen[r.id] = r }

    // ---- local catalog queries ----
    fun recipesByCountry(countryId: String): Map<String, List<Recipe>> =
        catalog.filter { it.countryId == countryId }.groupBy { it.categoryId }

    fun recipesByCategory(categoryId: String): List<Recipe> =
        catalog.filter { it.categoryId == categoryId }

    fun recipeById(id: String): Recipe? =
        seen[id] ?: catalog.find { it.id == id } ?: _savedRecipes.value.find { it.id == id }

    fun randomDishes(n: Int = 10): List<Recipe> = catalog.shuffled().take(n)

    fun filter(
        query: String = "",
        difficulty: Difficulty? = null,
        maxTime: Int? = null,
        categoryIds: Set<String> = emptySet()
    ): List<Recipe> = catalog.filter { r ->
        (query.isBlank() || r.name.contains(query, ignoreCase = true)) &&
        (difficulty == null || r.difficulty == difficulty) &&
        (maxTime == null || r.cookingTimeMinutes <= maxTime) &&
        (categoryIds.isEmpty() || categoryIds.contains(r.categoryId))
    }

    // ---- Saved (Room) ----
    private suspend fun refreshSaved() {
        val dao = db?.savedDao() ?: return
        val list = dao.all().map { it.toRecipe() }
        _savedRecipes.value = list
        _savedIds.value = list.map { it.id }.toSet()
    }

    fun isSaved(id: String) = _savedIds.value.contains(id)

    fun toggleSave(id: String) {
        val r = recipeById(id) ?: return
        scope.launch {
            val dao = db?.savedDao() ?: return@launch
            val existing = dao.byId(id)
            if (existing != null) dao.delete(existing) else dao.insert(r.toEntity())
            refreshSaved()
        }
    }

    // ---- live TheMealDB ----
    suspend fun loadRandomDishes(n: Int = 10): List<Recipe> = try {
        val cats = listOf("Dessert", "Seafood", "Chicken", "Vegetarian", "Beef", "Pasta")
        val meals = cats.flatMap { api.filterByCategory(it).meals.orEmpty() }
        val list = meals.shuffled().take(n).map { it.toRecipe() }
        list.forEach { remember(it) }
        list.ifEmpty { randomDishes(n) }
    } catch (e: Exception) {
        randomDishes(n)
    }

    suspend fun loadCountryLive(countryId: String): List<Recipe> {
        val area = countries().find { it.id == countryId }?.mealDbArea ?: return emptyList()
        return try {
            api.filterByArea(area).meals.orEmpty().map { it.toRecipe(countryId) }
                .also { list -> list.forEach { remember(it) } }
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
                ?.also { remember(it) }
                ?: base
        } catch (e: Exception) {
            base
        }
    }
}
