package com.worldrecipes.box.data.local

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "saved")
data class SavedEntity(
    @PrimaryKey val recipeId: String,
    val savedAt: Long
)

@Entity(tableName = "recent")
data class RecentEntity(
    @PrimaryKey val recipeId: String,
    val viewedAt: Long
)

@Entity(tableName = "plan", indices = [Index("epochDay")])
data class PlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val epochDay: Long,
    val slot: String,
    val recipeId: String
)

@Dao
interface SavedDao {
    @Query("SELECT * FROM saved ORDER BY savedAt DESC")
    fun observe(): Flow<List<SavedEntity>>

    @Query("SELECT COUNT(*) FROM saved WHERE recipeId = :id")
    suspend fun count(id: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(e: SavedEntity)

    @Query("DELETE FROM saved WHERE recipeId = :id")
    suspend fun delete(id: String)
}

@Dao
interface RecentDao {
    @Query("SELECT * FROM recent ORDER BY viewedAt DESC LIMIT 20")
    fun observe(): Flow<List<RecentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(e: RecentEntity)

    @Query("DELETE FROM recent WHERE recipeId NOT IN (SELECT recipeId FROM recent ORDER BY viewedAt DESC LIMIT 20)")
    suspend fun trim()

    @Query("DELETE FROM recent")
    suspend fun clear()
}

@Dao
interface PlanDao {
    @Query("SELECT * FROM plan WHERE epochDay BETWEEN :from AND :to ORDER BY epochDay, id")
    fun observeRange(from: Long, to: Long): Flow<List<PlanEntity>>

    @Query("SELECT COUNT(*) FROM plan")
    fun observeCount(): Flow<Int>

    @Query("SELECT * FROM plan WHERE epochDay BETWEEN :from AND :to")
    suspend fun range(from: Long, to: Long): List<PlanEntity>

    @Insert
    suspend fun insert(e: PlanEntity)

    @Insert
    suspend fun insertAll(list: List<PlanEntity>)

    @Query("DELETE FROM plan WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM plan WHERE epochDay = :day")
    suspend fun clearDay(day: Long)
}

@Database(
    entities = [SavedEntity::class, RecentEntity::class, PlanEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedDao(): SavedDao
    abstract fun recentDao(): RecentDao
    abstract fun planDao(): PlanDao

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
