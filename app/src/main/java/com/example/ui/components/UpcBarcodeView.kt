package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CodeFormat
import com.example.data.ImageStorageHelper
import com.example.data.ProduceIconLibrary
import com.example.data.ProduceItem
import com.example.data.UpcBarcodeEngine
import com.example.ui.theme.CodeDisplayLarge
import com.example.ui.theme.CodeDisplayMedium
import com.example.ui.theme.CodeDisplaySmall
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalFreshCodeColors
import kotlinx.coroutines.launch

/**
 * Pure high-contrast white paper UPC-A barcode card suitable for optical checkout scanning.
 */
@Composable
fun UpcBarcodeGraphic(
    upc12: String,
    modifier: Modifier = Modifier
) {
    val modules = remember(upc12) { UpcBarcodeEngine.encodeUpcAModules(upc12) }
    val formatted = remember(upc12) { UpcBarcodeEngine.formatUpcA(upc12) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE0E3DA)),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            ) {
                val quietZoneModules = 9f
                val totalModules = modules.size + quietZoneModules * 2f
                val moduleWidth = size.width / totalModules
                val startX = quietZoneModules * moduleWidth
                val standardBarHeight = size.height * 0.86f
                val guardBarHeight = size.height

                modules.forEachIndexed { index, isBar ->
                    if (isBar) {
                        val isGuard = index < 3 || index in 45..49 || index >= 92
                        val barHeight = if (isGuard) guardBarHeight else standardBarHeight
                        drawRect(
                            color = Color.Black,
                            topLeft = Offset(x = startX + index * moduleWidth, y = 0f),
                            size = Size(width = moduleWidth + 0.35f, height = barHeight)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = formatted,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                letterSpacing = 2.sp,
                color = Color.Black,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProduceBarcodeSheet(
    item: ProduceItem,
    isOrganic: Boolean,
    isFavorite: Boolean,
    isHidden: Boolean,
    lastCopiedKey: String?,
    onOrganicChange: (Boolean) -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleHidden: () -> Unit,
    onEditCustomItem: (() -> Unit)?,
    onAddCrossRefUpc: (String) -> Unit,
    onRemoveCrossRefUpc: (String) -> Unit,
    onUpdateMedia: (badgeIcon: String, imageUri: String) -> Unit,
    onPasteFromClipboard: () -> String?,
    onCopyCode: (ProduceItem, String, CodeFormat, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extendedColors = LocalFreshCodeColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val (_, containerColor) = item.customAccentKey?.let { accentPairForKey(it) }
        ?: categoryAccentPair(item.category)

    // Allow switching the displayed scannable barcode between Primary and any Cross-Ref UPC
    var selectedCrossRef by remember(item.itemKey, item.crossRefUpcs) { mutableStateOf<String?>(null) }
    var newCrossRefInput by remember(item.itemKey) { mutableStateOf("") }
    var showMediaCustomizer by remember(item.itemKey) { mutableStateOf(false) }

    val effectiveOrganic = isOrganic && item.organicSupported && selectedCrossRef == null
    val activePlu = item.activePlu(effectiveOrganic)
    val activeUpc = selectedCrossRef?.let { ref ->
        if (ref.length == 12) ref else UpcBarcodeEngine.pluToUpcA(ref)
    } ?: item.activeUpcA(effectiveOrganic)
    val copyablePrimaryCode = selectedCrossRef ?: activeUpc

    val upcCopied = lastCopiedKey == "${item.itemKey}_$copyablePrimaryCode"
    val pluCopied = lastCopiedKey == "${item.itemKey}_$activePlu"

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = ImageStorageHelper.copyPickedImageToInternalStorage(context, uri)
                if (saved != null) {
                    onUpdateMedia(item.badgeIcon, saved)
                    showMediaCustomizer = false
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProduceThumbnail(
                    badgeIcon = item.badgeIcon,
                    imageUri = item.imageUri,
                    containerColor = containerColor,
                    contentDescription = "Change ${item.name} image or icon",
                    size = 50.dp,
                    cornerRadius = 14.dp,
                    modifier = Modifier
                        .clickable { showMediaCustomizer = !showMediaCustomizer }
                        .testTag("sheet_change_image_button")
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${item.variety} · ${item.unit.label}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (item.isCustom && onEditCustomItem != null) {
                    IconButton(
                        onClick = onEditCustomItem,
                        modifier = Modifier.testTag("sheet_edit_item_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.action_edit_item),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                IconButton(
                    onClick = onToggleHidden,
                    modifier = Modifier.testTag("sheet_hide_button")
                ) {
                    Icon(
                        imageVector = if (isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = stringResource(
                            if (isHidden) R.string.action_unhide_item else R.string.action_hide_item
                        ),
                        tint = if (isHidden) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("sheet_favorite_button")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = stringResource(
                            if (isFavorite) R.string.action_favorite_remove else R.string.action_favorite_add
                        ),
                        tint = if (isFavorite) extendedColors.organicBadgeContent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            // Optional inline Image / Icon Customizer
            if (showMediaCustomizer) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, extendedColors.subtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("sheet_pick_photo_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoLibrary,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.action_pick_photo))
                            }
                            if (item.imageUri.isNotBlank()) {
                                OutlinedButton(
                                    onClick = { onUpdateMedia(item.badgeIcon, "") },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Use Icon")
                                }
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ProduceIconLibrary.produceIcons.take(24).forEach { icon ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (icon == item.badgeIcon && item.imageUri.isBlank()) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            onUpdateMedia(icon, "")
                                            showMediaCustomizer = false
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = icon, fontSize = 20.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Conventional vs Organic toggle (when applicable)
            if (item.organicSupported && item.isShortPlu) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = !isOrganic && selectedCrossRef == null,
                        onClick = {
                            selectedCrossRef = null
                            onOrganicChange(false)
                        },
                        label = { Text(stringResource(R.string.mode_conventional)) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("sheet_conventional_chip")
                    )
                    FilterChip(
                        selected = isOrganic && selectedCrossRef == null,
                        onClick = {
                            selectedCrossRef = null
                            onOrganicChange(true)
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Eco,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = { Text(stringResource(R.string.mode_organic)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = extendedColors.organicBadgeBg,
                            selectedLabelColor = extendedColors.organicBadgeContent,
                            selectedLeadingIconColor = extendedColors.organicBadgeContent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("sheet_organic_chip")
                    )
                }
            }

            // Multi-UPC Switcher Strip when Cross-Reference UPCs exist
            if (item.crossRefUpcs.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item(key = "primary_code_chip") {
                        FilterChip(
                            selected = selectedCrossRef == null,
                            onClick = { selectedCrossRef = null },
                            label = { Text("Primary · ${item.activePlu(effectiveOrganic)}") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                    items(item.crossRefUpcs, key = { "switch_$it" }) { ref ->
                        FilterChip(
                            selected = selectedCrossRef == ref,
                            onClick = { selectedCrossRef = ref },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.CompareArrows,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(ref) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            // Scannable high-contrast UPC-A barcode
            UpcBarcodeGraphic(upc12 = activeUpc)

            Text(
                text = stringResource(R.string.barcode_sheet_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // Quick Copy Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        onCopyCode(item, copyablePrimaryCode, CodeFormat.UPC_A, effectiveOrganic)
                    },
                    modifier = Modifier
                        .weight(1.3f)
                        .height(54.dp)
                        .testTag("sheet_copy_upc_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (upcCopied) extendedColors.copiedSuccessBg else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = if (upcCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (upcCopied) stringResource(R.string.action_copied) else stringResource(R.string.action_copy_upc),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                if (item.isShortPlu) {
                    OutlinedButton(
                        onClick = { onCopyCode(item, activePlu, CodeFormat.PLU, effectiveOrganic) },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("sheet_copy_plu_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.5.dp,
                            if (pluCopied) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Icon(
                            imageVector = if (pluCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (pluCopied) stringResource(R.string.action_copied) else "PLU $activePlu",
                            style = CodeDisplayMedium.copy(fontSize = 14.sp)
                        )
                    }
                }
            }

            // Raw copyable reference summary
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (item.isShortPlu) "PLU CODE" else "PRIMARY CODE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = activePlu,
                            style = if (item.isShortPlu) CodeDisplayLarge else CodeDisplayMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (selectedCrossRef != null) "CROSS-REF UPC" else "RAW 12-DIGIT UPC-A",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = copyablePrimaryCode,
                            style = CodeDisplayMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Cross-Reference UPCs Manager (works on BOTH built-in & custom items!)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, extendedColors.subtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CompareArrows,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${stringResource(R.string.cross_ref_section_title)} (${item.crossRefUpcs.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (item.crossRefUpcs.isEmpty()) {
                        Text(
                            text = stringResource(R.string.cross_ref_empty_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            item.crossRefUpcs.forEach { refCode ->
                                val refCopied = lastCopiedKey == "${item.itemKey}_$refCode"
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, extendedColors.subtleBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 12.dp, end = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = if (refCode.length == 12) UpcBarcodeEngine.formatUpcA(refCode) else refCode,
                                            style = CodeDisplaySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { selectedCrossRef = refCode }
                                                .padding(vertical = 14.dp)
                                        )
                                        IconButton(
                                            onClick = { onCopyCode(item, refCode, CodeFormat.UPC_A, false) },
                                            modifier = Modifier.testTag("sheet_copy_ref_$refCode")
                                        ) {
                                            Icon(
                                                imageVector = if (refCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                                contentDescription = "Copy $refCode",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                if (selectedCrossRef == refCode) selectedCrossRef = null
                                                onRemoveCrossRefUpc(refCode)
                                            },
                                            modifier = Modifier.testTag("sheet_remove_ref_$refCode")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Remove $refCode",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Add new cross-reference UPC inline
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newCrossRefInput,
                            onValueChange = { newCrossRefInput = it.filter { ch -> ch.isDigit() }.take(16) },
                            placeholder = { Text("Add alternate UPC / PLU") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        val pasted = onPasteFromClipboard()?.filter { it.isDigit() }?.take(16)
                                        if (!pasted.isNullOrEmpty()) newCrossRefInput = pasted
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentPaste,
                                        contentDescription = stringResource(R.string.action_paste_lookup)
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sheet_add_ref_input")
                        )
                        Button(
                            onClick = {
                                val clean = newCrossRefInput.filter { it.isDigit() }
                                if (clean.length in 4..16) {
                                    onAddCrossRefUpc(clean)
                                    newCrossRefInput = ""
                                }
                            },
                            enabled = newCrossRefInput.length in 4..16 && item.crossRefUpcs.size < 15,
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("sheet_add_ref_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Rounded.Add, contentDescription = stringResource(R.string.action_add_cross_upc))
                        }
                    }
                }
            }
        }
    }
}
