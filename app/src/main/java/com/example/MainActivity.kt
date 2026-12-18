package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CodeFormat
import com.example.data.ProduceItem
import com.example.data.RecentCopyRecord
import com.example.ui.AppDestination
import com.example.ui.ProduceViewModel
import com.example.ui.ScanMatchState
import com.example.ui.components.AddEditItemSheet
import com.example.ui.components.HiddenProfileSheet
import com.example.ui.components.ManageCategoriesSheet
import com.example.ui.components.ProduceBarcodeSheet
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.LookupScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.theme.FreshCodeTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FreshCodeTheme {
                FreshCodeApp()
            }
        }
    }
}

@Composable
fun FreshCodeApp(
    viewModel: ProduceViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.LOOKUP) }
    var showAddEditItemSheet by remember { mutableStateOf(false) }
    var editingCustomItem by remember { mutableStateOf<ProduceItem?>(null) }
    var prefilledItemCode by remember { mutableStateOf("") }
    var showManageCategoriesSheet by remember { mutableStateOf(false) }
    var showHiddenProfileSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    fun showFeedback(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    fun copyTextToClipboard(label: String, code: String, feedbackMessage: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, code))
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        showFeedback(feedbackMessage)
    }

    fun readClipboardText(): String? {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = clipboard.primaryClip
        if (clip == null || clip.itemCount == 0) return null
        return clip.getItemAt(0).coerceToText(context)?.toString()?.trim()
    }

    fun shareTextViaAndroidSheet(subject: String, body: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        val chooser = Intent.createChooser(sendIntent, subject)
        runCatching {
            context.startActivity(chooser)
        }.onFailure {
            copyTextToClipboard(subject, body, "Copied profile to clipboard")
        }
    }

    fun handleCopyProduce(
        item: ProduceItem,
        code: String,
        format: CodeFormat,
        isOrganic: Boolean
    ) {
        viewModel.recordCodeCopied(item, code, format, isOrganic)
        val prefix = if (isOrganic) "Organic " else ""
        copyTextToClipboard(
            label = "${prefix}${item.name} ${format.label}",
            code = code,
            feedbackMessage = "Copied $code · $prefix${item.name}"
        )
    }

    fun handleCopyRecent(record: RecentCopyRecord) {
        val matchedItem = uiState.allItems.firstOrNull {
            it.itemKey == record.plu || it.plu == record.plu
        }
        if (matchedItem != null) {
            handleCopyProduce(matchedItem, record.code, record.format, record.isOrganic)
        } else {
            viewModel.recordRawCodeCopied(record.code)
            copyTextToClipboard("Produce Code", record.code, "Copied ${record.code}")
        }
    }

    fun handleToggleHidden(item: ProduceItem, hide: Boolean) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        if (hide) {
            viewModel.hideItem(item.itemKey)
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val result = snackbarHostState.showSnackbar(
                    message = "Hid ${item.name} (${item.variety})",
                    actionLabel = context.getString(R.string.action_undo),
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    viewModel.unhideItem(item.itemKey)
                }
            }
        } else {
            viewModel.unhideItem(item.itemKey)
            showFeedback("Restored ${item.name}")
        }
    }

    fun handleUnhideAll() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        viewModel.unhideAll()
        showFeedback("Restored all hidden produce")
    }

    fun openNewItemEditor(prefillCode: String = "") {
        editingCustomItem = null
        prefilledItemCode = prefillCode
        showAddEditItemSheet = true
    }

    // Handle system back on secondary tabs
    BackHandler(enabled = currentDestination != AppDestination.LOOKUP) {
        currentDestination = AppDestination.LOOKUP
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 680.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if (currentDestination == AppDestination.LOOKUP) {
                    ExtendedFloatingActionButton(
                        onClick = { openNewItemEditor() },
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null
                            )
                        },
                        text = { Text(stringResource(R.string.action_add_item)) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_add_item")
                    )
                }
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentDestination == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentDestination = dest },
                                icon = {
                                    Icon(
                                        imageVector = destinationIcon(dest, selected),
                                        contentDescription = stringResource(destinationLabelRes(dest))
                                    )
                                },
                                label = { Text(stringResource(destinationLabelRes(dest))) },
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentDestination == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentDestination = dest },
                                icon = {
                                    Icon(
                                        imageVector = destinationIcon(dest, selected),
                                        contentDescription = stringResource(destinationLabelRes(dest))
                                    )
                                },
                                label = { Text(stringResource(destinationLabelRes(dest))) },
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 960.dp)

                    when (currentDestination) {
                        AppDestination.LOOKUP -> {
                            LookupScreen(
                                uiState = uiState,
                                onSearchChange = viewModel::onSearchQueryChange,
                                onClearSearch = viewModel::clearSearch,
                                onPasteLookupClick = {
                                    val pasted = readClipboardText()
                                    if (pasted.isNullOrBlank()) {
                                        showFeedback(context.getString(R.string.clipboard_empty_msg))
                                    } else {
                                        viewModel.onSearchQueryChange(pasted)
                                    }
                                },
                                onCategorySelect = viewModel::onCategorySelected,
                                onOpenManageCategories = { showManageCategoriesSheet = true },
                                onOpenAddItem = { prefill -> openNewItemEditor(prefill) },
                                onFormatChange = viewModel::setCodeFormat,
                                onOrganicToggle = viewModel::setOrganicMode,
                                onCopyItem = { item ->
                                    val code = item.activeCode(uiState.codeFormat, uiState.isOrganicMode)
                                    handleCopyProduce(item, code, uiState.codeFormat, uiState.isOrganicMode)
                                },
                                onCopyRecent = ::handleCopyRecent,
                                onShowBarcode = { item -> viewModel.openBarcodeSheet(item) },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onToggleHidden = ::handleToggleHidden,
                                onToggleShowHiddenOnly = viewModel::setShowHiddenOnly,
                                onUnhideAll = ::handleUnhideAll,
                                onOpenHiddenProfileSheet = { showHiddenProfileSheet = true },
                                onOpenScanner = { currentDestination = AppDestination.SCAN },
                                modifier = contentModifier
                            )
                        }

                        AppDestination.SCAN -> {
                            ScannerScreen(
                                scanMatchState = uiState.scanMatchState,
                                autoCopyOnScan = uiState.autoCopyOnScan,
                                lastCopiedKey = uiState.lastCopiedKey,
                                onAutoCopyToggle = viewModel::setAutoCopyOnScan,
                                onCodeScanned = { rawCode ->
                                    val result = viewModel.onBarcodeDetected(rawCode)
                                    if (uiState.autoCopyOnScan) {
                                        when (result) {
                                            is ScanMatchState.Matched -> {
                                                val code = result.produceItem.activeCode(
                                                    uiState.codeFormat,
                                                    result.isOrganicMatch
                                                )
                                                handleCopyProduce(
                                                    result.produceItem,
                                                    code,
                                                    uiState.codeFormat,
                                                    result.isOrganicMatch
                                                )
                                            }

                                            is ScanMatchState.Unlisted -> {
                                                viewModel.recordRawCodeCopied(result.rawScannedCode)
                                                copyTextToClipboard(
                                                    label = "Scanned UPC",
                                                    code = result.rawScannedCode,
                                                    feedbackMessage = "Copied ${result.rawScannedCode}"
                                                )
                                            }

                                            ScanMatchState.Idle -> Unit
                                        }
                                    }
                                },
                                onResetScan = viewModel::resetScan,
                                onPasteFromClipboard = ::readClipboardText,
                                onCopyProduceCode = ::handleCopyProduce,
                                onCopyRawCode = { raw ->
                                    viewModel.recordRawCodeCopied(raw)
                                    copyTextToClipboard("Scanned UPC", raw, "Copied $raw")
                                },
                                onShowBarcode = { item, organic ->
                                    viewModel.openBarcodeSheet(item, organic)
                                },
                                onAddNewItemWithCode = { code ->
                                    openNewItemEditor(code)
                                },
                                modifier = contentModifier
                            )
                        }

                        AppDestination.SAVED -> {
                            FavoritesScreen(
                                uiState = uiState,
                                onOpenHiddenProfileSheet = { showHiddenProfileSheet = true },
                                onOpenAddItem = { openNewItemEditor() },
                                onOpenManageCategories = { showManageCategoriesSheet = true },
                                onFormatChange = viewModel::setCodeFormat,
                                onOrganicToggle = viewModel::setOrganicMode,
                                onCopyItem = { item ->
                                    val code = item.activeCode(uiState.codeFormat, uiState.isOrganicMode)
                                    handleCopyProduce(item, code, uiState.codeFormat, uiState.isOrganicMode)
                                },
                                onCopyRecent = ::handleCopyRecent,
                                onClearRecent = viewModel::clearRecentCopies,
                                onShowBarcode = { item -> viewModel.openBarcodeSheet(item) },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onToggleHidden = ::handleToggleHidden,
                                onUnhideAll = ::handleUnhideAll,
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }
        }
    }

    // High-contrast Scannable Barcode, Cross-Reference UPC & Image Sheet
    val barcodeItem = uiState.activeBarcodeItem
    if (barcodeItem != null) {
        val isBarcodeItemHidden = uiState.hiddenPlus.contains(barcodeItem.itemKey)
        ProduceBarcodeSheet(
            item = barcodeItem,
            isOrganic = uiState.barcodeSheetOrganic,
            isFavorite = uiState.favoritePlus.contains(barcodeItem.itemKey),
            isHidden = isBarcodeItemHidden,
            lastCopiedKey = uiState.lastCopiedKey,
            onOrganicChange = viewModel::toggleBarcodeSheetOrganic,
            onToggleFavorite = { viewModel.toggleFavorite(barcodeItem.itemKey) },
            onToggleHidden = { handleToggleHidden(barcodeItem, !isBarcodeItemHidden) },
            onEditCustomItem = if (barcodeItem.isCustom) {
                {
                    viewModel.closeBarcodeSheet()
                    editingCustomItem = barcodeItem
                    prefilledItemCode = ""
                    showAddEditItemSheet = true
                }
            } else {
                null
            },
            onAddCrossRefUpc = { rawCode ->
                viewModel.addCrossRefUpc(barcodeItem, rawCode) { result ->
                    result.onSuccess { showFeedback("Added cross-reference UPC") }
                        .onFailure { err -> showFeedback(err.message ?: "Failed to add code") }
                }
            },
            onRemoveCrossRefUpc = { upc ->
                viewModel.removeCrossRefUpc(barcodeItem, upc) { result ->
                    result.onSuccess { showFeedback("Removed cross-reference UPC") }
                        .onFailure { err -> showFeedback(err.message ?: "Failed to remove code") }
                }
            },
            onUpdateMedia = { badgeIcon, imageUri ->
                viewModel.updateItemImageAndIcon(barcodeItem, badgeIcon, imageUri) { result ->
                    result.onSuccess { showFeedback("Updated item image") }
                        .onFailure { err -> showFeedback(err.message ?: "Failed to update image") }
                }
            },
            onPasteFromClipboard = ::readClipboardText,
            onCopyCode = ::handleCopyProduce,
            onDismiss = viewModel::closeBarcodeSheet
        )
    }

    // Add / Edit Custom Item Modal Sheet
    if (showAddEditItemSheet) {
        AddEditItemSheet(
            editingItem = editingCustomItem,
            prefilledCode = prefilledItemCode,
            categoryOptions = uiState.categoryOptions,
            onPasteFromClipboard = ::readClipboardText,
            onOpenNewCategory = { showManageCategoriesSheet = true },
            onSave = { itemId, name, variety, categoryKey, unit, primaryCode, crossRefUpcs, badgeIcon, imageUri, organicSupported ->
                viewModel.saveCustomItem(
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
                ) { result ->
                    result.onSuccess {
                        showAddEditItemSheet = false
                        editingCustomItem = null
                        prefilledItemCode = ""
                        showFeedback(if (itemId == null) "Added $name" else "Updated $name")
                    }.onFailure { err ->
                        showFeedback(err.message ?: "Failed to save item")
                    }
                }
            },
            onDelete = if (editingCustomItem?.customDocId != null) {
                { docId ->
                    val deletedName = editingCustomItem?.name ?: "item"
                    viewModel.deleteCustomItem(docId) { result ->
                        result.onSuccess {
                            showAddEditItemSheet = false
                            editingCustomItem = null
                            showFeedback("Deleted $deletedName")
                        }.onFailure { err ->
                            showFeedback(err.message ?: "Failed to delete item")
                        }
                    }
                }
            } else {
                null
            },
            onDismiss = {
                showAddEditItemSheet = false
                editingCustomItem = null
                prefilledItemCode = ""
            }
        )
    }

    // Add / Manage Custom Categories Modal Sheet
    if (showManageCategoriesSheet) {
        ManageCategoriesSheet(
            customCategories = uiState.customCategories,
            onSaveCategory = { name, badgeIcon, accentKey ->
                viewModel.saveCustomCategory(
                    categoryId = null,
                    name = name,
                    badgeIcon = badgeIcon,
                    accentKey = accentKey
                ) { result ->
                    result.onSuccess { showFeedback("Created category \"$name\"") }
                        .onFailure { err -> showFeedback(err.message ?: "Failed to create category") }
                }
            },
            onDeleteCategory = { categoryId ->
                viewModel.deleteCustomCategory(categoryId) { result ->
                    result.onSuccess { showFeedback("Deleted category") }
                        .onFailure { err -> showFeedback(err.message ?: "Failed to delete category") }
                }
            },
            onDismiss = { showManageCategoriesSheet = false }
        )
    }

    // Share / Save / Import Hidden Items Profile Modal Sheet
    if (showHiddenProfileSheet) {
        HiddenProfileSheet(
            activeProfileName = uiState.hiddenProfileName,
            hiddenItems = uiState.hiddenItems,
            allCatalogItems = uiState.allItems,
            savedProfiles = uiState.savedHiddenProfiles,
            onShareProfile = { profileName, hiddenKeys ->
                viewModel.updateHiddenProfileName(profileName)
                val shareMessage = viewModel.buildShareProfileMessage(profileName, hiddenKeys)
                shareTextViaAndroidSheet(
                    subject = "FreshCode Hidden Profile: $profileName",
                    body = shareMessage
                )
            },
            onCopyProfile = { profileName, hiddenKeys ->
                viewModel.updateHiddenProfileName(profileName)
                val shareMessage = viewModel.buildShareProfileMessage(profileName, hiddenKeys)
                copyTextToClipboard(
                    label = "FreshCode Hidden Profile",
                    code = shareMessage,
                    feedbackMessage = "Copied hidden profile \"$profileName\""
                )
            },
            onSaveCurrentProfile = { profileName ->
                viewModel.saveCurrentHiddenProfile(profileName) { result ->
                    result.onSuccess { showFeedback("Saved profile \"$profileName\"") }
                        .onFailure { err -> showFeedback(err.message ?: "Failed to save profile") }
                }
            },
            onApplySavedProfile = { profile, merge ->
                viewModel.applySavedHiddenProfile(profile, merge)
                showHiddenProfileSheet = false
                showFeedback("Applied \"${profile.name}\" (${profile.hiddenKeys.size} hidden)")
            },
            onDeleteSavedProfile = { profileId ->
                viewModel.deleteSavedHiddenProfile(profileId) { result ->
                    result.onSuccess { showFeedback("Deleted saved profile") }
                        .onFailure { err -> showFeedback(err.message ?: "Failed to delete profile") }
                }
            },
            onPasteFromClipboard = ::readClipboardText,
            onImportProfile = { rawText, mergeWithCurrent, saveAsPreset ->
                viewModel.importHiddenProfile(rawText, mergeWithCurrent, saveAsPreset) { result ->
                    result.onSuccess { parsed ->
                        showHiddenProfileSheet = false
                        val modeLabel = if (mergeWithCurrent) "Merged" else "Applied"
                        showFeedback("$modeLabel \"${parsed.name}\" (${parsed.resolvedItemKeys.size} hidden items)")
                    }.onFailure { err ->
                        showFeedback(err.message ?: "Failed to import profile")
                    }
                }
            },
            onDismiss = { showHiddenProfileSheet = false }
        )
    }
}

private fun destinationIcon(dest: AppDestination, selected: Boolean) = when (dest) {
    AppDestination.LOOKUP -> if (selected) Icons.Rounded.Search else Icons.Outlined.Search
    AppDestination.SCAN -> if (selected) Icons.Rounded.QrCodeScanner else Icons.Outlined.QrCodeScanner
    AppDestination.SAVED -> if (selected) Icons.Rounded.Bookmarks else Icons.Outlined.Bookmarks
}

private fun destinationLabelRes(dest: AppDestination) = when (dest) {
    AppDestination.LOOKUP -> R.string.nav_lookup
    AppDestination.SCAN -> R.string.nav_scan
    AppDestination.SAVED -> R.string.nav_saved
}
