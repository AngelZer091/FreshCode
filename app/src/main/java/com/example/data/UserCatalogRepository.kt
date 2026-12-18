package com.example.data

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class UserCatalogRepository(
    private val dao: CatalogDao
) {
    constructor(context: Context) : this(CatalogDatabase.getInstance(context).catalogDao())

    val customCategories: Flow<List<CustomCategoryEntity>> = dao.observeCustomCategories()
    val customItems: Flow<List<CustomItemEntity>> = dao.observeCustomItems()
    val itemCrossRefs: Flow<List<ItemCrossRefEntity>> = dao.observeItemCrossRefs()
    val hiddenProfiles: Flow<List<HiddenProfileEntity>> = dao.observeHiddenProfiles()

    suspend fun saveCustomCategory(
        categoryId: String?,
        name: String,
        badgeIcon: String,
        accentKey: CategoryAccentKey
    ): Result<String> {
        return try {
            val cleanName = name.trim().take(40)
            require(cleanName.isNotEmpty()) { "Category name cannot be empty." }
            val cleanIcon = badgeIcon.trim().ifEmpty { "🏷️" }.take(16)
            val id = categoryId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
            val now = System.currentTimeMillis()
            dao.upsertCustomCategory(
                CustomCategoryEntity(
                    id = id,
                    name = cleanName,
                    badgeIcon = cleanIcon,
                    accentKey = accentKey.name,
                    createdAt = now,
                    updatedAt = now
                )
            )
            Result.success(id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteCustomCategory(categoryId: String): Result<Unit> {
        return try {
            require(categoryId.isNotBlank()) { "Category ID cannot be blank." }
            dao.deleteCustomCategoryById(categoryId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveCustomItem(
        itemId: String?,
        name: String,
        variety: String,
        categoryKey: String,
        unit: PricingUnit,
        primaryCode: String,
        crossRefUpcs: List<String>,
        badgeIcon: String,
        imageUri: String,
        organicSupported: Boolean
    ): Result<String> {
        return try {
            val cleanName = name.trim().take(80)
            require(cleanName.isNotEmpty()) { "Item name cannot be empty." }
            val cleanVariety = variety.trim().take(80)
            val cleanCategory = categoryKey.trim().ifEmpty { ProduceCategory.FRUITS.name }.take(80)
            val cleanPrimary = primaryCode.filter { it.isDigit() }.take(16)
            require(cleanPrimary.length in 4..16) { "Primary PLU or UPC must be 4 to 16 digits." }
            val cleanRefs = sanitizeCrossRefs(crossRefUpcs, excludeCode = cleanPrimary)
            val cleanIcon = badgeIcon.trim().ifEmpty { "🍎" }.take(16)
            val cleanImage = imageUri.trim().take(500)
            val id = itemId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
            val now = System.currentTimeMillis()
            dao.upsertCustomItem(
                CustomItemEntity(
                    id = id,
                    name = cleanName,
                    variety = cleanVariety,
                    categoryKey = cleanCategory,
                    unit = unit.name,
                    primaryCode = cleanPrimary,
                    crossRefUpcs = cleanRefs,
                    badgeIcon = cleanIcon,
                    imageUri = cleanImage,
                    organicSupported = organicSupported,
                    createdAt = now,
                    updatedAt = now
                )
            )
            Result.success(id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteCustomItem(itemId: String): Result<Unit> {
        return try {
            require(itemId.isNotBlank()) { "Item ID cannot be blank." }
            dao.deleteCustomItemById(itemId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveBuiltInItemCustomization(
        plu: String,
        crossRefUpcs: List<String>,
        customBadgeIcon: String,
        customImageUri: String
    ): Result<Unit> {
        return try {
            val cleanPlu = plu.filter { it.isDigit() }
            require(cleanPlu.length in 4..16) { "Invalid PLU identifier." }
            val cleanRefs = sanitizeCrossRefs(crossRefUpcs, excludeCode = cleanPlu)
            val cleanIcon = customBadgeIcon.trim().take(16)
            val cleanImage = customImageUri.trim().take(500)

            if (cleanRefs.isEmpty() && cleanIcon.isEmpty() && cleanImage.isEmpty()) {
                dao.deleteItemCrossRefByPlu(cleanPlu)
                return Result.success(Unit)
            }

            val now = System.currentTimeMillis()
            dao.upsertItemCrossRef(
                ItemCrossRefEntity(
                    plu = cleanPlu,
                    crossRefUpcs = cleanRefs,
                    customBadgeIcon = cleanIcon,
                    customImageUri = cleanImage,
                    createdAt = now,
                    updatedAt = now
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveHiddenProfile(
        profileId: String?,
        name: String,
        hiddenKeys: Set<String>
    ): Result<String> {
        return try {
            val cleanName = name.trim().ifEmpty { "Hidden Items Profile" }.take(50)
            val id = profileId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
            dao.upsertHiddenProfile(
                HiddenProfileEntity(
                    id = id,
                    name = cleanName,
                    hiddenKeys = hiddenKeys.sorted(),
                    updatedAt = System.currentTimeMillis()
                )
            )
            Result.success(id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteHiddenProfile(profileId: String): Result<Unit> {
        return try {
            require(profileId.isNotBlank()) { "Profile ID cannot be blank." }
            dao.deleteHiddenProfileById(profileId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun sanitizeCrossRefs(rawList: List<String>, excludeCode: String): List<String> {
        return rawList
            .map { it.filter { ch -> ch.isDigit() }.take(16) }
            .filter { it.length in 4..16 && it != excludeCode }
            .distinct()
            .take(15)
    }
}
