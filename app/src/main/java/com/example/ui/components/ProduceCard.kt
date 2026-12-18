package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CodeFormat
import com.example.data.ProduceCategory
import com.example.data.ProduceItem
import com.example.ui.theme.CodeDisplayMedium
import com.example.ui.theme.CodeDisplaySmall
import com.example.ui.theme.LocalFreshCodeColors

@Composable
fun categoryAccentPair(category: ProduceCategory): Pair<Color, Color> {
    val ext = LocalFreshCodeColors.current
    return when (category) {
        ProduceCategory.FRUITS -> ext.fruitTint to ext.fruitContainer
        ProduceCategory.VEGETABLES -> ext.vegetableTint to ext.vegetableContainer
        ProduceCategory.CITRUS_TROPICAL -> ext.citrusTint to ext.citrusContainer
        ProduceCategory.BERRIES_MELONS -> ext.berryTint to ext.berryContainer
        ProduceCategory.HERBS_GREENS -> ext.vegetableTint to ext.vegetableContainer
        ProduceCategory.ROOTS_ALLIUMS -> ext.rootTint to ext.rootContainer
        ProduceCategory.ALL -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.primaryContainer
    }
}

@Composable
fun ProduceCard(
    item: ProduceItem,
    codeFormat: CodeFormat,
    isOrganic: Boolean,
    isFavorite: Boolean,
    isHidden: Boolean,
    isRecentlyCopied: Boolean,
    onCopyClick: () -> Unit,
    onShowBarcodeClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleHidden: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalFreshCodeColors.current
    val (accentColor, containerColor) = item.customAccentKey?.let { accentPairForKey(it) }
        ?: categoryAccentPair(item.category)
    val effectiveOrganic = isOrganic && item.organicSupported
    val displayCode = item.displayCode(codeFormat, effectiveOrganic)
    val secondaryCode = item.secondaryCodeLabel(codeFormat, effectiveOrganic)

    val copyButtonBg by animateColorAsState(
        targetValue = when {
            isHidden -> MaterialTheme.colorScheme.secondaryContainer
            isRecentlyCopied -> ext.copiedSuccessBg
            else -> MaterialTheme.colorScheme.primaryContainer
        },
        animationSpec = tween(200),
        label = "copy_btn_bg"
    )
    val copyButtonContent by animateColorAsState(
        targetValue = when {
            isHidden -> MaterialTheme.colorScheme.onSecondaryContainer
            isRecentlyCopied -> ext.copiedSuccessContent
            else -> MaterialTheme.colorScheme.onPrimaryContainer
        },
        animationSpec = tween(200),
        label = "copy_btn_fg"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("produce_card_${item.itemKey}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isRecentlyCopied && !isHidden) 1.5.dp else 1.dp,
            color = if (isRecentlyCopied && !isHidden) MaterialTheme.colorScheme.primary else ext.subtleBorder
        ),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onShowBarcodeClick)
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProduceThumbnail(
                    badgeIcon = item.badgeIcon,
                    imageUri = item.imageUri,
                    containerColor = containerColor,
                    contentDescription = item.name,
                    size = 44.dp,
                    cornerRadius = 12.dp,
                    dimmed = isHidden
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .alpha(if (isHidden) 0.72f else 1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isHidden) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = stringResource(R.string.hidden_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        } else if (effectiveOrganic) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = ext.organicBadgeBg
                            ) {
                                Text(
                                    text = "ORG",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.organicBadgeContent,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        } else if (item.isCustom) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = containerColor
                            ) {
                                Text(
                                    text = stringResource(R.string.custom_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accentColor,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${item.variety} · ${item.unit.label}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (item.crossRefUpcs.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CompareArrows,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "+${item.crossRefUpcs.size} UPC",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }

                if (!isHidden) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("favorite_btn_${item.itemKey}")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = stringResource(
                                if (isFavorite) R.string.action_favorite_remove else R.string.action_favorite_add
                            ),
                            tint = if (isFavorite) ext.organicBadgeContent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onToggleHidden,
                    modifier = Modifier.testTag("hide_toggle_btn_${item.itemKey}")
                ) {
                    Icon(
                        imageVector = if (isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = stringResource(
                            if (isHidden) R.string.action_unhide_item else R.string.action_hide_item
                        ),
                        tint = if (isHidden) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 6.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .alpha(if (isHidden) 0.72f else 1f)
                ) {
                    Text(
                        text = displayCode,
                        style = CodeDisplayMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCode2,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = secondaryCode,
                            style = CodeDisplaySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = if (isHidden) onToggleHidden else onCopyClick,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag(if (isHidden) "unhide_btn_${item.itemKey}" else "copy_btn_${item.itemKey}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = copyButtonBg,
                        contentColor = copyButtonContent
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Icon(
                        imageVector = when {
                            isHidden -> Icons.Rounded.Visibility
                            isRecentlyCopied -> Icons.Rounded.Check
                            else -> Icons.Rounded.ContentCopy
                        },
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            when {
                                isHidden -> R.string.action_unhide_short
                                isRecentlyCopied -> R.string.action_copied
                                else -> R.string.action_copy_code
                            }
                        ),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
