@file:OptIn(ExperimentalMaterial3Api::class)

package com.marutiinfosoft.halalfoodchecker.ui.screens

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.net.Uri
import android.text.format.DateUtils
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.marutiinfosoft.halalfoodchecker.HalalApp
import com.marutiinfosoft.halalfoodchecker.R
import com.marutiinfosoft.halalfoodchecker.core.ImageFiles
import com.marutiinfosoft.halalfoodchecker.core.Intents
import com.marutiinfosoft.halalfoodchecker.data.HalalStatus
import com.marutiinfosoft.halalfoodchecker.data.HistoryDetails
import com.marutiinfosoft.halalfoodchecker.data.ScanHistoryEntity
import com.marutiinfosoft.halalfoodchecker.data.status
import com.marutiinfosoft.halalfoodchecker.ui.components.AppSheet
import com.marutiinfosoft.halalfoodchecker.ui.components.AppTopBar
import com.marutiinfosoft.halalfoodchecker.ui.components.SoftCard
import com.marutiinfosoft.halalfoodchecker.ui.components.brandTextColor
import com.marutiinfosoft.halalfoodchecker.ui.components.EmptyState
import com.marutiinfosoft.halalfoodchecker.ui.components.StatusBadge
import com.marutiinfosoft.halalfoodchecker.ui.components.formatCountdown
import com.marutiinfosoft.halalfoodchecker.ui.components.rememberAdFreeRemainingSeconds
import com.marutiinfosoft.halalfoodchecker.ui.theme.BrandGreen
import com.marutiinfosoft.halalfoodchecker.ui.theme.BrandGreenDark
import com.marutiinfosoft.halalfoodchecker.ui.theme.HalalGreen
import com.marutiinfosoft.halalfoodchecker.ui.theme.HaramRed
import com.marutiinfosoft.halalfoodchecker.ui.theme.MushboohAmber
import com.marutiinfosoft.halalfoodchecker.ui.theme.statusColor
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun HomeScreen(
    app: HalalApp,
    onMenu: () -> Unit,
    onScanBarcode: () -> Unit,
    onImageForIngredients: (Uri) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenHistoryItem: (ScanHistoryEntity) -> Unit,
    onReport: () -> Unit,
    onTracker: () -> Unit,
    onProphetFoods: () -> Unit,
    onCertifications: () -> Unit,
    onRemoveAds: () -> Unit,
) {
    val counters by app.prefs.counters.collectAsStateWithLifecycle()
    val adRemainingSec = rememberAdFreeRemainingSeconds(app.prefs)
    val history by app.repository.history.collectAsStateWithLifecycle(initialValue = null)
    val today = remember { LocalDate.now() }
    val tracker by remember { app.repository.trackerRange(today.minusDays(29), today) }.collectAsStateWithLifecycle(initialValue = emptyList())
    var showSheet by rememberSaveable { mutableStateOf(false) }
    val pickIngredients = rememberIngredientImagePicker(onImageForIngredients)

    Scaffold(
        topBar = {
            AppTopBar(stringResource(R.string.home_title), onMenu = onMenu, actions = {
                // App logo in the top-right corner of the Home bar.
                // On a white disc so the green logo stands out from the green bar.
                Box(
                    Modifier.padding(end = 12.dp).size(44.dp).clip(CircleShape).background(Color.White),
                    contentAlignment = Alignment.Center,
                ) { com.marutiinfosoft.halalfoodchecker.ui.AppLogo(size = 41.dp) }
            })
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatCard(Icons.Default.Check, HalalGreen, counters.halal, stringResource(R.string.stat_halal), Modifier.weight(1f).fillMaxHeight())
                    StatCard(Icons.Default.Close, HaramRed, counters.haram, stringResource(R.string.stat_haram), Modifier.weight(1f).fillMaxHeight())
                    StatCard(Icons.Default.Warning, MushboohAmber, counters.mushbooh, stringResource(R.string.stat_mushbooh), Modifier.weight(1f).fillMaxHeight())
                }
            }
            item {
                AnimatedVisibility(
                    visible = adRemainingSec == 0L,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    HomeAdBanner(onExplore = onCertifications, onCloseAds = onRemoveAds)
                }
            }
            item {
                ActionCard(
                    icon = Icons.Default.QrCodeScanner,
                    title = stringResource(R.string.scan_code),
                    subtitle = stringResource(R.string.scan_code_sub),
                    filled = true,
                    onClick = onScanBarcode,
                    large = true,
                )
            }
            item {
                ActionCard(
                    icon = Icons.Default.DocumentScanner,
                    title = stringResource(R.string.scan_ingredients),
                    subtitle = stringResource(R.string.scan_ingredients_sub),
                    filled = false,
                    onClick = { showSheet = true },
                    large = true,
                )
            }
            item {
                RemoveAdsHomeCard(adRemainingSec = adRemainingSec, onClick = onRemoveAds)
            }
            item {
                Row(
                    Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.last_scanned), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
                    Text(
                        stringResource(R.string.see_more),
                        color = BrandGreen,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onOpenHistory).padding(horizontal = 6.dp, vertical = 4.dp),
                    )
                }
            }
            val recent = history.orEmpty().take(3)
            if (history != null && recent.isEmpty()) {
                item {
                    EmptyState(
                        Icons.Default.QrCodeScanner,
                        stringResource(R.string.no_scans),
                        stringResource(R.string.no_scans_sub),
                    )
                }
            } else {
                items(recent, key = { it.id }) { item ->
                    HistoryRow(item, Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) { onOpenHistoryItem(item) }
                }
            }
            item {
                ActionCard(
                    icon = Icons.Default.RateReview,
                    title = stringResource(R.string.report_product),
                    subtitle = stringResource(R.string.report_product_sub),
                    filled = false,
                    onClick = onReport,
                )
            }
            item {
                Spacer(Modifier.height(8.dp))
                WellnessSummaryCard(app, tracker, Modifier.padding(horizontal = 16.dp), onClick = onTracker)
            }
            item {
                Spacer(Modifier.height(10.dp))
                HomeFeatureCard(
                    title = stringResource(R.string.nav_prophet),
                    subtitle = stringResource(R.string.prophet_card_sub),
                    onClick = onProphetFoods,
                    leading = { ProphetPalmEmblem() },
                )
            }
            item {
                Spacer(Modifier.height(10.dp))
                HomeFeatureCard(
                    title = stringResource(R.string.nav_cert),
                    subtitle = stringResource(R.string.cert_card_sub),
                    onClick = onCertifications,
                    leading = { CertShieldEmblem() },
                )
            }
        }
    }

    if (showSheet) {
        IngredientSourceSheet(
            onDismiss = { showSheet = false },
            onCamera = { showSheet = false; pickIngredients.takePhoto() },
            onGallery = { showSheet = false; pickIngredients.pickFromGallery() },
        )
    }
}

