package com.worldrecipes.box.data

import android.content.Context
import android.content.SharedPreferences
import com.worldrecipes.box.data.local.AppDatabase
import com.worldrecipes.box.data.local.PlanEntity
import com.worldrecipes.box.data.local.RecentEntity
import com.worldrecipes.box.data.local.SavedEntity
import com.worldrecipes.box.data.model.*
import com.worldrecipes.box.data.remote.Network
import com.worldrecipes.box.data.remote.WikiSummary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/**
 * Single source of truth.
 *  - Catalog: real famous dishes (SampleData), 30+ per country.
 *  - Photos: REAL photographs from each dish's Wikipedia article (cached).
 *  - Details: real recipe from TheMealDB when it has the dish, otherwise a general method.
 *  - Room: Saved, Recently viewed, Meal planner.
 */
object RecipeRepository {

    private lateinit var db: AppDatabase
    private lateinit var prefs: SharedPreferences
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun init(context: Context) {
        db = AppDatabase.get(context)
        prefs = context.getSharedPreferences("image_cache", Context.MODE_PRIVATE)
    }

    private val ready get() = this::db.isInitialized

    // ---------------- catalog ----------------
    val countries: List<Country> get() = SampleData.countries
    val categories: List<FoodCategory> get() = SampleData.categories
    val all: List<Recipe> get() = SampleData.catalog

    private val byId: Map<String, Recipe> by lazy { all.associateBy { it.id } }
    private val byCountry: Map<String, List<Recipe>> by lazy { all.groupBy { it.countryId } }

    fun recipe(id: String): Recipe? = byId[id]
    fun country(id: String): Country? = countries.find { it.id == id }
    fun category(id: String): FoodCategory? = categories.find { it.id == id }

    fun recipesOfCountry(countryId: String): List<Recipe> = byCountry[countryId].orEmpty()
    fun recipesOfCategory(categoryId: String): List<Recipe> = all.filter { categoryId in it.categories }

    fun random(n: Int): List<Recipe> = all.shuffled().take(n)

    /** Same dish all day, changes every day. */
    fun dishOfTheDay(epochDay: Long): Recipe = all[(epochDay % all.size).toInt().let { if (it < 0) -it else it }]

    fun search(query: String, categoryId: String?, countryId: String?): List<Recipe> {
        val q = query.trim()
        return all.filter { r ->
            (categoryId == null || categoryId in r.categories) &&
            (countryId == null || r.countryId == countryId) &&
            (q.isEmpty() ||
                r.name.contains(q, ignoreCase = true) ||
                (country(r.countryId)?.name?.contains(q, ignoreCase = true) == true) ||
                r.ingredients.any { it.contains(q, ignoreCase = true) })
        }.sortedBy { if (q.isNotEmpty() && it.name.startsWith(q, ignoreCase = true)) 0 else 1 }
    }

    // ---------------- photos (Wikipedia) ----------------
    private val memImg = ConcurrentHashMap<String, String>()
    private val summaryCache = ConcurrentHashMap<String, WikiSummary>()
    private val summaryLocks = ConcurrentHashMap<String, Mutex>()

    private suspend fun summary(title: String): WikiSummary? {
        summaryCache[title]?.let { return it }
        val lock = summaryLocks.getOrPut(title) { Mutex() }
        return lock.withLock {
            summaryCache[title] ?: try {
                Network.wiki.summary(title.replace(' ', '_')).also { summaryCache[title] = it }
            } catch (e: Exception) {
                null
            }
        }
    }

    private fun pick(s: WikiSummary?, width: Int): String? {
        if (s == null) return null
        val orig = s.originalimage
        val thumb = s.thumbnail?.source
        if (orig?.source != null && (orig.width ?: Int.MAX_VALUE) <= width) return orig.source
        if (thumb != null) return thumb.replace(Regex("/\\d+px-"), "/${width}px-")
        return orig?.source
    }

    /** Real photo URL for any Wikipedia article (country covers). */
    suspend fun wikiImage(title: String, width: Int = 500): String? = withContext(Dispatchers.IO) {
        val key = "w:$title:$width"
        memImg[key] ?: prefs.getString(key, null)?.also { memImg[key] = it } ?: run {
            pick(summary(title), width)?.also { cacheImg(key, it) }
        }
    }

    /** Real photo URL for a dish: Wikipedia > TheMealDB > cuisine article. */
    suspend fun dishImage(r: Recipe, width: Int = 500): String? = withContext(Dispatchers.IO) {
        val key = "d:${r.id}:$width"
        memImg[key] ?: prefs.getString(key, null)?.also { memImg[key] = it } ?: run {
            val url = pick(summary(r.wikiTitle), width)
                ?: mealDbThumb(r.name)
                ?: country(r.countryId)?.let { pick(summary(it.cuisineWiki), width) }
            url?.also { cacheImg(key, it) }
        }
    }

    private fun cacheImg(key: String, url: String) {
        memImg[key] = url
        if (this::prefs.isInitialized) prefs.edit().putString(key, url).apply()
    }

    private suspend fun mealDbThumb(name: String): String? = try {
        Network.mealDb.search(name).meals?.firstOrNull { it.strMeal.equals(name, true) }?.strMealThumb
    } catch (e: Exception) { null }

