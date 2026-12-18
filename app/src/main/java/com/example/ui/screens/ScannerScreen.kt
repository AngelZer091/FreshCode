package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.CodeFormat
import com.example.data.ProduceItem
import com.example.data.UpcBarcodeEngine
import com.example.ui.ScanMatchState
import com.example.ui.components.ProduceThumbnail
import com.example.ui.components.accentPairForKey
import com.example.ui.components.categoryAccentPair
import com.example.ui.theme.CitrusLime
import com.example.ui.theme.CodeDisplayLarge
import com.example.ui.theme.CodeDisplayMedium
import com.example.ui.theme.CodeDisplaySmall
import com.example.ui.theme.LocalFreshCodeColors
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

@Composable
fun ScannerScreen(
    scanMatchState: ScanMatchState,
    autoCopyOnScan: Boolean,
    lastCopiedKey: String?,
    onAutoCopyToggle: (Boolean) -> Unit,
    onCodeScanned: (String) -> Unit,
    onResetScan: () -> Unit,
    onPasteFromClipboard: () -> String?,
    onCopyProduceCode: (ProduceItem, String, CodeFormat, Boolean) -> Unit,
    onCopyRawCode: (String) -> Unit,
    onShowBarcode: (ProduceItem, Boolean) -> Unit,
    onAddNewItemWithCode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var cameraAvailable by remember { mutableStateOf(true) }
    var torchEnabled by remember { mutableStateOf(false) }
    var manualCodeInput by remember { mutableStateOf("") }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.scanner_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.scanner_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Camera Viewport or Permission / Fallback Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF101914),
            border = BorderStroke(1.dp, LocalFreshCodeColors.current.subtleBorder)
        ) {
            if (hasCameraPermission && cameraAvailable) {
                Box(modifier = Modifier.fillMaxSize()) {
                    BarcodeCameraPreview(
                        isScanningActive = scanMatchState is ScanMatchState.Idle,
                        torchEnabled = torchEnabled,
                        onBarcodeDetected = { raw ->
                            onCodeScanned(raw)
                        },
                        onCameraUnavailable = {
                            cameraAvailable = false
                        }
                    )
                    ScannerReticleOverlay(
                        isActive = scanMatchState is ScanMatchState.Idle,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Flashlight toggle button (48dp touch target)
                    IconButton(
                        onClick = { torchEnabled = !torchEnabled },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .background(Color(0x99000000), CircleShape)
                            .testTag("scanner_torch_button")
                    ) {
                        Icon(
                            imageVector = if (torchEnabled) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                            contentDescription = stringResource(R.string.scanner_torch_toggle),
                            tint = if (torchEnabled) CitrusLime else Color.White
                        )
                    }

                    // Bottom status pill inside viewfinder
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xB3101914),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp)
                    ) {
                        Text(
                            text = if (scanMatchState is ScanMatchState.Idle) {
                                "Align produce UPC / EAN barcode in frame"
                            } else {
                                "Barcode captured"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(Color(0xFF1B5E3F), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            tint = CitrusLime,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (!cameraAvailable) {
                            "Camera unavailable on this device"
                        } else {
                            stringResource(R.string.scanner_permission_title)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.scanner_permission_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFC2CEC7),
                        textAlign = TextAlign.Center
                    )
                    if (!hasCameraPermission) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("grant_camera_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CitrusLime,
                                contentColor = Color(0xFF101914)
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.scanner_grant_camera),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        // Auto-copy preference switch
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, LocalFreshCodeColors.current.subtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.scanner_auto_copy),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Copy UPC to clipboard immediately on scan",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = autoCopyOnScan,
                    onCheckedChange = onAutoCopyToggle,
                    modifier = Modifier.testTag("scanner_auto_copy_switch")
                )
            }
        }

        // Scan Result Card
        AnimatedVisibility(visible = scanMatchState !is ScanMatchState.Idle) {
            when (scanMatchState) {
                is ScanMatchState.Matched -> {
                    ScannedMatchCard(
                        state = scanMatchState,
                        lastCopiedKey = lastCopiedKey,
                        onCopyCode = onCopyProduceCode,
                        onShowBarcode = { onShowBarcode(scanMatchState.produceItem, scanMatchState.isOrganicMatch) },
                        onScanAgain = onResetScan
                    )
                }

                is ScanMatchState.Unlisted -> {
                    ScannedUnlistedCard(
                        rawCode = scanMatchState.rawScannedCode,
                        isCopied = lastCopiedKey == "raw_${scanMatchState.rawScannedCode}",
                        onCopyRaw = { onCopyRawCode(scanMatchState.rawScannedCode) },
                        onAddNewItem = { onAddNewItemWithCode(scanMatchState.rawScannedCode) },
                        onScanAgain = onResetScan
                    )
                }

                ScanMatchState.Idle -> Unit
            }
        }

        // Direct Paste / Quick Code Entry Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, LocalFreshCodeColors.current.subtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Paste or Type Code to Identify",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = manualCodeInput,
                        onValueChange = { input -> manualCodeInput = input.filter { it.isDigit() }.take(16) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("scanner_manual_input"),
                        placeholder = { Text(stringResource(R.string.scanner_manual_hint)) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Search
                        ),
                        keyboardActions = KeyboardActions(onSearch = {
                            if (manualCodeInput.isNotBlank()) {
                                focusManager.clearFocus()
                                onCodeScanned(manualCodeInput)
                            }
                        }),
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    val pasted = onPasteFromClipboard()
                                    if (!pasted.isNullOrBlank()) {
                                        val digits = pasted.filter { it.isDigit() }.take(16)
                                        if (digits.isNotEmpty()) {
                                            manualCodeInput = digits
                                            onCodeScanned(digits)
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("scanner_paste_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentPaste,
                                    contentDescription = stringResource(R.string.action_paste_lookup),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = LocalFreshCodeColors.current.subtleBorder
                        )
                    )
                    Button(
                        onClick = {
                            if (manualCodeInput.isNotBlank()) {
                                focusManager.clearFocus()
                                onCodeScanned(manualCodeInput)
                            }
                        },
                        enabled = manualCodeInput.isNotBlank(),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("scanner_lookup_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(stringResource(R.string.scanner_lookup_btn))
                    }
                }
            }
        }
    }
}

