package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CategoryAccentKey
import com.example.data.CategoryFilterOption
import com.example.data.CustomCategoryEntity
import com.example.data.ImageStorageHelper
import com.example.data.PricingUnit
import com.example.data.ProduceCategory
import com.example.data.ProduceIconLibrary
import com.example.data.ProduceItem
import com.example.ui.theme.CodeDisplaySmall
import com.example.ui.theme.LocalFreshCodeColors
import kotlinx.coroutines.launch

@Composable
fun accentPairForKey(accentKey: CategoryAccentKey): Pair<Color, Color> {
    val ext = LocalFreshCodeColors.current
    return when (accentKey) {
        CategoryAccentKey.PERSIMMON -> ext.fruitTint to ext.fruitContainer
        CategoryAccentKey.EMERALD -> ext.vegetableTint to ext.vegetableContainer
        CategoryAccentKey.CITRUS -> ext.citrusTint to ext.citrusContainer
        CategoryAccentKey.BERRY -> ext.berryTint to ext.berryContainer
        CategoryAccentKey.ROOT -> ext.rootTint to ext.rootContainer
    }
}

/**
 * Renders either the user's selected produce photo or the curated produce icon badge
 * inside a rounded botanical tile matching the built-in catalog cards.
 */
@Composable
fun ProduceThumbnail(
    badgeIcon: String,
    imageUri: String,
    containerColor: Color,
    contentDescription: String,
    size: Dp = 44.dp,
    cornerRadius: Dp = 12.dp,
    dimmed: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(containerColor)
            .alpha(if (dimmed) 0.55f else 1f),
        contentAlignment = Alignment.Center
    ) {
        if (imageUri.isNotBlank()) {
            AsyncImage(
                model = imageUri,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = badgeIcon.ifBlank { "🍎" },
                fontSize = (size.value * 0.5f).sp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditItemSheet(
    editingItem: ProduceItem?,
    prefilledCode: String = "",
    categoryOptions: List<CategoryFilterOption>,
    onPasteFromClipboard: () -> String?,
    onOpenNewCategory: () -> Unit,
    onSave: (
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
    ) -> Unit,
    onDelete: ((String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val selectableCategories = remember(categoryOptions) {
        categoryOptions.filterNot { it.key == ProduceCategory.ALL.name }
    }

    var name by remember(editingItem) { mutableStateOf(editingItem?.name.orEmpty()) }
    var variety by remember(editingItem) { mutableStateOf(editingItem?.variety.orEmpty()) }
    var selectedCategoryKey by remember(editingItem, selectableCategories) {
        val initial = editingItem?.categoryKey
            ?.takeIf { key -> selectableCategories.any { it.key == key } }
            ?: ProduceCategory.FRUITS.name
        mutableStateOf(initial)
    }
    var selectedUnit by remember(editingItem) { mutableStateOf(editingItem?.unit ?: PricingUnit.LB) }
    var primaryCode by remember(editingItem, prefilledCode) {
        mutableStateOf(editingItem?.plu ?: prefilledCode.filter { it.isDigit() }.take(16))
    }
    var organicSupported by remember(editingItem) {
        mutableStateOf(editingItem?.organicSupported ?: (primaryCode.length <= 4))
    }
    var badgeIcon by remember(editingItem) { mutableStateOf(editingItem?.badgeIcon ?: "🍎") }
    var imageUri by remember(editingItem) { mutableStateOf(editingItem?.imageUri.orEmpty()) }
    var showIconGrid by remember { mutableStateOf(false) }
    var newCrossRefInput by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }
    val crossRefList = remember(editingItem) {
        mutableStateListOf<String>().apply {
            addAll(editingItem?.crossRefUpcs.orEmpty())
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = ImageStorageHelper.copyPickedImageToInternalStorage(context, uri)
                if (savedPath != null) {
                    imageUri = savedPath
                    showIconGrid = false
                }
            }
        }
    }

    val activeAccent = selectableCategories.firstOrNull { it.key == selectedCategoryKey }?.accentKey
        ?: CategoryAccentKey.EMERALD
    val (_, previewContainer) = accentPairForKey(activeAccent)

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(
                        if (editingItem == null) R.string.action_add_item else R.string.action_edit_item
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (editingItem?.customDocId != null && onDelete != null) {
                    IconButton(
                        onClick = { onDelete(editingItem.customDocId) },
                        modifier = Modifier.testTag("delete_custom_item_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.action_delete_item),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // Image / Icon Selector
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, LocalFreshCodeColors.current.subtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ProduceThumbnail(
                            badgeIcon = badgeIcon,
                            imageUri = imageUri,
                            containerColor = previewContainer,
                            contentDescription = "Item image preview",
                            size = 56.dp,
                            cornerRadius = 16.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.item_image_section),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (imageUri.isNotBlank()) "Custom photo selected" else "Produce icon badge",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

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
                                .testTag("item_pick_photo_button"),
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

                        OutlinedButton(
                            onClick = {
                                imageUri = ""
                                showIconGrid = !showIconGrid
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("item_pick_icon_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = if (showIconGrid) "Hide Icons" else stringResource(R.string.action_use_icon)
                            )
                        }
                    }

                    if (showIconGrid) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ProduceIconLibrary.produceIcons.forEach { icon ->
                                val selected = icon == badgeIcon && imageUri.isBlank()
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else LocalFreshCodeColors.current.subtleBorder
                                    ),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            badgeIcon = icon
                                            imageUri = ""
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = icon, fontSize = 22.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Item Name & Variety
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it.take(80)
                    validationError = null
                },
                label = { Text("Item Name *") },
                placeholder = { Text("e.g., Dragon Fruit, Organic Berries") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("item_name_input")
            )

            OutlinedTextField(
                value = variety,
                onValueChange = { variety = it.take(80) },
                label = { Text("Variety / Brand / Size") },
                placeholder = { Text("e.g., 16 oz Clamshell, Large") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("item_variety_input")
            )

            // Category Selection
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(selectableCategories, key = { it.key }) { cat ->
                        FilterChip(
                            selected = selectedCategoryKey == cat.key,
                            onClick = { selectedCategoryKey = cat.key },
                            label = {
                                Text(
                                    if (cat.badgeIcon != null) "${cat.badgeIcon} ${cat.label}" else cat.label
                                )
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                    item(key = "add_new_cat_inline") {
                        FilterChip(
                            selected = false,
                            onClick = onOpenNewCategory,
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
                                .testTag("inline_add_category_chip")
                        )
                    }
                }
            }

            // Unit Selection
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PricingUnit.entries.forEach { unit ->
                    FilterChip(
                        selected = selectedUnit == unit,
                        onClick = { selectedUnit = unit },
                        label = { Text(unit.label) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    )
                }
            }

            // Primary PLU / UPC Code
            OutlinedTextField(
                value = primaryCode,
                onValueChange = { input ->
                    primaryCode = input.filter { it.isDigit() }.take(16)
                    validationError = null
                },
                label = { Text("Primary PLU or UPC Code *") },
                placeholder = { Text("4-digit PLU (4011) or 12-digit UPC") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                trailingIcon = {
                    IconButton(
                        onClick = {
                            val pasted = onPasteFromClipboard()?.filter { it.isDigit() }?.take(16)
                            if (!pasted.isNullOrEmpty()) {
                                primaryCode = pasted
                                validationError = null
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentPaste,
                            contentDescription = stringResource(R.string.action_paste_lookup)
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("item_primary_code_input")
            )

            if (primaryCode.length <= 4) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Supports Organic (9) Prefix",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Auto-generate 9$primaryCode when Organic mode is on",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = organicSupported,
                        onCheckedChange = { organicSupported = it }
                    )
                }
            }

            // Cross-Reference UPCs section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.cross_ref_section_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.cross_ref_empty_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newCrossRefInput,
                        onValueChange = { newCrossRefInput = it.filter { ch -> ch.isDigit() }.take(16) },
                        placeholder = { Text("Extra UPC / PLU code") },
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
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("item_cross_ref_input")
                    )
                    Button(
                        onClick = {
                            val clean = newCrossRefInput.filter { it.isDigit() }
                            if (clean.length in 4..16 && clean != primaryCode && !crossRefList.contains(clean) && crossRefList.size < 15) {
                                crossRefList.add(clean)
                                newCrossRefInput = ""
                            }
                        },
                        enabled = newCrossRefInput.length in 4..16 && crossRefList.size < 15,
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("item_add_cross_ref_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
                    }
                }

                if (crossRefList.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        crossRefList.forEach { refCode ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                                border = BorderStroke(1.dp, LocalFreshCodeColors.current.subtleBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 10.dp, end = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = refCode,
                                        style = CodeDisplaySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    IconButton(
                                        onClick = { crossRefList.remove(refCode) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Remove $refCode",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (validationError != null) {
                Text(
                    text = validationError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
                Button(
                    onClick = {
                        val cleanName = name.trim()
                        val cleanPrimary = primaryCode.filter { it.isDigit() }
                        when {
                            cleanName.isEmpty() -> validationError = "Please enter an item name."
                            cleanPrimary.length !in 4..16 -> validationError = "Primary code must be 4 to 16 digits."
                            else -> {
                                onSave(
                                    editingItem?.customDocId,
                                    cleanName,
                                    variety.trim(),
                                    selectedCategoryKey,
                                    selectedUnit,
                                    cleanPrimary,
                                    crossRefList.toList(),
                                    badgeIcon,
                                    imageUri,
                                    organicSupported && cleanPrimary.length == 4
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(52.dp)
                        .testTag("save_custom_item_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ManageCategoriesSheet(
    customCategories: List<CustomCategoryEntity>,
    onSaveCategory: (name: String, badgeIcon: String, accentKey: CategoryAccentKey) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var selectedIcon by remember { mutableStateOf("🥗") }
    var selectedAccent by remember { mutableStateOf(CategoryAccentKey.EMERALD) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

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
            Text(
                text = stringResource(R.string.action_add_category),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it.take(40)
                    errorMsg = null
                },
                label = { Text("Category Name") },
                placeholder = { Text("e.g., Organic Packaged, Bakery, Asian Produce") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("category_name_input")
            )

            // Accent color picker
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Badge Accent",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryAccentKey.entries.forEach { accent ->
                        val (tint, container) = accentPairForKey(accent)
                        val selected = selectedAccent == accent
                        Surface(
                            shape = CircleShape,
                            color = container,
                            border = BorderStroke(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) tint else LocalFreshCodeColors.current.subtleBorder
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { selectedAccent = accent }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .background(tint, CircleShape)
                                )
                            }
                        }
                    }
                }
            }

            // Icon picker
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Category Icon",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ProduceIconLibrary.produceIcons.take(24).forEach { icon ->
                        val selected = selectedIcon == icon
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else LocalFreshCodeColors.current.subtleBorder
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedIcon = icon }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = icon, fontSize = 22.sp)
                            }
                        }
                    }
                }
            }

            if (errorMsg != null) {
                Text(
                    text = errorMsg.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    val clean = name.trim()
                    if (clean.isEmpty()) {
                        errorMsg = "Please enter a category name."
                    } else {
                        onSaveCategory(clean, selectedIcon, selectedAccent)
                        name = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_category_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Create Category")
            }

            if (customCategories.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Your Custom Categories (${customCategories.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    customCategories.forEach { cat ->
                        val (_, container) = accentPairForKey(cat.resolvedAccent())
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, LocalFreshCodeColors.current.subtleBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ProduceThumbnail(
                                        badgeIcon = cat.badgeIcon,
                                        imageUri = "",
                                        containerColor = container,
                                        contentDescription = cat.name,
                                        size = 36.dp,
                                        cornerRadius = 10.dp
                                    )
                                    Text(
                                        text = cat.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteCategory(cat.id) },
                                    modifier = Modifier.testTag("delete_category_${cat.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete ${cat.name}",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }

            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.End)
                    .heightIn(min = 48.dp)
            ) {
                Text(stringResource(R.string.close_label))
            }
        }
    }
}
