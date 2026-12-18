package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CategoryAccentKey
import com.example.data.CategoryFilterOption
import com.example.data.CodeFormat
import com.example.data.CustomCategoryEntity
import com.example.data.CustomItemEntity
import com.example.data.HiddenProfileCodec
import com.example.data.HiddenProfileEntity
import com.example.data.ItemCrossRefEntity
import com.example.data.ParsedHiddenProfile
import com.example.data.PreferencesRepository
import com.example.data.PricingUnit
import com.example.data.ProduceCatalog
import com.example.data.ProduceCategory
import com.example.data.ProduceItem
import com.example.data.RecentCopyRecord
import com.example.data.UpcBarcodeEngine
import com.example.data.UserCatalogRepository
import com.example.data.UserPreferencesState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppDestination(val route: String) {
    LOOKUP("lookup"),
    SCAN("scan"),
    SAVED("saved")
}

sealed interface ScanMatchState {
    data object Idle : ScanMatchState
    data class Matched(
        val rawScannedCode: String,
        val produceItem: ProduceItem,
        val isOrganicMatch: Boolean,
        val matchedViaCrossRef: Boolean = false
    ) : ScanMatchState

    data class Unlisted(
        val rawScannedCode: String
    ) : ScanMatchState
}

data class ProduceUiState(
    val searchQuery: String = "",
    val selectedCategoryKey: String = ProduceCategory.ALL.name,
    val categoryOptions: List<CategoryFilterOption> = builtInCategoryOptions(),
    val customCategories: List<CustomCategoryEntity> = emptyList(),
    val allItems: List<ProduceItem> = ProduceCatalog.items,
    val filteredItems: List<ProduceItem> = ProduceCatalog.items,
    val favoriteItems: List<ProduceItem> = emptyList(),
    val favoritePlus: Set<String> = emptySet(),
    val hiddenPlus: Set<String> = emptySet(),
    val hiddenItems: List<ProduceItem> = emptyList(),
    val hiddenProfileName: String = "My Hidden Profile",
    val savedHiddenProfiles: List<HiddenProfileEntity> = emptyList(),
    val hiddenMatchCount: Int = 0,
    val showHiddenOnly: Boolean = false,
    val recentCopies: List<RecentCopyRecord> = emptyList(),
    val codeFormat: CodeFormat = CodeFormat.UPC_A,
    val isOrganicMode: Boolean = false,
    val autoCopyOnScan: Boolean = true,
    val activeBarcodeItem: ProduceItem? = null,
    val barcodeSheetOrganic: Boolean = false,
    val lastCopiedKey: String? = null,
    val scanMatchState: ScanMatchState = ScanMatchState.Idle,
    val totalCatalogCount: Int = ProduceCatalog.items.size
)

fun builtInCategoryOptions(): List<CategoryFilterOption> = ProduceCategory.entries.map { cat ->
    val accent = when (cat) {
        ProduceCategory.FRUITS -> CategoryAccentKey.PERSIMMON
        ProduceCategory.CITRUS_TROPICAL -> CategoryAccentKey.CITRUS
        ProduceCategory.BERRIES_MELONS -> CategoryAccentKey.BERRY
        ProduceCategory.ROOTS_ALLIUMS -> CategoryAccentKey.ROOT
        else -> CategoryAccentKey.EMERALD
    }
    CategoryFilterOption(
        key = cat.name,
        label = cat.label,
        badgeIcon = null,
        accentKey = accent,
        isCustom = false
    )
}

private data class FilterInputs(
    val query: String,
    val categoryKey: String,
    val showHiddenOnly: Boolean
)

private data class LocalCatalogSnapshot(
    val categories: List<CustomCategoryEntity> = emptyList(),
    val customItems: List<CustomItemEntity> = emptyList(),
    val crossRefs: List<ItemCrossRefEntity> = emptyList(),
    val hiddenProfiles: List<HiddenProfileEntity> = emptyList()
)

private data class SheetAndTransientState(
    val activeItemKey: String?,
    val sheetOrganicOverride: Boolean?,
    val lastCopiedKey: String?,
    val scanMatchState: ScanMatchState
)

class ProduceViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = PreferencesRepository(application)
    private val userCatalogRepository = UserCatalogRepository(application)

    private val searchQueryFlow = MutableStateFlow("")
    private val selectedCategoryKeyFlow = MutableStateFlow(ProduceCategory.ALL.name)
    private val showHiddenOnlyFlow = MutableStateFlow(false)
    private val activeBarcodeItemKeyFlow = MutableStateFlow<Pair<String, Boolean?>?>(null)
    private val lastCopiedKeyFlow = MutableStateFlow<String?>(null)
    private val scanMatchStateFlow = MutableStateFlow<ScanMatchState>(ScanMatchState.Idle)

    private var copiedBadgeClearJob: Job? = null

    private val localCatalogFlow: Flow<LocalCatalogSnapshot> = combine(
        userCatalogRepository.customCategories,
        userCatalogRepository.customItems,
        userCatalogRepository.itemCrossRefs,
        userCatalogRepository.hiddenProfiles
    ) { cats, items, refs, profiles ->
        LocalCatalogSnapshot(
            categories = cats,
            customItems = items,
            crossRefs = refs,
            hiddenProfiles = profiles
        )
    }

    private val filterInputsFlow: Flow<FilterInputs> = combine(
        searchQueryFlow,
        selectedCategoryKeyFlow,
        showHiddenOnlyFlow
    ) { q, c, h -> FilterInputs(q, c, h) }

    private val transientFlow: Flow<SheetAndTransientState> = combine(
        activeBarcodeItemKeyFlow,
        lastCopiedKeyFlow,
        scanMatchStateFlow
    ) { sheet, copied, scan ->
        SheetAndTransientState(
            activeItemKey = sheet?.first,
            sheetOrganicOverride = sheet?.second,
            lastCopiedKey = copied,
            scanMatchState = scan
        )
    }

    val uiState: StateFlow<ProduceUiState> = combine(
        filterInputsFlow,
        preferencesRepository.preferencesFlow,
        localCatalogFlow,
        transientFlow
    ) { filters, prefs, local, transient ->
        buildUiState(filters, prefs, local, transient)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProduceUiState()
    )

    private fun buildUiState(
        filters: FilterInputs,
        prefs: UserPreferencesState,
        local: LocalCatalogSnapshot,
        transient: SheetAndTransientState
    ): ProduceUiState {
        val customCatByKey = local.categories.associateBy { "custom:${it.id}" }
        val crossRefByPlu = local.crossRefs.associateBy { it.plu }

        val categoryOptions = builtInCategoryOptions() + local.categories.map { cat ->
            CategoryFilterOption(
                key = "custom:${cat.id}",
                label = cat.name,
                badgeIcon = cat.badgeIcon,
                accentKey = cat.resolvedAccent(),
                isCustom = true,
                customId = cat.id
            )
        }

        val activeCategoryKey = if (categoryOptions.any { it.key == filters.categoryKey }) {
            filters.categoryKey
        } else {
            ProduceCategory.ALL.name
        }

        val enrichedBuiltIn = ProduceCatalog.items.map { item ->
            val override = crossRefByPlu[item.plu]
            if (override == null) {
                item
            } else {
                item.copy(
                    crossRefUpcs = override.crossRefUpcs,
                    badgeIcon = override.customBadgeIcon.ifBlank { item.badgeIcon },
                    imageUri = override.customImageUri
                )
            }
        }

        val customMapped = local.customItems.map { entity ->
            val builtInCat = ProduceCategory.entries.firstOrNull { it.name == entity.categoryKey }
            val customCat = customCatByKey[entity.categoryKey]
            ProduceItem(
                plu = entity.primaryCode,
                name = entity.name,
                variety = entity.variety.ifBlank { customCat?.name ?: builtInCat?.label ?: "Custom" },
                category = builtInCat ?: ProduceCategory.ALL,
                unit = entity.resolvedUnit(),
                badgeIcon = entity.badgeIcon.ifBlank { customCat?.badgeIcon ?: "🏷️" },
                itemKey = "custom_${entity.id}",
                isCustom = true,
                customDocId = entity.id,
                categoryKey = entity.categoryKey,
                customCategoryName = customCat?.name,
                customAccentKey = customCat?.resolvedAccent(),
                crossRefUpcs = entity.crossRefUpcs,
                imageUri = entity.imageUri,
                organicSupported = entity.organicSupported
            )
        }

        val allItems = customMapped + enrichedBuiltIn
        val allMatches = searchMergedItems(allItems, filters.query, activeCategoryKey)
        val hiddenItems = allItems.filter { prefs.hiddenPlus.contains(it.itemKey) }
        val effectiveShowHidden = filters.showHiddenOnly && hiddenItems.isNotEmpty()
        val filtered = if (effectiveShowHidden) {
            allMatches.filter { prefs.hiddenPlus.contains(it.itemKey) }
        } else {
            allMatches.filterNot { prefs.hiddenPlus.contains(it.itemKey) }
        }
        val hiddenMatchCount = allMatches.count { prefs.hiddenPlus.contains(it.itemKey) }
        val favorites = allItems.filter {
            prefs.favoritePlus.contains(it.itemKey) && !prefs.hiddenPlus.contains(it.itemKey)
        }
        val activeBarcodeItem = transient.activeItemKey?.let { key ->
            allItems.firstOrNull { it.itemKey == key }
        }

        return ProduceUiState(
            searchQuery = filters.query,
            selectedCategoryKey = activeCategoryKey,
            categoryOptions = categoryOptions,
            customCategories = local.categories,
            allItems = allItems,
            filteredItems = filtered,
            favoriteItems = favorites,
            favoritePlus = prefs.favoritePlus,
            hiddenPlus = prefs.hiddenPlus,
            hiddenItems = hiddenItems,
            hiddenProfileName = prefs.hiddenProfileName,
            savedHiddenProfiles = local.hiddenProfiles,
            hiddenMatchCount = hiddenMatchCount,
            showHiddenOnly = effectiveShowHidden,
            recentCopies = prefs.recentCopies,
            codeFormat = prefs.codeFormat,
            isOrganicMode = prefs.isOrganicMode,
            autoCopyOnScan = prefs.autoCopyOnScan,
            activeBarcodeItem = activeBarcodeItem,
            barcodeSheetOrganic = transient.sheetOrganicOverride ?: prefs.isOrganicMode,
            lastCopiedKey = transient.lastCopiedKey,
            scanMatchState = transient.scanMatchState,
            totalCatalogCount = (allItems.size - hiddenItems.size).coerceAtLeast(0)
        )
    }

    private fun searchMergedItems(
        items: List<ProduceItem>,
        query: String,
        categoryKey: String
    ): List<ProduceItem> {
        val byCategory = if (categoryKey == ProduceCategory.ALL.name) {
            items
        } else {
            items.filter { it.categoryKey == categoryKey }
        }
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return byCategory

        val normalizedQuery = trimmed.lowercase()
        val digitsOnly = trimmed.filter { it.isDigit() }
        val extracted = UpcBarcodeEngine.extractPluCandidate(trimmed)

        return byCategory.filter { item ->
            if (extracted != null && !item.isCustom && item.plu == extracted.basePlu4) return@filter true
            if (item.name.lowercase().contains(normalizedQuery)) return@filter true
            if (item.variety.lowercase().contains(normalizedQuery)) return@filter true
            if (item.customCategoryName?.lowercase()?.contains(normalizedQuery) == true) return@filter true
            if (item.aliases.any { it.lowercase().contains(normalizedQuery) }) return@filter true
            if (digitsOnly.isNotEmpty()) {
                if (item.conventionalPlu.contains(digitsOnly)) return@filter true
                if (item.organicPlu.contains(digitsOnly)) return@filter true
                if (item.conventionalUpcA.contains(digitsOnly)) return@filter true
                if (item.organicUpcA.contains(digitsOnly)) return@filter true
                if (item.crossRefUpcs.any { it.contains(digitsOnly) }) return@filter true
            }
            false
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQueryFlow.value = query
        val parsed = UpcBarcodeEngine.extractPluCandidate(query)
        if (parsed != null && parsed.isOrganic && !uiState.value.isOrganicMode) {
            setOrganicMode(true)
        }
    }

    fun clearSearch() {
        searchQueryFlow.value = ""
    }

    fun onCategorySelected(categoryKey: String) {
        selectedCategoryKeyFlow.value = categoryKey
    }

    fun setCodeFormat(format: CodeFormat) {
        viewModelScope.launch { preferencesRepository.setCodeFormat(format) }
    }

    fun setOrganicMode(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setOrganicMode(enabled) }
    }

    fun setAutoCopyOnScan(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setAutoCopyOnScan(enabled) }
    }

    fun toggleFavorite(itemKey: String) {
        viewModelScope.launch { preferencesRepository.toggleFavorite(itemKey) }
    }

    fun hideItem(itemKey: String) {
        viewModelScope.launch { preferencesRepository.setHidden(itemKey, hidden = true) }
    }

    fun unhideItem(itemKey: String) {
        viewModelScope.launch { preferencesRepository.setHidden(itemKey, hidden = false) }
    }

    fun unhideAll() {
        showHiddenOnlyFlow.value = false
        viewModelScope.launch { preferencesRepository.unhideAll() }
    }

    fun setShowHiddenOnly(show: Boolean) {
        showHiddenOnlyFlow.value = show
    }

    // --- Hidden Items Profile Sharing & Local Presets ---

    fun updateHiddenProfileName(name: String) {
        viewModelScope.launch { preferencesRepository.setHiddenProfileName(name) }
    }

    fun buildShareProfileMessage(
        profileName: String = uiState.value.hiddenProfileName,
        hiddenKeys: Set<String> = uiState.value.hiddenPlus
    ): String {
        val items = uiState.value.allItems.filter { hiddenKeys.contains(it.itemKey) }
        return HiddenProfileCodec.encodeShareMessage(profileName, items)
    }

    fun saveCurrentHiddenProfile(
        profileName: String,
        onResult: (Result<String>) -> Unit
    ) {
        val cleanName = profileName.trim().ifEmpty { "Hidden Items Profile" }
        val currentHidden = uiState.value.hiddenPlus
        viewModelScope.launch {
            preferencesRepository.setHiddenProfileName(cleanName)
            val existing = uiState.value.savedHiddenProfiles.firstOrNull {
                it.name.equals(cleanName, ignoreCase = true)
            }
            val res = userCatalogRepository.saveHiddenProfile(
                profileId = existing?.id,
                name = cleanName,
                hiddenKeys = currentHidden
            )
            onResult(res)
        }
    }

    fun applySavedHiddenProfile(
        profile: HiddenProfileEntity,
        mergeWithCurrent: Boolean = false
    ) {
        viewModelScope.launch {
            if (mergeWithCurrent) {
                preferencesRepository.mergeHiddenItems(profile.hiddenKeys.toSet(), profile.name)
            } else {
                preferencesRepository.setHiddenItems(profile.hiddenKeys.toSet(), profile.name)
            }
        }
    }

    fun deleteSavedHiddenProfile(
        profileId: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(userCatalogRepository.deleteHiddenProfile(profileId))
        }
    }

    fun importHiddenProfile(
        rawText: String,
        mergeWithCurrent: Boolean,
        saveAsPreset: Boolean,
        onResult: (Result<ParsedHiddenProfile>) -> Unit
    ) {
        val parsed = HiddenProfileCodec.parseSharedText(rawText, uiState.value.allItems)
        if (parsed == null) {
            onResult(
                Result.failure(
                    IllegalArgumentException("Could not find a valid FreshCode profile or PLU codes in that text.")
                )
            )
            return
        }
        viewModelScope.launch {
            if (mergeWithCurrent) {
                preferencesRepository.mergeHiddenItems(parsed.resolvedItemKeys, parsed.name)
            } else {
                preferencesRepository.setHiddenItems(parsed.resolvedItemKeys, parsed.name)
            }
            if (saveAsPreset) {
                val keysToSave = if (mergeWithCurrent) {
                    uiState.value.hiddenPlus + parsed.resolvedItemKeys
                } else {
                    parsed.resolvedItemKeys
                }
                val existing = uiState.value.savedHiddenProfiles.firstOrNull {
                    it.name.equals(parsed.name, ignoreCase = true)
                }
                userCatalogRepository.saveHiddenProfile(
                    profileId = existing?.id,
                    name = parsed.name,
                    hiddenKeys = keysToSave
                )
            }
            onResult(Result.success(parsed))
        }
    }

    // --- Barcode Sheet & Clipboard History ---

    fun openBarcodeSheet(item: ProduceItem, isOrganicOverride: Boolean? = null) {
        activeBarcodeItemKeyFlow.value = item.itemKey to (isOrganicOverride ?: uiState.value.isOrganicMode)
    }

    fun toggleBarcodeSheetOrganic(isOrganic: Boolean) {
        activeBarcodeItemKeyFlow.value = activeBarcodeItemKeyFlow.value?.let { it.first to isOrganic }
    }

    fun closeBarcodeSheet() {
        activeBarcodeItemKeyFlow.value = null
    }

    fun recordCodeCopied(
        item: ProduceItem,
        code: String,
        format: CodeFormat,
        isOrganic: Boolean
    ) {
        val key = "${item.itemKey}_$code"
        lastCopiedKeyFlow.value = key
        copiedBadgeClearJob?.cancel()
        copiedBadgeClearJob = viewModelScope.launch {
            delay(1800)
            if (lastCopiedKeyFlow.value == key) {
                lastCopiedKeyFlow.value = null
            }
        }
        viewModelScope.launch {
            preferencesRepository.recordCopy(
                RecentCopyRecord(
                    plu = item.itemKey,
                    name = "${item.name} — ${item.variety}",
                    code = code,
                    format = format,
                    isOrganic = isOrganic
                )
            )
        }
    }

    fun recordRawCodeCopied(rawCode: String) {
        val key = "raw_$rawCode"
        lastCopiedKeyFlow.value = key
        copiedBadgeClearJob?.cancel()
        copiedBadgeClearJob = viewModelScope.launch {
            delay(1800)
            if (lastCopiedKeyFlow.value == key) {
                lastCopiedKeyFlow.value = null
            }
        }
    }

    fun clearRecentCopies() {
        viewModelScope.launch { preferencesRepository.clearRecentCopies() }
    }

    // --- Custom Categories, Items & Cross-Reference UPCs (Room) ---

    fun saveCustomCategory(
        categoryId: String?,
        name: String,
        badgeIcon: String,
        accentKey: CategoryAccentKey,
        onResult: (Result<String>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(userCatalogRepository.saveCustomCategory(categoryId, name, badgeIcon, accentKey))
        }
    }

    fun deleteCustomCategory(
        categoryId: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(userCatalogRepository.deleteCustomCategory(categoryId))
        }
    }

    fun saveCustomItem(
        itemId: String?,
        name: String,
        variety: String,
        categoryKey: String,
        unit: PricingUnit,
        primaryCode: String,
        crossRefUpcs: List<String>,
        badgeIcon: String,
        imageUri: String,
        organicSupported: Boolean,
        onResult: (Result<String>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(
                userCatalogRepository.saveCustomItem(
                    itemId = itemId,
                    name = name,
                    variety = variety,
                    categoryKey = categoryKey,
                    unit = unit,
                    primaryCode = primaryCode,
                    crossRefUpcs = crossRefUpcs,
                    badgeIcon = badgeIcon,
                    imageUri = imageUri,
                    organicSupported = organicSupported
                )
            )
        }
    }

    fun deleteCustomItem(
        itemId: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val res = userCatalogRepository.deleteCustomItem(itemId)
            if (res.isSuccess && activeBarcodeItemKeyFlow.value?.first == "custom_$itemId") {
                activeBarcodeItemKeyFlow.value = null
            }
            onResult(res)
        }
    }

    fun addCrossRefUpc(
        item: ProduceItem,
        rawNewCode: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        val clean = rawNewCode.filter { it.isDigit() }.take(16)
        if (clean.length !in 4..16) {
            onResult(Result.failure(IllegalArgumentException("Enter a 4 to 16 digit UPC or PLU code.")))
            return
        }
        if (item.crossRefUpcs.contains(clean) || item.plu == clean) {
            onResult(Result.failure(IllegalArgumentException("This code is already linked to ${item.name}.")))
            return
        }
        val updatedRefs = (item.crossRefUpcs + clean).distinct().take(15)
        updateItemRefsAndMedia(item, updatedRefs, item.badgeIcon, item.imageUri, onResult)
    }

    fun removeCrossRefUpc(
        item: ProduceItem,
        upcToRemove: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        val updatedRefs = item.crossRefUpcs.filterNot { it == upcToRemove }
        updateItemRefsAndMedia(item, updatedRefs, item.badgeIcon, item.imageUri, onResult)
    }

    fun updateItemImageAndIcon(
        item: ProduceItem,
        badgeIcon: String,
        imageUri: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        updateItemRefsAndMedia(item, item.crossRefUpcs, badgeIcon, imageUri, onResult)
    }

    private fun updateItemRefsAndMedia(
        item: ProduceItem,
        updatedRefs: List<String>,
        badgeIcon: String,
        imageUri: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val res: Result<Unit> = if (item.isCustom && !item.customDocId.isNullOrBlank()) {
                userCatalogRepository.saveCustomItem(
                    itemId = item.customDocId,
                    name = item.name,
                    variety = item.variety,
                    categoryKey = item.categoryKey,
                    unit = item.unit,
                    primaryCode = item.plu,
                    crossRefUpcs = updatedRefs,
                    badgeIcon = badgeIcon,
                    imageUri = imageUri,
                    organicSupported = item.organicSupported
                ).map { Unit }
            } else {
                val builtInOriginal = ProduceCatalog.findByPlu(item.plu)
                val customIconToSave = if (badgeIcon == builtInOriginal?.badgeIcon) "" else badgeIcon
                userCatalogRepository.saveBuiltInItemCustomization(
                    plu = item.plu,
                    crossRefUpcs = updatedRefs,
                    customBadgeIcon = customIconToSave,
                    customImageUri = imageUri
                )
            }
            onResult(res)
        }
    }

    fun onBarcodeDetected(rawCode: String): ScanMatchState {
        val clean = rawCode.trim()
        val digits = clean.filter { it.isDigit() }
        if (digits.isEmpty()) return ScanMatchState.Idle

        val items = uiState.value.allItems

        val crossRefMatch = items.firstOrNull { item ->
            item.crossRefUpcs.any { ref ->
                ref == digits ||
                    (ref.length in 4..5 && UpcBarcodeEngine.pluToUpcA(ref) == digits) ||
                    (digits.length == 13 && digits.startsWith("0") && ref == digits.substring(1))
            }
        }
        if (crossRefMatch != null) {
            val result = ScanMatchState.Matched(
                rawScannedCode = clean,
                produceItem = crossRefMatch,
                isOrganicMatch = false,
                matchedViaCrossRef = true
            )
            scanMatchStateFlow.value = result
            return result
        }

        val customPrimaryMatch = items.firstOrNull { it.isCustom && it.matchesCode(digits) }
        if (customPrimaryMatch != null) {
            val parsed = UpcBarcodeEngine.extractPluCandidate(digits)
            val result = ScanMatchState.Matched(
                rawScannedCode = clean,
                produceItem = customPrimaryMatch,
                isOrganicMatch = parsed?.isOrganic == true && customPrimaryMatch.organicSupported,
                matchedViaCrossRef = false
            )
            scanMatchStateFlow.value = result
            return result
        }

        val candidate = UpcBarcodeEngine.extractPluCandidate(digits)
        val builtInMatch = candidate?.let { c ->
            items.firstOrNull { !it.isCustom && it.plu == c.basePlu4 }
        }
        val result = if (builtInMatch != null && candidate != null) {
            ScanMatchState.Matched(
                rawScannedCode = clean,
                produceItem = builtInMatch,
                isOrganicMatch = candidate.isOrganic,
                matchedViaCrossRef = false
            )
        } else {
            ScanMatchState.Unlisted(rawScannedCode = clean)
        }
        scanMatchStateFlow.value = result
        return result
    }

    fun resetScan() {
        scanMatchStateFlow.value = ScanMatchState.Idle
    }
}
