package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPasteSearch
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CategoryFilterOption
import com.example.data.CodeFormat
import com.example.data.ProduceCategory
import com.example.data.ProduceItem
import com.example.data.RecentCopyRecord
import com.example.ui.ProduceUiState
import com.example.ui.components.ProduceCard
import com.example.ui.theme.CodeDisplaySmall
import com.example.ui.theme.LocalFreshCodeColors

@Composable
fun LookupScreen(
    uiState: ProduceUiState,
    onSearchChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onPasteLookupClick: () -> Unit,
    onCategorySelect: (String) -> Unit,
    onOpenManageCategories: () -> Unit,
    onOpenAddItem: (prefilledCode: String) -> Unit,
    onFormatChange: (CodeFormat) -> Unit,
    onOrganicToggle: (Boolean) -> Unit,
    onCopyItem: (ProduceItem) -> Unit,
    onCopyRecent: (RecentCopyRecord) -> Unit,
    onShowBarcode: (ProduceItem) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleHidden: (ProduceItem, Boolean) -> Unit,
    onToggleShowHiddenOnly: (Boolean) -> Unit,
    onUnhideAll: () -> Unit,
    onOpenHiddenProfileSheet: () -> Unit,
    onOpenScanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val selectedCategoryOption = uiState.categoryOptions.firstOrNull {
        it.key == uiState.selectedCategoryKey
    }
    val selectedCategoryLabel = selectedCategoryOption?.label ?: ProduceCategory.ALL.label
    val isAllCategory = uiState.selectedCategoryKey == ProduceCategory.ALL.name

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 680.dp

        Column(modifier = Modifier.fillMaxSize()) {
            // Sticky top search & format bar for instant checkout/inventory speed
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_produce_input"),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = onClearSearch,
                                    modifier = Modifier.testTag("clear_search_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.action_clear_search)
                                    )
                                }
                            }
                            IconButton(
                                onClick = onPasteLookupClick,
                                modifier = Modifier.testTag("paste_lookup_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentPasteSearch,
                                    contentDescription = stringResource(R.string.action_paste_lookup),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = onOpenScanner,
                                modifier = Modifier.testTag("quick_scan_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.QrCodeScanner,
                                    contentDescription = stringResource(R.string.nav_scan),
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = LocalFreshCodeColors.current.subtleBorder
                    )
                )

                // Quick format & organic controls
                FormatAndOrganicBar(
                    selectedFormat = uiState.codeFormat,
                    isOrganicMode = uiState.isOrganicMode,
                    onFormatChange = onFormatChange,
                    onOrganicToggle = onOrganicToggle
                )
            }

            if (isWide) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (uiState.searchQuery.isBlank() &&
                        isAllCategory &&
                        !uiState.showHiddenOnly
                    ) {
                        item(span = { GridItemSpan(2) }) {
                            FreshHeroBanner(
                                totalCount = uiState.totalCatalogCount,
                                onOpenScanner = onOpenScanner
                            )
                        }
                    }

                    item(span = { GridItemSpan(2) }) {
                        CategoryFilterStrip(
                            categoryOptions = uiState.categoryOptions,
                            selectedCategoryKey = uiState.selectedCategoryKey,
                            onCategorySelect = onCategorySelect,
                            onOpenManageCategories = onOpenManageCategories
                        )
                    }

                    if (uiState.showHiddenOnly) {
                        item(span = { GridItemSpan(2) }) {
                            HiddenModeBanner(
                                hiddenCount = uiState.hiddenItems.size,
                                onShareProfile = onOpenHiddenProfileSheet,
                                onUnhideAll = onUnhideAll,
                                onExitHiddenMode = { onToggleShowHiddenOnly(false) }
                            )
                        }
                    } else if (uiState.recentCopies.isNotEmpty() && uiState.searchQuery.isBlank()) {
                        item(span = { GridItemSpan(2) }) {
                            RecentCopiesStrip(
                                recents = uiState.recentCopies.take(8),
                                onCopyRecent = onCopyRecent
                            )
                        }
                    }

                    item(span = { GridItemSpan(2) }) {
                        CatalogCountHeader(
                            count = uiState.filteredItems.size,
                            categoryLabel = selectedCategoryLabel,
                            isAllCategory = isAllCategory,
                            isOrganic = uiState.isOrganicMode,
                            hiddenCount = uiState.hiddenItems.size,
                            showHiddenOnly = uiState.showHiddenOnly,
                            onToggleShowHiddenOnly = onToggleShowHiddenOnly
                        )
                    }

                    if (uiState.filteredItems.isEmpty()) {
                        item(span = { GridItemSpan(2) }) {
                            SearchEmptyState(
                                query = uiState.searchQuery,
                                hiddenMatchCount = if (uiState.showHiddenOnly) 0 else uiState.hiddenMatchCount,
                                onClear = onClearSearch,
                                onShowHidden = { onToggleShowHiddenOnly(true) },
                                onAddCustomItem = {
                                    onOpenAddItem(uiState.searchQuery.filter { it.isDigit() }.take(16))
                                }
                            )
                        }
                    } else {
                        items(
                            items = uiState.filteredItems,
                            key = { it.itemKey }
                        ) { item ->
                            val activeCode = item.activeCode(uiState.codeFormat, uiState.isOrganicMode)
                            val isHidden = uiState.hiddenPlus.contains(item.itemKey)
                            ProduceCard(
                                item = item,
                                codeFormat = uiState.codeFormat,
                                isOrganic = uiState.isOrganicMode,
                                isFavorite = uiState.favoritePlus.contains(item.itemKey),
                                isHidden = isHidden,
                                isRecentlyCopied = uiState.lastCopiedKey == "${item.itemKey}_$activeCode",
                                onCopyClick = { onCopyItem(item) },
                                onShowBarcodeClick = { onShowBarcode(item) },
                                onToggleFavorite = { onToggleFavorite(item.itemKey) },
                                onToggleHidden = { onToggleHidden(item, !isHidden) }
                            )
                        }

                        if (!uiState.showHiddenOnly &&
                            uiState.hiddenMatchCount > 0 &&
                            uiState.searchQuery.isNotBlank()
                        ) {
                            item(span = { GridItemSpan(2) }) {
                                HiddenMatchesHintCard(
                                    count = uiState.hiddenMatchCount,
                                    onShowHidden = { onToggleShowHiddenOnly(true) }
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (uiState.searchQuery.isBlank() &&
                        isAllCategory &&
                        !uiState.showHiddenOnly
                    ) {
                        item(key = "hero_banner") {
                            FreshHeroBanner(
                                totalCount = uiState.totalCatalogCount,
                                onOpenScanner = onOpenScanner
                            )
                        }
                    }

                    item(key = "category_strip") {
                        CategoryFilterStrip(
                            categoryOptions = uiState.categoryOptions,
                            selectedCategoryKey = uiState.selectedCategoryKey,
                            onCategorySelect = onCategorySelect,
                            onOpenManageCategories = onOpenManageCategories
                        )
                    }

                    if (uiState.showHiddenOnly) {
                        item(key = "hidden_mode_banner") {
                            HiddenModeBanner(
                                hiddenCount = uiState.hiddenItems.size,
                                onShareProfile = onOpenHiddenProfileSheet,
                                onUnhideAll = onUnhideAll,
                                onExitHiddenMode = { onToggleShowHiddenOnly(false) }
                            )
                        }
                    } else if (uiState.recentCopies.isNotEmpty() && uiState.searchQuery.isBlank()) {
                        item(key = "recent_strip") {
                            RecentCopiesStrip(
                                recents = uiState.recentCopies.take(8),
                                onCopyRecent = onCopyRecent
                            )
                        }
                    }

                    item(key = "count_header") {
                        CatalogCountHeader(
                            count = uiState.filteredItems.size,
                            categoryLabel = selectedCategoryLabel,
                            isAllCategory = isAllCategory,
                            isOrganic = uiState.isOrganicMode,
                            hiddenCount = uiState.hiddenItems.size,
                            showHiddenOnly = uiState.showHiddenOnly,
                            onToggleShowHiddenOnly = onToggleShowHiddenOnly
                        )
                    }

                    if (uiState.filteredItems.isEmpty()) {
                        item(key = "search_empty") {
                            SearchEmptyState(
                                query = uiState.searchQuery,
                                hiddenMatchCount = if (uiState.showHiddenOnly) 0 else uiState.hiddenMatchCount,
                                onClear = onClearSearch,
                                onShowHidden = { onToggleShowHiddenOnly(true) },
                                onAddCustomItem = {
                                    onOpenAddItem(uiState.searchQuery.filter { it.isDigit() }.take(16))
                                }
                            )
                        }
                    } else {
                        items(
                            items = uiState.filteredItems,
                            key = { it.itemKey }
                        ) { item ->
                            val activeCode = item.activeCode(uiState.codeFormat, uiState.isOrganicMode)
                            val isHidden = uiState.hiddenPlus.contains(item.itemKey)
                            ProduceCard(
                                item = item,
                                codeFormat = uiState.codeFormat,
                                isOrganic = uiState.isOrganicMode,
                                isFavorite = uiState.favoritePlus.contains(item.itemKey),
                                isHidden = isHidden,
                                isRecentlyCopied = uiState.lastCopiedKey == "${item.itemKey}_$activeCode",
                                onCopyClick = { onCopyItem(item) },
                                onShowBarcodeClick = { onShowBarcode(item) },
                                onToggleFavorite = { onToggleFavorite(item.itemKey) },
                                onToggleHidden = { onToggleHidden(item, !isHidden) }
                            )
                        }

                        if (!uiState.showHiddenOnly &&
                            uiState.hiddenMatchCount > 0 &&
                            uiState.searchQuery.isNotBlank()
                        ) {
                            item(key = "hidden_matches_hint") {
                                HiddenMatchesHintCard(
                                    count = uiState.hiddenMatchCount,
                                    onShowHidden = { onToggleShowHiddenOnly(true) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FreshHeroBanner(
    totalCount: Int,
    onOpenScanner: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(132.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onOpenScanner)
            .testTag("hero_banner_card"),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, LocalFreshCodeColors.current.subtleBorder)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_produce_banner_1797433168246),
                contentDescription = "Fresh fruits and vegetables illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to Color(0xF5F7F6F1),
                            0.58f to Color(0xE8F7F6F1),
                            0.85f to Color(0x201B5E3F),
                            1.0f to Color.Transparent
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth(0.68f)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF1B5E3F)
                ) {
                    Text(
                        text = "$totalCount PRODUCE CODES",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF7F6F1),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFF141E18)
                )
                Text(
                    text = "Tap any item to view barcode, add cross-ref UPCs, or 1-tap copy",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF3A4940),
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
fun FormatAndOrganicBar(
    selectedFormat: CodeFormat,
    isOrganicMode: Boolean,
    onFormatChange: (CodeFormat) -> Unit,
    onOrganicToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalFreshCodeColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterChip(
            selected = selectedFormat == CodeFormat.UPC_A,
            onClick = { onFormatChange(CodeFormat.UPC_A) },
            label = { Text(stringResource(R.string.format_upc)) },
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("format_upc_chip")
        )
        FilterChip(
            selected = selectedFormat == CodeFormat.PLU,
            onClick = { onFormatChange(CodeFormat.PLU) },
            label = { Text(stringResource(R.string.format_plu)) },
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("format_plu_chip")
        )
        Spacer(modifier = Modifier.weight(1f))
        FilterChip(
            selected = isOrganicMode,
            onClick = { onOrganicToggle(!isOrganicMode) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Eco,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            },
            label = { Text(stringResource(R.string.mode_organic)) },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = ext.organicBadgeBg,
                selectedLabelColor = ext.organicBadgeContent,
                selectedLeadingIconColor = ext.organicBadgeContent
            ),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("organic_toggle_chip")
        )
    }
}

@Composable
private fun CategoryFilterStrip(
    categoryOptions: List<CategoryFilterOption>,
    selectedCategoryKey: String,
    onCategorySelect: (String) -> Unit,
    onOpenManageCategories: () -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(categoryOptions, key = { it.key }) { option ->
            FilterChip(
                selected = selectedCategoryKey == option.key,
                onClick = { onCategorySelect(option.key) },
                label = {
                    Text(
                        if (!option.badgeIcon.isNullOrBlank()) {
                            "${option.badgeIcon} ${option.label}"
                        } else {
                            option.label
                        }
                    )
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("category_chip_${option.key.lowercase()}")
            )
        }
        item(key = "add_category_chip") {
            FilterChip(
                selected = false,
                onClick = onOpenManageCategories,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text(stringResource(R.string.action_add_category)) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("add_category_chip")
            )
        }
    }
}

@Composable
private fun HiddenModeBanner(
    hiddenCount: Int,
    onShareProfile: () -> Unit,
    onUnhideAll: () -> Unit,
    onExitHiddenMode: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hidden_mode_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.VisibilityOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "${stringResource(R.string.hidden_mode_banner)} ($hiddenCount)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onShareProfile,
                    modifier = Modifier.testTag("lookup_share_hidden_profile_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.action_share_profile),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                TextButton(
                    onClick = onUnhideAll,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("lookup_unhide_all_button")
                ) {
                    Text(stringResource(R.string.action_unhide_all))
                }
                IconButton(
                    onClick = onExitHiddenMode,
                    modifier = Modifier.testTag("exit_hidden_mode_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.close_label),
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun HiddenMatchesHintCard(
    count: Int,
    onShowHidden: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, LocalFreshCodeColors.current.subtleBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onShowHidden)
            .testTag("hidden_matches_hint_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.VisibilityOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (count == 1) "1 hidden item also matched" else "$count hidden items also matched",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "View",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun RecentCopiesStrip(
    recents: List<RecentCopyRecord>,
    onCopyRecent: (RecentCopyRecord) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(R.string.recent_copies_title),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(
                items = recents,
                key = { "${it.plu}_${it.code}" }
            ) { record ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, LocalFreshCodeColors.current.subtleBorder),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onCopyRecent(record) }
                        .testTag("recent_chip_${record.code}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column {
                            Text(
                                text = record.name.substringBefore(" —"),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = record.code,
                                style = CodeDisplaySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.action_copy_code),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogCountHeader(
    count: Int,
    categoryLabel: String,
    isAllCategory: Boolean,
    isOrganic: Boolean,
    hiddenCount: Int,
    showHiddenOnly: Boolean,
    onToggleShowHiddenOnly: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = when {
                    showHiddenOnly -> stringResource(R.string.hidden_items_title)
                    isAllCategory -> "Produce Directory"
                    else -> categoryLabel
                },
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (isOrganic) "$count organic codes" else "$count items",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (hiddenCount > 0) {
            FilterChip(
                selected = showHiddenOnly,
                onClick = { onToggleShowHiddenOnly(!showHiddenOnly) },
                leadingIcon = {
                    Icon(
                        imageVector = if (showHiddenOnly) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = {
                    Text(stringResource(R.string.hidden_filter_label, hiddenCount))
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("toggle_hidden_filter_chip")
            )
        }
    }
}

@Composable
private fun SearchEmptyState(
    query: String,
    hiddenMatchCount: Int,
    onClear: () -> Unit,
    onShowHidden: () -> Unit,
    onAddCustomItem: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, LocalFreshCodeColors.current.subtleBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (hiddenMatchCount > 0) Icons.Rounded.VisibilityOff else Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = if (hiddenMatchCount > 0) {
                    stringResource(R.string.hidden_empty_note)
                } else {
                    stringResource(R.string.search_empty_title)
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = when {
                    hiddenMatchCount > 0 -> "Tap below to view and unhide hidden items."
                    query.isNotBlank() -> "No item matched \"$query\". You can add it as a custom item or clear your search."
                    else -> "No items in this category yet. Tap Add Item to create one."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (hiddenMatchCount > 0) {
                    FilterChip(
                        selected = true,
                        onClick = onShowHidden,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(stringResource(R.string.hidden_filter_label, hiddenMatchCount)) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("empty_show_hidden_chip")
                    )
                }
                FilterChip(
                    selected = hiddenMatchCount == 0,
                    onClick = onAddCustomItem,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(stringResource(R.string.action_add_item)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("empty_add_item_chip")
                )
                if (query.isNotBlank()) {
                    FilterChip(
                        selected = false,
                        onClick = onClear,
                        label = { Text(stringResource(R.string.action_clear_search)) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }
    }
}
