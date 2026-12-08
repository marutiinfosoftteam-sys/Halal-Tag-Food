package com.marutiinfosoft.halalfoodchecker.ui.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.marutiinfosoft.halalfoodchecker.HalalApp
import com.marutiinfosoft.halalfoodchecker.R
import com.marutiinfosoft.halalfoodchecker.core.Vision
import com.marutiinfosoft.halalfoodchecker.data.Analysis
import com.marutiinfosoft.halalfoodchecker.data.Finding
import com.marutiinfosoft.halalfoodchecker.data.HalalStatus
import com.marutiinfosoft.halalfoodchecker.data.FallbackReason
import com.marutiinfosoft.halalfoodchecker.data.HistoryDetails
import com.marutiinfosoft.halalfoodchecker.data.LookupOutcome
import com.marutiinfosoft.halalfoodchecker.data.engine.ConfidenceLevel
import com.marutiinfosoft.halalfoodchecker.data.engine.HalalAnalysisResult
import com.marutiinfosoft.halalfoodchecker.data.engine.OverallVerdict
import com.marutiinfosoft.halalfoodchecker.ui.components.madhabLabel
import com.marutiinfosoft.halalfoodchecker.data.ScanType
import com.marutiinfosoft.halalfoodchecker.ui.components.AppTopBar
import com.marutiinfosoft.halalfoodchecker.ui.components.EmptyState
import com.marutiinfosoft.halalfoodchecker.ui.components.LoadingBox
import com.marutiinfosoft.halalfoodchecker.ui.components.PrimaryButton
import com.marutiinfosoft.halalfoodchecker.ui.components.SoftCard
import com.marutiinfosoft.halalfoodchecker.ui.components.StatusBadge
import com.marutiinfosoft.halalfoodchecker.ui.theme.BrandGreen
import com.marutiinfosoft.halalfoodchecker.ui.theme.statusColor
import java.text.DateFormat
import java.util.Date

