package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import kotlinx.coroutines.flow.Flow

class CatalogTypeConverters {
    @TypeConverter
    fun fromStringList(list: List<String>): String =
        list.joinToString(separator = "|") { it.replace("|", "") }

    @TypeConverter
    fun toStringList(raw: String): List<String> =
        if (raw.isBlank()) emptyList() else raw.split("|").filter { it.isNotBlank() }
}

@Dao
interface CatalogDao {
    @Query("SELECT * FROM custom_categories ORDER BY name COLLATE NOCASE ASC")
    fun observeCustomCategories(): Flow<List<CustomCategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomCategory(category: CustomCategoryEntity)

    @Query("DELETE FROM custom_categories WHERE id = :id")
    suspend fun deleteCustomCategoryById(id: String)

    @Query("SELECT * FROM custom_items ORDER BY name COLLATE NOCASE ASC")
    fun observeCustomItems(): Flow<List<CustomItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomItem(item: CustomItemEntity)

    @Query("DELETE FROM custom_items WHERE id = :id")
    suspend fun deleteCustomItemById(id: String)

    @Query("SELECT * FROM item_cross_refs")
    fun observeItemCrossRefs(): Flow<List<ItemCrossRefEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItemCrossRef(crossRef: ItemCrossRefEntity)

    @Query("DELETE FROM item_cross_refs WHERE plu = :plu")
    suspend fun deleteItemCrossRefByPlu(plu: String)

    @Query("SELECT * FROM hidden_profiles ORDER BY updatedAt DESC")
    fun observeHiddenProfiles(): Flow<List<HiddenProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHiddenProfile(profile: HiddenProfileEntity)

    @Query("DELETE FROM hidden_profiles WHERE id = :id")
    suspend fun deleteHiddenProfileById(id: String)
}

@Database(
    entities = [
        CustomCategoryEntity::class,
        CustomItemEntity::class,
        ItemCrossRefEntity::class,
        HiddenProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(CatalogTypeConverters::class)
abstract class CatalogDatabase : RoomDatabase() {
    abstract fun catalogDao(): CatalogDao

    companion object {
        @Volatile
        private var INSTANCE: CatalogDatabase? = null

        fun getInstance(context: Context): CatalogDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CatalogDatabase::class.java,
                    "freshcode_catalog.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
