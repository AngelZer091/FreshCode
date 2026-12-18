package com.example.data

enum class ProduceCategory(val label: String) {
    ALL("All"),
    FRUITS("Fruits"),
    VEGETABLES("Vegetables"),
    CITRUS_TROPICAL("Citrus & Tropical"),
    BERRIES_MELONS("Berries & Melons"),
    HERBS_GREENS("Herbs & Greens"),
    ROOTS_ALLIUMS("Roots & Onions")
}

enum class CodeFormat(val label: String) {
    UPC_A("UPC-A"),
    PLU("PLU")
}

enum class PricingUnit(val label: String) {
    LB("Per lb"),
    EACH("Each"),
    BUNCH("Bunch")
}

data class ProduceItem(
    val plu: String,
    val name: String,
    val variety: String,
    val category: ProduceCategory,
    val unit: PricingUnit,
    val badgeIcon: String,
    val aliases: List<String> = emptyList(),
    val isPopular: Boolean = false,
    val itemKey: String = plu,
    val isCustom: Boolean = false,
    val customDocId: String? = null,
    val categoryKey: String = category.name,
    val customCategoryName: String? = null,
    val customAccentKey: CategoryAccentKey? = null,
    val crossRefUpcs: List<String> = emptyList(),
    val imageUri: String = "",
    val organicSupported: Boolean = true
) {
    val isShortPlu: Boolean get() = plu.length in 4..5

    val conventionalPlu: String get() = plu
    val organicPlu: String
        get() = if (organicSupported && plu.length == 4) "9$plu" else plu

    val conventionalUpcA: String
        get() = if (plu.length == 12 && plu.all { it.isDigit() }) {
            plu
        } else {
            UpcBarcodeEngine.pluToUpcA(conventionalPlu)
        }

    val organicUpcA: String
        get() = if (organicSupported && plu.length == 4) {
            UpcBarcodeEngine.pluToUpcA(organicPlu)
        } else {
            conventionalUpcA
        }

    fun activePlu(isOrganic: Boolean): String = if (isOrganic) organicPlu else conventionalPlu

    fun activeUpcA(isOrganic: Boolean): String = if (isOrganic) organicUpcA else conventionalUpcA

    fun activeCode(format: CodeFormat, isOrganic: Boolean): String = when {
        !isShortPlu -> plu
        format == CodeFormat.UPC_A -> activeUpcA(isOrganic)
        else -> activePlu(isOrganic)
    }

    fun displayCode(format: CodeFormat, isOrganic: Boolean): String = when {
        !isShortPlu -> if (plu.length == 12) UpcBarcodeEngine.formatUpcA(plu) else plu
        format == CodeFormat.UPC_A -> UpcBarcodeEngine.formatUpcA(activeUpcA(isOrganic))
        else -> activePlu(isOrganic)
    }

    fun secondaryCodeLabel(format: CodeFormat, isOrganic: Boolean): String = when {
        !isShortPlu -> if (crossRefUpcs.isNotEmpty()) {
            "UPC · +${crossRefUpcs.size} cross-ref"
        } else {
            "UPC ${plu.length}-digit"
        }
        format == CodeFormat.UPC_A -> "PLU ${activePlu(isOrganic)}"
        else -> "UPC ${UpcBarcodeEngine.formatUpcA(activeUpcA(isOrganic))}"
    }

    fun matchesCode(rawDigits: String): Boolean {
        if (rawDigits.isEmpty()) return false
        if (conventionalPlu == rawDigits || organicPlu == rawDigits) return true
        if (conventionalUpcA == rawDigits || organicUpcA == rawDigits) return true
        return crossRefUpcs.any { ref ->
            ref == rawDigits ||
                (ref.length in 4..5 && UpcBarcodeEngine.pluToUpcA(ref) == rawDigits) ||
                (rawDigits.length == 13 && rawDigits.startsWith("0") && ref == rawDigits.substring(1))
        }
    }
}

data class RecentCopyRecord(
    val plu: String,
    val name: String,
    val code: String,
    val format: CodeFormat,
    val isOrganic: Boolean
)