@Composable
fun ProductResultScreen(
    app: HalalApp,
    barcode: String,
    record: Boolean,
    onBack: () -> Unit,
    onScanAgain: () -> Unit,
    onScanIngredients: (Uri) -> Unit,
    onReport: (String) -> Unit,
    onAdditive: (String) -> Unit,
) {
    var attempt by rememberSaveable { mutableIntStateOf(0) }
    var result by remember { mutableStateOf<LookupOutcome?>(null) }
    var recorded by rememberSaveable { mutableStateOf(!record) }
    var showSheet by rememberSaveable { mutableStateOf(false) }
    val picker = rememberIngredientImagePicker(onScanIngredients)
    val context = LocalContext.current
    val config by app.repository.analysisConfig.collectAsStateWithLifecycle()
    val unnamedProduct = stringResource(R.string.unnamed_product)

    // Only called for a scanned or submitted barcode (never while typing): see ProductRepository.
    LaunchedEffect(barcode, attempt) {
        result = null
        result = app.repository.lookup(barcode)
    }

    Scaffold(topBar = { AppTopBar(stringResource(R.string.product_title), onBack = onBack) }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (val r = result) {
                null -> LoadingBox(stringResource(R.string.looking_up))
                is LookupOutcome.Found -> {
                    // Re-analyse when the user changes their school, criteria or own rules.
                    val analysis by produceState(Analysis.from(r.result), r, config) {
                        value = app.repository.analyze(r.product.data, r.sourceType, config)
                    }
                    LaunchedEffect(r.product.barcode) {
                        if (!recorded) {
                            recorded = true
                            app.repository.recordScan(
                                ScanType.BARCODE, r.product.barcode,
                                r.product.name.ifBlank { unnamedProduct },
                                r.product.brand, r.product.imageUrl, r.product.ingredientsText, r.result,
                            )
                        }
                    }
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
                        ProductHeader(r.product.name, r.product.brand, r.product.quantity, r.product.barcode, r.product.imageUrl)
                        if (r.product.fromCache) {
                            Text(stringResource(R.string.from_cache), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                        }
                        Spacer(Modifier.height(16.dp))
                        AnalysisSection(analysis, onAdditive)
                        Spacer(Modifier.height(16.dp))
                        IngredientsCard(r.product.ingredientsText)
                        Spacer(Modifier.height(16.dp))
                        if (r.product.ingredientsText.isBlank()) {
                            PrimaryButton(stringResource(R.string.scan_label_ocr), { picker.takePhoto() }, Modifier.fillMaxWidth())
                            Spacer(Modifier.height(10.dp))
                        }
                        OutlinedActions(
                            primary = stringResource(R.string.scan_another) to onScanAgain,
                            secondary = stringResource(R.string.report_product) to { onReport(r.product.barcode) },
                        )
                        analysis.attribution?.let {
                            Spacer(Modifier.height(14.dp))
                            Text(stringResource(R.string.off_attribution), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                is LookupOutcome.NeedsOcrFallback -> {
                    val retryable = r.reason == FallbackReason.OFFLINE || r.reason == FallbackReason.RATE_LIMITED || r.reason == FallbackReason.SERVICE_UNAVAILABLE
                    MissingProduct(
                        icon = when (r.reason) {
                            FallbackReason.OFFLINE -> Icons.Default.CloudOff
                            FallbackReason.RATE_LIMITED -> Icons.Default.HourglassTop
                            FallbackReason.SERVICE_UNAVAILABLE -> Icons.Default.ReportProblem
                            FallbackReason.NOT_FOUND -> Icons.Default.SearchOff
                            FallbackReason.NO_INGREDIENT_DATA -> Icons.Default.DocumentScanner
                        },
                        title = when (r.reason) {
                            FallbackReason.OFFLINE -> stringResource(R.string.offline)
                            FallbackReason.RATE_LIMITED -> stringResource(R.string.rate_limited)
                            FallbackReason.SERVICE_UNAVAILABLE -> stringResource(R.string.service_unavailable)
                            FallbackReason.NOT_FOUND -> stringResource(R.string.product_not_found)
                            FallbackReason.NO_INGREDIENT_DATA -> r.productNameIfAny ?: stringResource(R.string.no_ingredient_data)
                        },
                        message = when (r.reason) {
                            FallbackReason.OFFLINE -> stringResource(R.string.offline_sub)
                            FallbackReason.RATE_LIMITED -> stringResource(R.string.rate_limited_sub)
                            FallbackReason.SERVICE_UNAVAILABLE -> stringResource(R.string.service_unavailable_sub)
                            FallbackReason.NOT_FOUND -> stringResource(R.string.product_not_found_sub)
                            FallbackReason.NO_INGREDIENT_DATA -> stringResource(R.string.no_ingredient_data_sub)
                        },
                        barcode = r.barcode,
                        // One tap opens the camera for the ingredient label (works offline).
                        onPrimary = { picker.takePhoto() },
                        primaryLabel = stringResource(R.string.scan_label_ocr),
                        onGallery = { picker.pickFromGallery() },
                        onReport = if (retryable) ({ attempt++ }) else ({ onReport(r.barcode) }),
                        reportLabel = stringResource(if (retryable) R.string.retry else R.string.report_product),
                        reportIcon = if (retryable) Icons.Default.Refresh else Icons.Default.RateReview,
                        onScanAgain = onScanAgain,
                    )
                }
            }
        }
    }
    if (showSheet) {
        IngredientSourceSheet(
            onDismiss = { showSheet = false },
            onCamera = { showSheet = false; picker.takePhoto() },
            onGallery = { showSheet = false; picker.pickFromGallery() },
        )
    }
}

@Composable
private fun MissingProduct(
    icon: ImageVector,
    title: String,
    message: String,
    barcode: String,
    onPrimary: () -> Unit,
    primaryLabel: String,
    onReport: () -> Unit,
    onScanAgain: () -> Unit,
    reportLabel: String = stringResource(R.string.report_product),
    onGallery: (() -> Unit)? = null,
    reportIcon: ImageVector = Icons.Default.RateReview,
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(20.dp))
        EmptyState(icon, title, message)
        Text(stringResource(R.string.barcode_label, barcode), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(24.dp))
        PrimaryButton(primaryLabel, onPrimary, Modifier.fillMaxWidth())
        if (onGallery != null) {
            TextButton(onClick = onGallery) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.pick_label_photo))
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedActions(primary = stringResource(R.string.scan_another) to onScanAgain, secondary = reportLabel to onReport, secondaryIcon = reportIcon)
    }
}