/** Camera + gallery launchers that deliver a readable image Uri from our own cache. */
class IngredientImagePicker(val takePhoto: () -> Unit, val pickFromGallery: () -> Unit)

@Composable
fun rememberIngredientImagePicker(onImage: (Uri) -> Unit): IngredientImagePicker {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pendingCapture by rememberSaveable { mutableStateOf<String?>(null) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val uri = pendingCapture?.let(Uri::parse)
        pendingCapture = null
        if (ok && uri != null) onImage(uri)
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch { ImageFiles.copyToCache(context, uri)?.let(onImage) }
    }
    val activity = LocalActivity.current
    // The app declares CAMERA for its barcode scanner, so Android refuses to open even the system camera app
    // (SecurityException) until that permission is granted: ask for it first.
    fun launchCamera() {
        val uri = ImageFiles.newCaptureUri(context)
        pendingCapture = uri.toString()
        try {
            camera.launch(uri)
        } catch (_: ActivityNotFoundException) {
            pendingCapture = null
            android.widget.Toast.makeText(context, R.string.no_app_found, android.widget.Toast.LENGTH_SHORT).show()
        } catch (_: SecurityException) {
            pendingCapture = null
            android.widget.Toast.makeText(context, R.string.camera_permission_photo, android.widget.Toast.LENGTH_LONG).show()
        }
    }
    fun rationale() = activity != null && ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)
    var rationaleBefore by rememberSaveable { mutableStateOf(false) }
    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            launchCamera()
        } else {
            android.widget.Toast.makeText(context, R.string.camera_permission_photo, android.widget.Toast.LENGTH_LONG).show()
            // Refused for good earlier: Android answered without showing its dialog (no rationale before or after),
            // so the camera can only be allowed in the app's settings. A refusal made just now is respected.
            if (activity != null && !rationaleBefore && !rationale()) Intents.appSettings(context)
        }
    }
    return remember(camera, gallery, cameraPermission) {
        IngredientImagePicker(
            takePhoto = {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                    launchCamera()
                } else {
                    rationaleBefore = rationale()
                    cameraPermission.launch(Manifest.permission.CAMERA)
                }
            },
            pickFromGallery = {
                try {
                    gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                } catch (_: ActivityNotFoundException) {
                    android.widget.Toast.makeText(context, R.string.no_app_found, android.widget.Toast.LENGTH_SHORT).show()
                }
            },
        )
    }
}

