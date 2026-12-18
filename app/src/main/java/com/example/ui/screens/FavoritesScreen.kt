package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CodeFormat
import com.example.data.ProduceCatalog
import com.example.data.ProduceItem
import com.example.data.RecentCopyRecord
import com.example.ui.ProduceUiState
import com.example.ui.components.ProduceCard
import com.example.ui.components.ProduceThumbnail
import com.example.ui.components.accentPairForKey
import com.example.ui.components.categoryAccentPair
import com.example.ui.theme.CodeDisplaySmall
import com.example.ui.theme.LocalFreshCodeColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FavoritesScreen(
    uiState: ProduceUiState,
    onOpenHiddenProfileSheet: () -> Unit,
    onOpenAddItem: () -> Unit,
    onOpenManageCategories: () -> Unit,
    onFormatChange: (CodeFormat) -> Unit,
    onOrganicToggle: (Boolean) -> Unit,
    onCopyItem: (ProduceItem) -> Unit,
    onCopyRecent: (RecentCopyRecord) -> Unit,
    onClearRecent: () -> Unit,
    onShowBarcode: (ProduceItem) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleHidden: (ProduceItem, Boolean) -> Unit,
    onUnhideAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleStaples = ProduceCatalog.popularStaples
        .filterNot { uiState.hiddenPlus.contains(it.itemKey) }
        .take(6)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "saved_header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.favorites_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )

                // Hidden Profile Sharing & Catalog Tools Card (No account required)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, LocalFreshCodeColors.current.subtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VisibilityOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column {
                                    Text(
                                        text = uiState.hiddenProfileName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${uiState.hiddenItems.size} hidden · ${uiState.savedHiddenProfiles.size} saved profiles",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Button(
                                onClick = onOpenHiddenProfileSheet,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("open_hidden_profile_button"),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Share / Import")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = onOpenAddItem,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("saved_add_item_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.action_add_item))
                            }
                            OutlinedButton(
                                onClick = onOpenManageCategories,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("saved_manage_categories_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Category,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.action_manage_categories))
                            }
                        }
                    }
                }

                FormatAndOrganicBar(
                    selectedFormat = uiState.codeFormat,
                    isOrganicMode = uiState.isOrganicMode,
                    onFormatChange = onFormatChange,
                    onOrganicToggle = onOrganicToggle
                )
            }
        }

        if (uiState.favoriteItems.isEmpty()) {
            item(key = "favorites_empty") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, LocalFreshCodeColors.current.subtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_favorites_1797433166704),
                            contentDescription = "Empty market basket illustration",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .height(148.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Text(
                            text = stringResource(R.string.favorites_empty_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.favorites_empty_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        if (visibleStaples.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Quick-pin everyday staples:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                visibleStaples.forEach { staple ->
                                    AssistChip(
                                        onClick = { onToggleFavorite(staple.itemKey) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.Add,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = { Text("${staple.badgeIcon} ${staple.name} (${staple.plu})") },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("quick_pin_${staple.itemKey}")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            items(
                items = uiState.favoriteItems,
                key = { "fav_${it.itemKey}" }
            ) { item ->
                val activeCode = item.activeCode(uiState.codeFormat, uiState.isOrganicMode)
                ProduceCard(
                    item = item,
                    codeFormat = uiState.codeFormat,
                    isOrganic = uiState.isOrganicMode,
                    isFavorite = true,
                    isHidden = false,
                    isRecentlyCopied = uiState.lastCopiedKey == "${item.itemKey}_$activeCode",
                    onCopyClick = { onCopyItem(item) },
                    onShowBarcodeClick = { onShowBarcode(item) },
                    onToggleFavorite = { onToggleFavorite(item.itemKey) },
                    onToggleHidden = { onToggleHidden(item, true) }
                )
            }
        }

        // Hidden Produce Management Section
        if (uiState.hiddenItems.isNotEmpty()) {
            item(key = "hidden_section_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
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
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "${stringResource(R.string.hidden_items_title)} (${uiState.hiddenItems.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenHiddenProfileSheet,
                            modifier = Modifier.testTag("saved_share_hidden_profile_button")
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
                                .testTag("saved_unhide_all_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.action_unhide_all))
                        }
                    }
                }
            }

            items(
                items = uiState.hiddenItems,
                key = { "hidden_${it.itemKey}" }
            ) { item ->
                val (_, containerColor) = item.customAccentKey?.let { accentPairForKey(it) }
                    ?: categoryAccentPair(item.category)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, LocalFreshCodeColors.current.subtleBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("saved_hidden_item_${item.itemKey}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            ProduceThumbnail(
                                badgeIcon = item.badgeIcon,
                                imageUri = item.imageUri,
                                containerColor = containerColor,
                                contentDescription = item.name,
                                size = 38.dp,
                                cornerRadius = 10.dp,
                                dimmed = true
                            )
                            Column {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${item.variety} · ${if (item.isShortPlu) "PLU" else "Code"} ${item.activePlu(uiState.isOrganicMode)}",
                                    style = CodeDisplaySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        FilledTonalButton(
                            onClick = { onToggleHidden(item, false) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("saved_unhide_btn_${item.itemKey}"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.action_unhide_short))
                        }
                    }
                }
            }
        }

        // Recent Copy History Section
        if (uiState.recentCopies.isNotEmpty()) {
            item(key = "history_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.recent_copies_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(
                        onClick = onClearRecent,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("clear_recent_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Clear")
                    }
                }
            }

            items(
                items = uiState.recentCopies,
                key = { "hist_${it.plu}_${it.code}" }
            ) { record ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, LocalFreshCodeColors.current.subtleBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onCopyRecent(record) }
                        .testTag("history_item_${record.code}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = record.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${record.format.label}${if (record.isOrganic) " · Organic" else ""} · ${record.code}",
                                style = CodeDisplaySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.action_copy_code),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
