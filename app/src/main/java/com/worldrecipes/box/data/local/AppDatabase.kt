package com.worldrecipes.box.data.local

import android.content.Context
import androidx.room.*
import com.worldrecipes.box.data.model.Difficulty
import com.worldrecipes.box.data.model.Recipe

@Entity(tableName = "saved")
data class SavedRecipeEntity(
    @PrimaryKey val id: String,
    val countryId: String,
    val categoryId: String,
    val name: String,
    val imageUrl: String,
    val ingredients: String,   // joined with "||"
    val procedure: String,     // joined with "||"
    val cookingTimeMinutes: Int,
    val difficulty: String,
    val tips: String,          // joined with "||"
    val makeHealthy: String,
    val calories: Int,
    val mealDbId: String?
)

fun Recipe.toEntity() = SavedRecipeEntity(
    id = id, countryId = countryId, categoryId = categoryId, name = name,
    imageUrl = imageUrl,
    ingredients = ingredients.joinToString("||"),
    procedure = procedure.joinToString("||"),
    cookingTimeMinutes = cookingTimeMinutes,
    difficulty = difficulty.name,
    tips = tips.joinToString("||"),
    makeHealthy = makeHealthy, calories = calories, mealDbId = mealDbId
)

fun SavedRecipeEntity.toRecipe() = Recipe(
    id = id, countryId = countryId, categoryId = categoryId, name = name,
    imageUrl = imageUrl,
    ingredients = ingredients.split("||").filter { it.isNotBlank() },
    procedure = procedure.split("||").filter { it.isNotBlank() },
    cookingTimeMinutes = cookingTimeMinutes,
    difficulty = runCatching { Difficulty.valueOf(difficulty) }.getOrDefault(Difficulty.MEDIUM),
    tips = tips.split("||").filter { it.isNotBlank() },
    makeHealthy = makeHealthy, calories = calories, mealDbId = mealDbId
)

@Dao
interface SavedDao {
    @Query("SELECT * FROM saved")
    suspend fun all(): List<SavedRecipeEntity>

    @Query("SELECT * FROM saved WHERE id = :id")
    suspend fun byId(id: String): SavedRecipeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(e: SavedRecipeEntity)

    @Delete
    suspend fun delete(e: SavedRecipeEntity)
}

@Database(entities = [SavedRecipeEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedDao(): SavedDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "world_recipes.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
    }
}