    // ---------------- details ----------------
    private val detailCache = ConcurrentHashMap<String, RecipeDetail>()

    fun basicDetail(r: Recipe) = RecipeDetail(
        recipe = r,
        about = null,
        ingredients = r.ingredients,
        steps = DetailBuilder.generalSteps(r),
        methodSource = "General method",
        tips = DetailBuilder.tips(r),
        healthy = DetailBuilder.healthy(r)
    )

    suspend fun detail(r: Recipe): RecipeDetail = withContext(Dispatchers.IO) {
        detailCache[r.id] ?: run {
            val about = summary(r.wikiTitle)?.extract
            val meal = try {
                Network.mealDb.search(r.name).meals?.firstOrNull {
                    it.strMeal.equals(r.name, true) || it.strMeal.contains(r.name, true)
                }
            } catch (e: Exception) { null }
            val realSteps = meal?.let { DetailBuilder.mealSteps(it) }.orEmpty()
            val realIng = meal?.let { DetailBuilder.mealIngredients(it) }.orEmpty()
            val base = basicDetail(r)
            val d = if (meal != null && realSteps.isNotEmpty()) base.copy(
                about = about,
                ingredients = realIng.ifEmpty { r.ingredients },
                steps = realSteps,
                methodSource = "Recipe from TheMealDB"
            ) else base.copy(about = about)
            // Only cache once we actually got online data.
            if (about != null || meal != null) detailCache[r.id] = d
            d
        }
    }

    // ---------------- saved ----------------
    fun savedIds(): Flow<Set<String>> =
        if (!ready) flowOf(emptySet()) else db.savedDao().observe().map { l -> l.map { it.recipeId }.toSet() }

    fun savedRecipes(): Flow<List<Recipe>> =
        if (!ready) flowOf(emptyList()) else db.savedDao().observe().map { l -> l.mapNotNull { byId[it.recipeId] } }

    fun toggleSave(id: String) {
        if (!ready) return
        scope.launch {
            val dao = db.savedDao()
            if (dao.count(id) > 0) dao.delete(id) else dao.insert(SavedEntity(id, System.currentTimeMillis()))
        }
    }

    // ---------------- recently viewed ----------------
    fun recent(): Flow<List<Recipe>> =
        if (!ready) flowOf(emptyList()) else db.recentDao().observe().map { l -> l.mapNotNull { byId[it.recipeId] } }

    fun markViewed(id: String) {
        if (!ready) return
        scope.launch {
            db.recentDao().insert(RecentEntity(id, System.currentTimeMillis()))
            db.recentDao().trim()
        }
    }

    fun clearRecent() {
        if (!ready) return
        scope.launch { db.recentDao().clear() }
    }

    // ---------------- planner ----------------
    data class PlannedMeal(val id: Long, val epochDay: Long, val slot: MealSlot, val recipe: Recipe)

    fun plans(fromDay: Long, toDay: Long): Flow<List<PlannedMeal>> =
        if (!ready) emptyFlow() else db.planDao().observeRange(fromDay, toDay).map { l ->
            l.mapNotNull { e ->
                val r = byId[e.recipeId] ?: return@mapNotNull null
                val slot = runCatching { MealSlot.valueOf(e.slot) }.getOrDefault(MealSlot.LUNCH)
                PlannedMeal(e.id, e.epochDay, slot, r)
            }
        }

    fun plannedCount(): Flow<Int> = if (!ready) flowOf(0) else db.planDao().observeCount()

    fun addToPlan(epochDay: Long, slot: MealSlot, recipeId: String) {
        if (!ready) return
        scope.launch { db.planDao().insert(PlanEntity(epochDay = epochDay, slot = slot.name, recipeId = recipeId)) }
    }

    fun removeFromPlan(id: Long) {
        if (!ready) return
        scope.launch { db.planDao().delete(id) }
    }

    fun clearDay(epochDay: Long) {
        if (!ready) return
        scope.launch { db.planDao().clearDay(epochDay) }
    }

    /** Fills every EMPTY slot of the 7 days with a matching dish. */
    fun autoPlanWeek(startDay: Long) {
        if (!ready) return
        scope.launch {
            val existing = db.planDao().range(startDay, startDay + 6)
            val taken = existing.map { it.epochDay to it.slot }.toSet()
            val pools = mapOf(
                MealSlot.BREAKFAST to recipesOfCategory("breakfast"),
                MealSlot.LUNCH to recipesOfCategory("lunch"),
                MealSlot.DINNER to recipesOfCategory("dinner"),
                MealSlot.SNACK to (recipesOfCategory("street") + recipesOfCategory("sweets"))
            ).mapValues { it.value.shuffled() }
            val list = mutableListOf<PlanEntity>()
            for (d in 0..6) {
                val day = startDay + d
                MealSlot.values().forEach { slot ->
                    if ((day to slot.name) !in taken) {
                        val pool = pools[slot].orEmpty()
                        if (pool.isNotEmpty()) list += PlanEntity(epochDay = day, slot = slot.name, recipeId = pool[(d) % pool.size].id)
                    }
                }
            }
            if (list.isNotEmpty()) db.planDao().insertAll(list)
        }
    }
}