@kotlin.OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScannedMatchCard(
    state: ScanMatchState.Matched,
    lastCopiedKey: String?,
    onCopyCode: (ProduceItem, String, CodeFormat, Boolean) -> Unit,
    onShowBarcode: () -> Unit,
    onScanAgain: () -> Unit
) {
    val ext = LocalFreshCodeColors.current
    val item = state.produceItem
    val upc = item.activeUpcA(state.isOrganicMatch)
    val plu = item.activePlu(state.isOrganicMatch)
    val upcCopied = lastCopiedKey == "${item.itemKey}_$upc"
    val (_, containerColor) = item.customAccentKey?.let { accentPairForKey(it) }
        ?: categoryAccentPair(item.category)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("scanner_match_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = stringResource(R.string.scanner_matched_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                if (state.matchedViaCrossRef) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "CROSS-REF",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                if (state.isOrganicMatch) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ext.organicBadgeBg
                    ) {
                        Text(
                            text = "ORGANIC",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.organicBadgeContent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                ProduceThumbnail(
                    badgeIcon = item.badgeIcon,
                    imageUri = item.imageUri,
                    containerColor = containerColor,
                    contentDescription = item.name,
                    size = 48.dp,
                    cornerRadius = 14.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${item.variety} · ${item.unit.label}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onShowBarcode,
                    modifier = Modifier.testTag("scanner_match_barcode_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCode2,
                        contentDescription = stringResource(R.string.action_show_barcode),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "UPC-A",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = UpcBarcodeEngine.formatUpcA(upc),
                            style = CodeDisplayMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (item.isShortPlu) "PLU" else "CODE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = plu,
                            style = CodeDisplayLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (item.crossRefUpcs.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.cross_ref_section_title),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item.crossRefUpcs.forEach { ref ->
                            val copied = lastCopiedKey == "${item.itemKey}_$ref"
                            AssistChip(
                                onClick = { onCopyCode(item, ref, CodeFormat.UPC_A, false) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(text = ref, style = CodeDisplaySmall) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onCopyCode(item, upc, CodeFormat.UPC_A, state.isOrganicMatch) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("scanner_copy_upc_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = if (upcCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (upcCopied) stringResource(R.string.action_copied) else stringResource(R.string.action_copy_upc)
                    )
                }
                OutlinedButton(
                    onClick = onScanAgain,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("scanner_reset_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.scanner_scan_again))
                }
            }
        }
    }
}

@Composable
private fun ScannedUnlistedCard(
    rawCode: String,
    isCopied: Boolean,
    onCopyRaw: () -> Unit,
    onAddNewItem: () -> Unit,
    onScanAgain: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("scanner_unlisted_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.scanner_unlisted_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = rawCode,
                style = CodeDisplayLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.scanner_unlisted_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onCopyRaw,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("scanner_copy_raw_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = if (isCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isCopied) stringResource(R.string.action_copied) else "Copy Code")
                }
                OutlinedButton(
                    onClick = onScanAgain,
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(stringResource(R.string.scanner_scan_again))
                }
            }
            FilledTonalButton(
                onClick = onAddNewItem,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("scanner_add_custom_item_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add as New Item")
            }
        }
    }
}

@Composable
private fun ScannerReticleOverlay(
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scan_laser")
    val laserProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_y"
    )

    Canvas(modifier = modifier) {
        val frameWidth = size.width * 0.78f
        val frameHeight = size.height * 0.46f
        val left = (size.width - frameWidth) / 2f
        val top = (size.height - frameHeight) / 2f

        drawRoundRect(
            color = if (isActive) CitrusLime else Color(0xFF74D9A0),
            topLeft = Offset(left, top),
            size = Size(frameWidth, frameHeight),
            cornerRadius = CornerRadius(24f, 24f),
            style = Stroke(width = 4f)
        )

        if (isActive) {
            val laserY = top + 16f + (frameHeight - 32f) * laserProgress
            drawLine(
                color = CitrusLime.copy(alpha = 0.85f),
                start = Offset(left + 16f, laserY),
                end = Offset(left + frameWidth - 16f, laserY),
                strokeWidth = 4f
            )
        }
    }
}

@OptIn(ExperimentalGetImage::class)
@Composable
private fun BarcodeCameraPreview(
    isScanningActive: Boolean,
    torchEnabled: Boolean,
    onBarcodeDetected: (String) -> Unit,
    onCameraUnavailable: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val barcodeScanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_UPC_E,
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_CODE_128,
                Barcode.FORMAT_CODE_39,
                Barcode.FORMAT_ITF
            )
            .build()
        BarcodeScanning.getClient(options)
    }

    val activeRef = remember { mutableStateOf(isScanningActive) }
    activeRef.value = isScanningActive

    DisposableEffect(torchEnabled, boundCamera) {
        boundCamera?.let { cam ->
            if (cam.cameraInfo.hasFlashUnit()) {
                cam.cameraControl.enableTorch(torchEnabled)
            }
        }
        onDispose {}
    }

    DisposableEffect(lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val mainExecutor = ContextCompat.getMainExecutor(context)

        cameraProviderFuture.addListener({
            runCatching {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                analysis.setAnalyzer(analysisExecutor) { imageProxy ->
                    val mediaImage = imageProxy.image
                    if (mediaImage != null && activeRef.value) {
                        val image = InputImage.fromMediaImage(
                            mediaImage,
                            imageProxy.imageInfo.rotationDegrees
                        )
                        barcodeScanner.process(image)
                            .addOnSuccessListener { barcodes ->
                                val rawValue = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue
                                if (rawValue != null && activeRef.value) {
                                    activeRef.value = false
                                    mainExecutor.execute { onBarcodeDetected(rawValue) }
                                }
                            }
                            .addOnCompleteListener {
                                imageProxy.close()
                            }
                    } else {
                        imageProxy.close()
                    }
                }

                cameraProvider.unbindAll()
                boundCamera = cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analysis
                )
            }.onFailure { error ->
                Log.w("BarcodeCameraPreview", "Camera binding failed", error)
                onCameraUnavailable()
            }
        }, mainExecutor)

        onDispose {
            runCatching { cameraProviderFuture.get().unbindAll() }
            barcodeScanner.close()
            analysisExecutor.shutdown()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize()
    )
}