@Composable
fun IngredientSourceSheet(onDismiss: () -> Unit, onCamera: () -> Unit, onGallery: () -> Unit, title: String = stringResource(R.string.scan_ingredients)) {
    AppSheet(onDismiss = onDismiss, title = title, icon = Icons.Default.DocumentScanner) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp).padding(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SheetOption(Icons.Default.PhotoCamera, stringResource(R.string.take_photo), onCamera)
            SheetOption(Icons.Default.PhotoLibrary, stringResource(R.string.choose_gallery), onGallery)
        }
    }
}

@Composable
private fun SheetOption(icon: ImageVector, text: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(14.dp))
        Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun StatCard(icon: ImageVector, color: Color, value: Int, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(32.dp).clip(CircleShape).background(color), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text("$value", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(
                label,
                fontSize = 11.5.sp,
                lineHeight = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ActionCard(icon: ImageVector, title: String, subtitle: String, filled: Boolean, onClick: () -> Unit, large: Boolean = false) {
    val shape = RoundedCornerShape(if (large) 20.dp else 16.dp)
    val bg = if (filled) BrandGreen else MaterialTheme.colorScheme.surface
    val titleColor = if (filled) Color.White else brandTextColor()
    val subColor = if (filled) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(shape)
            .background(bg)
            .then(if (filled) Modifier else Modifier.border(1.2.dp, BrandGreen.copy(alpha = 0.7f), shape))
            .clickable(onClick = onClick)
            .padding(horizontal = if (large) 20.dp else 15.dp, vertical = if (large) 24.dp else 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Scan code and Scan ingredients use the large size: taller card, bigger icon and text.
        Icon(icon, contentDescription = null, tint = if (filled) Color.White else BrandGreen, modifier = Modifier.size(if (large) 48.dp else 32.dp))
        Spacer(Modifier.width(if (large) 18.dp else 12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = if (large) 20.sp else 15.5.sp, fontWeight = FontWeight.Bold, color = titleColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (large) Spacer(Modifier.height(2.dp))
            Text(subtitle, fontSize = if (large) 15.sp else 12.sp, color = subColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = if (filled) Color.White else BrandGreen, modifier = Modifier.size(if (large) 28.dp else 22.dp))
    }
}

/** One scanned product, used on the home screen and in the history list. */
@Composable
fun HistoryRow(item: ScanHistoryEntity, modifier: Modifier = Modifier, trailing: @Composable (() -> Unit)? = null, onClick: () -> Unit) {
    val status = item.status
    val details = remember(item.resultJson) { HistoryDetails.parse(item.resultJson) }
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(48.dp)) {
            Box(
                Modifier.fillMaxSize().clip(CircleShape).background(statusColor(status).copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                if (details.imageUrl.isNotBlank()) {
                    AsyncImage(model = details.imageUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Icon(
                        if (item.scanType == "BARCODE") Icons.Default.QrCodeScanner else Icons.Default.DocumentScanner,
                        contentDescription = null,
                        tint = statusColor(status),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (item.scanType == "BARCODE") Icons.Default.QrCodeScanner else Icons.Default.DocumentScanner,
                    contentDescription = null,
                    tint = BrandGreen,
                    modifier = Modifier.size(11.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            val name = item.productName.ifBlank {
                stringResource(R.string.scanned_label) + " · " +
                    java.text.DateFormat.getDateInstance(java.text.DateFormat.MEDIUM).format(java.util.Date(item.timestamp))
            }
            Text(name, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusBadge(status, compact = true)
                Text(
                    DateUtils.getRelativeTimeSpanString(item.timestamp, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString(),
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(6.dp))
        if (trailing != null) trailing() else Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun HomeAdBanner(onExplore: () -> Unit, onCloseAds: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 8.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(onClick = onExplore)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(MushboohAmber.copy(alpha = 0.18f))
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                ) {
                    Text(stringResource(R.string.ad_tag), fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = MushboohAmber)
                }
                Text(
                    stringResource(R.string.ad_banner_title),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                stringResource(R.string.ad_banner_sub),
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(6.dp))
        Box(
            Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(BrandGreen)
                .clickable(onClick = onExplore)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            Text(stringResource(R.string.ad_learn_more), color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
        Spacer(Modifier.width(4.dp))
        Box(
            Modifier
                .size(24.dp)
                .clip(CircleShape)
                .clickable(onClick = onCloseAds),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.nav_remove_ads), tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun RemoveAdsHomeCard(adRemainingSec: Long, onClick: () -> Unit) {
    val active = adRemainingSec > 0L
    val shape = RoundedCornerShape(16.dp)
    val bg = if (active) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MushboohAmber.copy(alpha = 0.08f)
    val borderColor = if (active) BrandGreen.copy(alpha = 0.45f) else MushboohAmber.copy(alpha = 0.40f)
    val badgeBg = if (active) BrandGreen else MaterialTheme.colorScheme.primaryContainer
    val badgeTextColor = if (active) Color.White else brandTextColor()
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(shape)
            .background(bg)
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (active) BrandGreen.copy(alpha = 0.16f) else MushboohAmber.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Default.WorkspacePremium,
                contentDescription = null,
                tint = if (active) BrandGreen else MushboohAmber,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(if (active) R.string.remove_ads_active_title else R.string.nav_remove_ads),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                if (active) stringResource(R.string.remove_ads_active_remaining, formatCountdown(adRemainingSec))
                else stringResource(R.string.remove_ads_home_sub),
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(badgeBg)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                if (active) formatCountdown(adRemainingSec) else stringResource(R.string.nav_remove_ads),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = badgeTextColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun HomeFeatureCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    leading: @Composable () -> Unit,
) {
    SoftCard(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        onClick = onClick,
        padding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                leading()
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = BrandGreen,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun ProphetPalmEmblem() {
    Canvas(Modifier.size(26.dp)) {
        val w = size.width
        val h = size.height
        val trunk = Path().apply {
            moveTo(w * 0.45f, h * 0.88f)
            quadraticTo(w * 0.46f, h * 0.56f, w * 0.50f, h * 0.34f)
            lineTo(w * 0.55f, h * 0.34f)
            quadraticTo(w * 0.53f, h * 0.58f, w * 0.54f, h * 0.88f)
            close()
        }
        drawPath(trunk, BrandGreenDark)

        val leafStroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val crown = Offset(w * 0.52f, h * 0.33f)
        val fronds = listOf(
            Offset(w * 0.28f, h * 0.16f) to Offset(w * 0.14f, h * 0.28f),
            Offset(w * 0.24f, h * 0.28f) to Offset(w * 0.12f, h * 0.44f),
            Offset(w * 0.46f, h * 0.14f) to Offset(w * 0.36f, h * 0.10f),
            Offset(w * 0.72f, h * 0.16f) to Offset(w * 0.86f, h * 0.26f),
            Offset(w * 0.74f, h * 0.30f) to Offset(w * 0.86f, h * 0.44f),
        )
        fronds.forEach { (ctrl, end) ->
            drawPath(
                Path().apply {
                    moveTo(crown.x, crown.y)
                    quadraticTo(ctrl.x, ctrl.y, end.x, end.y)
                },
                BrandGreen,
                style = leafStroke,
            )
        }
        drawOval(BrandGreenDark, Offset(w * 0.26f, h * 0.78f), androidx.compose.ui.geometry.Size(w * 0.18f, h * 0.12f))
        drawOval(BrandGreen, Offset(w * 0.55f, h * 0.78f), androidx.compose.ui.geometry.Size(w * 0.20f, h * 0.12f))
    }
}

@Composable
private fun CertShieldEmblem() {
    Canvas(Modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val shield = Path().apply {
            moveTo(w * 0.50f, h * 0.08f)
            lineTo(w * 0.86f, h * 0.22f)
            lineTo(w * 0.86f, h * 0.52f)
            quadraticTo(w * 0.84f, h * 0.78f, w * 0.50f, h * 0.92f)
            quadraticTo(w * 0.16f, h * 0.78f, w * 0.14f, h * 0.52f)
            lineTo(w * 0.14f, h * 0.22f)
            close()
        }
        drawPath(shield, BrandGreen)
        val check = Path().apply {
            moveTo(w * 0.33f, h * 0.52f)
            lineTo(w * 0.46f, h * 0.65f)
            lineTo(w * 0.70f, h * 0.37f)
        }
        drawPath(check, Color.White, style = Stroke(width = w * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
