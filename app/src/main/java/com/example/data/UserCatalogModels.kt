package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class CategoryAccentKey(val label: String) {
    EMERALD("Emerald"),
    PERSIMMON("Persimmon"),
    CITRUS("Citrus"),
    BERRY("Berry"),
    ROOT("Earth")
}

@Entity(tableName = "custom_categories")
data class CustomCategoryEntity(
    @PrimaryKey val id: String,
    val name: String = "",
    val badgeIcon: String = "🏷️",
    val accentKey: String = CategoryAccentKey.EMERALD.name,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun resolvedAccent(): CategoryAccentKey =
        CategoryAccentKey.entries.firstOrNull { it.name == accentKey } ?: CategoryAccentKey.EMERALD
}

@Entity(tableName = "custom_items")
data class CustomItemEntity(
    @PrimaryKey val id: String,
    val name: String = "",
    val variety: String = "",
    val categoryKey: String = ProduceCategory.FRUITS.name,
    val unit: String = PricingUnit.LB.name,
    val primaryCode: String = "",
    val crossRefUpcs: List<String> = emptyList(),
    val badgeIcon: String = "🍎",
    val imageUri: String = "",
    val organicSupported: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun resolvedUnit(): PricingUnit =
        PricingUnit.entries.firstOrNull { it.name == unit } ?: PricingUnit.LB
}

@Entity(tableName = "item_cross_refs")
data class ItemCrossRefEntity(
    @PrimaryKey val plu: String,
    val crossRefUpcs: List<String> = emptyList(),
    val customBadgeIcon: String = "",
    val customImageUri: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "hidden_profiles")
data class HiddenProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val hiddenKeys: List<String> = emptyList(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class CategoryFilterOption(
    val key: String,
    val label: String,
    val badgeIcon: String? = null,
    val accentKey: CategoryAccentKey = CategoryAccentKey.EMERALD,
    val isCustom: Boolean = false,
    val customId: String? = null
)

object ProduceIconLibrary {
    val produceIcons: List<String> = listOf(
        "🍎", "🍏", "🍐", "🍊", "🍋", "🍌", "🍉", "🍇",
        "🍓", "🫐", "🍈", "🍒", "🍑", "🥭", "🍍", "🥥",
        "🥝", "🍅", "🥑", "🍆", "🥔", "🥕", "🌽", "🌶️",
        "🫑", "🥒", "🥬", "🥦", "🧄", "🧅", "🍄", "🥜",
        "🫘", "🌰", "🫚", "🍠", "🌿", "🥗", "🥖", "🥐",
        "🧀", "🥚", "🍯", "🫙", "🧃", "🥫", "🛍️", "🏷️"
    )
}