@Composable
private fun OutlinedActions(primary: Pair<String, () -> Unit>, secondary: Pair<String, () -> Unit>, secondaryIcon: ImageVector = Icons.Default.RateReview) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = primary.second, modifier = Modifier.weight(1f).height(46.dp), shape = RoundedCornerShape(16.dp)) {
            Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(primary.first, fontSize = 13.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        OutlinedButton(onClick = secondary.second, modifier = Modifier.weight(1f).height(46.dp), shape = RoundedCornerShape(16.dp)) {
            Icon(secondaryIcon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(secondary.first, fontSize = 13.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ProductHeader(name: String, brand: String, quantity: String, barcode: String, imageUrl: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(86.dp).clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            if (imageUrl.isNotBlank()) {
                AsyncImage(model = imageUrl, contentDescription = name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Icon(Icons.Default.Inventory2, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(38.dp))
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(name.ifBlank { stringResource(R.string.unnamed_product) }, style = MaterialTheme.typography.titleMedium)
            if (brand.isNotBlank()) Text(brand, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (quantity.isNotBlank()) Text(quantity, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(stringResource(R.string.barcode_label, barcode), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun IngredientsCard(text: String) {
    SoftCard(Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.ingredients), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            text.ifBlank { stringResource(R.string.no_ingredients) },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Verdict banner, labels and the list of additives / ingredients that were recognised. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnalysisSection(analysis: Analysis, onAdditive: (String) -> Unit) {
    val color = statusColor(analysis.status)
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(color).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            when (analysis.status) {
                HalalStatus.HALAL -> Icons.Default.CheckCircle
                HalalStatus.HARAM -> Icons.Default.Cancel
                HalalStatus.MUSHBOOH -> Icons.Default.Warning
                HalalStatus.UNKNOWN -> Icons.AutoMirrored.Filled.HelpOutline
            },
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(36.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                com.marutiinfosoft.halalfoodchecker.ui.components.statusLabel(analysis.status).uppercase(),
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                stringResource(
                    when (analysis.status) {
                        HalalStatus.HALAL -> if (analysis.verdict == OverallVerdict.HALAL_CERTIFIED) R.string.verdict_certified else R.string.verdict_halal
                        HalalStatus.HARAM -> R.string.verdict_haram
                        HalalStatus.MUSHBOOH -> R.string.verdict_mushbooh
                        HalalStatus.UNKNOWN -> R.string.verdict_unknown
                    }
                ),
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                stringResource(
                    R.string.confidence_label,
                    stringResource(
                        when (analysis.confidence) {
                            ConfidenceLevel.HIGH -> R.string.confidence_high
                            ConfidenceLevel.MEDIUM -> R.string.confidence_medium
                            ConfidenceLevel.LOW -> R.string.confidence_low
                        }
                    ),
                ) + (analysis.madhab?.let { " · " + madhabLabel(it) } ?: ""),
                color = Color.White.copy(alpha = 0.9f),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
    if (analysis.certifiedHalal || analysis.vegan) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 10.dp)) {
            if (analysis.certifiedHalal) LabelChip("✅ " + stringResource(R.string.certified_halal))
            if (analysis.vegan) LabelChip("🌱 " + stringResource(R.string.vegan_label))
        }
    }
    Spacer(Modifier.height(16.dp))
    SoftCard(Modifier.fillMaxWidth(), padding = androidx.compose.foundation.layout.PaddingValues(vertical = 14.dp)) {
        Text(stringResource(R.string.additives_found), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 18.dp))
        Spacer(Modifier.height(6.dp))
        if (analysis.findings.isEmpty()) {
            Text(
                stringResource(if (analysis.hasData) R.string.none_found else R.string.no_ingredients),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
            )
        }
        analysis.findings.forEach { FindingRow(it, onAdditive) }
    }
    if (analysis.traceWarnings.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        SoftCard(Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.trace_warnings_title), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(analysis.traceWarnings.joinToString(", "), style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(4.dp))
            Text(stringResource(R.string.trace_warnings_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    Spacer(Modifier.height(10.dp))
    Text(stringResource(R.string.disclaimer), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun LabelChip(text: String) {
    AssistChip(onClick = {}, label = { Text(text) }, colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.primaryContainer))
}

@Composable
private fun FindingRow(finding: Finding, onAdditive: (String) -> Unit) {
    val clickable = finding.code != null && com.marutiinfosoft.halalfoodchecker.data.AdditivesData.find(finding.code) != null
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (clickable) Modifier.clickable { onAdditive(finding.code!!) } else Modifier)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                listOfNotNull(finding.code, finding.displayName(com.marutiinfosoft.halalfoodchecker.ui.components.appLanguage()).takeIf { it != finding.code }).joinToString(" · "),
                style = MaterialTheme.typography.titleMedium,
            )
            val reason = com.marutiinfosoft.halalfoodchecker.ui.components.findingReason(finding)
            if (reason.isNotBlank()) {
                Text(reason, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(10.dp))
        StatusBadge(finding.status, compact = true)
        if (clickable) Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun IngredientResultScreen(
    app: HalalApp,
    imageUri: Uri?,
    historyId: Long,
    onBack: () -> Unit,
    onAdditive: (String) -> Unit,
) {
    val context = LocalContext.current
    var loading by rememberSaveable { mutableStateOf(true) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var edited by rememberSaveable { mutableStateOf("") }
    var analysed by rememberSaveable { mutableStateOf("") }
    var title by rememberSaveable { mutableStateOf("") }
    var recorded by rememberSaveable { mutableStateOf(imageUri == null) }
    val config by app.repository.analysisConfig.collectAsStateWithLifecycle()
    val defaultTitle = stringResource(R.string.scanned_label)
    val msgNoText = stringResource(R.string.no_text_found)
    val msgUnavailable = stringResource(R.string.scanner_unavailable)
    val msgOcrFailed = stringResource(R.string.ocr_failed)

    LaunchedEffect(imageUri, historyId) {
        if (!loading) return@LaunchedEffect
        if (imageUri != null) {
            try {
                val text = Vision.textFromImage(context, imageUri, com.marutiinfosoft.halalfoodchecker.data.content.ContentLocalizer.language)
                if (text.isBlank()) error = msgNoText
                edited = text
                analysed = text
                title = defaultTitle + " · " + DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date())
            } catch (e: com.google.mlkit.common.MlKitException) {
                error = msgUnavailable
            } catch (e: Exception) {
                error = msgOcrFailed
            }
        } else if (historyId > 0) {
            val item = app.repository.historyItem(historyId)
            edited = item?.let { HistoryDetails.parse(it.resultJson).ingredientsText }.orEmpty()
            analysed = edited
            title = item?.productName?.takeIf { it.isNotBlank() }
                ?: (defaultTitle + " · " + DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(item?.timestamp ?: System.currentTimeMillis())))
        }
        loading = false
    }

    // Pure on-device analysis: works offline.
    val engineResult by produceState<HalalAnalysisResult?>(null, analysed, config) {
        value = app.repository.analysisUseCase.analyzeText(analysed, config)
    }
    val analysis = engineResult?.let { Analysis.from(it) }

    LaunchedEffect(engineResult, loading) {
        val r = engineResult
        if (!loading && !recorded && analysed.isNotBlank() && r != null) {
            recorded = true
            // Saved without a name: the history shows a title in the current language.
            app.repository.recordScan(ScanType.OCR, null, "", "", "", analysed, r)
        }
    }

    Scaffold(topBar = { AppTopBar(stringResource(R.string.ocr_title), onBack = onBack) }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            if (loading) {
                LoadingBox(stringResource(R.string.reading_text))
            } else {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
                    if (title.isNotBlank()) {
                        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(12.dp))
                    }
                    error?.let {
                        SoftCard(Modifier.fillMaxWidth(), container = MaterialTheme.colorScheme.errorContainer) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.DocumentScanner, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Spacer(Modifier.width(10.dp))
                                Text(it, color = MaterialTheme.colorScheme.onErrorContainer)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                    }
                    if (analysed.isNotBlank() && analysis != null) {
                        AnalysisSection(analysis, onAdditive)
                        Spacer(Modifier.height(18.dp))
                    }
                    Text(stringResource(R.string.recognized_text), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = edited,
                        onValueChange = { edited = it },
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        textStyle = MaterialTheme.typography.bodyLarge,
                    )
                    Spacer(Modifier.height(12.dp))
                    PrimaryButton(
                        stringResource(R.string.analyze_again),
                        {
                            analysed = edited.trim()
                            error = null
                        },
                        Modifier.fillMaxWidth(),
                        enabled = edited.isNotBlank(),
                    )
                }
            }
        }
    }
}
