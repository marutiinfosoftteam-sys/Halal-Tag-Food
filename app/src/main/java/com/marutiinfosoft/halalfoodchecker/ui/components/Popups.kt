@file:OptIn(ExperimentalMaterial3Api::class)

package com.marutiinfosoft.halalfoodchecker.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marutiinfosoft.halalfoodchecker.data.Prefs
import kotlinx.coroutines.delay
import java.util.Locale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.marutiinfosoft.halalfoodchecker.R
import com.marutiinfosoft.halalfoodchecker.data.HalalStatus
import com.marutiinfosoft.halalfoodchecker.ui.theme.Accent
import com.marutiinfosoft.halalfoodchecker.ui.theme.BrandGreen
import com.marutiinfosoft.halalfoodchecker.ui.theme.statusColor

/**
 * The app's dialog: a rounded card whose green header carries a crescent-and-stars pattern and a round
 * medallion with the dialog's icon (or emoji). The body scrolls when it is taller than about 60% of the
 * screen, and the card never gets wider than 440dp, so it fits phones, tablets and landscape alike.
 */
@Composable
fun AppDialog(
    onDismiss: () -> Unit,
    title: String,
    icon: ImageVector? = null,
    emoji: String? = null,
    accent: Color = BrandGreen,
    subtitle: String? = null,
    confirmText: String? = null,
    onConfirm: (() -> Unit)? = null,
    confirmEnabled: Boolean = true,
    dismissText: String? = stringResource(R.string.cancel),
    content: @Composable ColumnScope.() -> Unit = {},
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val screenH = LocalConfiguration.current.screenHeightDp
        val maxBody = (screenH * 0.52f).coerceAtLeast(130f).dp
        Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp).imePadding(), contentAlignment = Alignment.Center) {
            Column(
                Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .shadow(16.dp, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface),
            ) {
                PopupHeader(accent, icon, emoji)
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    }
                }
                Column(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxBody)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    content = content,
                )
                PopupActions(accent, confirmText, onConfirm, confirmEnabled, dismissText, onDismiss)
            }
        }
    }
}

/** Header band of [AppDialog]: gradient, crescent & geometric stars motif, and crisp icon medallion. */
@Composable
private fun PopupHeader(accent: Color, icon: ImageVector?, emoji: String?) {
    Box(Modifier.fillMaxWidth().height(98.dp)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(68.dp)
                .background(Brush.linearGradient(listOf(accent, lerpWhite(accent, 0.24f)))),
        ) {
            Canvas(Modifier.fillMaxSize()) { drawHeaderPattern() }
        }
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-4).dp)
                .size(60.dp)
                .shadow(5.dp, CircleShape)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .padding(4.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            when {
                emoji != null -> Text(emoji, fontSize = 26.sp)
                icon != null -> Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(28.dp))
                else -> com.marutiinfosoft.halalfoodchecker.ui.AppLogo(size = 48.dp)
            }
        }
    }
}

private fun DrawScope.drawHeaderPattern() {
    val white = Color.White
    drawCircle(white.copy(alpha = 0.10f), radius = size.height * 0.95f, center = Offset(size.width * 0.06f, size.height * 0.1f))
    drawCircle(white.copy(alpha = 0.08f), radius = size.height * 0.7f, center = Offset(size.width * 0.96f, size.height * 1.05f))
    // Crescent: a disc with a second, shifted disc cut out of it.
    val r = size.height * 0.26f
    val c = Offset(size.width * 0.84f, size.height * 0.36f)
    val crescent = Path().apply {
        addOval(androidx.compose.ui.geometry.Rect(c, r))
        val cut = Path().apply { addOval(androidx.compose.ui.geometry.Rect(Offset(c.x + r * 0.45f, c.y - r * 0.25f), r * 0.9f)) }
        op(this, cut, androidx.compose.ui.graphics.PathOperation.Difference)
    }
    drawPath(crescent, white.copy(alpha = 0.32f))
    listOf(Offset(0.18f, 0.32f) to 0.09f, Offset(0.30f, 0.66f) to 0.06f, Offset(0.70f, 0.24f) to 0.05f).forEach { (p, s) ->
        sparkle(Offset(size.width * p.x, size.height * p.y), size.height * s, white.copy(alpha = 0.55f))
    }
}

private fun DrawScope.sparkle(center: Offset, r: Float, color: Color) {
    val inner = r * 0.3f
    drawPath(
        Path().apply {
            moveTo(center.x, center.y - r); lineTo(center.x + inner, center.y - inner); lineTo(center.x + r, center.y)
            lineTo(center.x + inner, center.y + inner); lineTo(center.x, center.y + r); lineTo(center.x - inner, center.y + inner)
            lineTo(center.x - r, center.y); lineTo(center.x - inner, center.y - inner); close()
        },
        color,
    )
}

private fun lerpWhite(c: Color, t: Float) = Color(c.red + (1 - c.red) * t, c.green + (1 - c.green) * t, c.blue + (1 - c.blue) * t, c.alpha)

@Composable
private fun PopupActions(
    accent: Color,
    confirmText: String?,
    onConfirm: (() -> Unit)?,
    confirmEnabled: Boolean,
    dismissText: String?,
    onDismiss: () -> Unit,
) {
    if (confirmText == null && dismissText == null) {
        Spacer(Modifier.height(10.dp))
        return
    }
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 20.dp, top = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (dismissText != null) {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(16.dp),
            ) { Text(dismissText, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        if (confirmText != null && onConfirm != null) {
            Button(
                onClick = onConfirm,
                enabled = confirmEnabled,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (accent == BrandGreen) Accent else accent, contentColor = Color.White),
            ) { Text(confirmText, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
    }
}

/** A selectable row used inside popups: optional leading content, label, optional description, check mark. */
@Composable
fun PopupOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    color: Color = BrandGreen,
    description: String? = null,
    leading: (@Composable () -> Unit)? = null,
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(shape)
            .background(if (selected) color.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant)
            .border(if (selected) 2.dp else 1.dp, if (selected) color else MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = if (selected) color else MaterialTheme.colorScheme.onSurface)
            if (!description.isNullOrBlank()) {
                Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Box(
            Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (selected) color else Color.Transparent)
                .border(2.dp, if (selected) color else MaterialTheme.colorScheme.outline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
        }
    }
}

/** Halal / Mushbooh / Haram picker shown as an [AppDialog] with one illustrated card per status. */
@Composable
fun StatusChooserDialog(
    title: String,
    current: HalalStatus?,
    onDismiss: () -> Unit,
    onChoose: (HalalStatus) -> Unit,
    resetLabel: String? = null,
    onReset: (() -> Unit)? = null,
) {
    AppDialog(onDismiss = onDismiss, title = title, emoji = "⚖️", subtitle = stringResource(R.string.status_choose_sub)) {
        listOf(HalalStatus.HALAL, HalalStatus.MUSHBOOH, HalalStatus.HARAM).forEach { s ->
            val color = statusColor(s)
            PopupOption(
                label = statusLabel(s),
                description = stringResource(
                    when (s) {
                        HalalStatus.HALAL -> R.string.status_desc_halal
                        HalalStatus.MUSHBOOH -> R.string.status_desc_mushbooh
                        else -> R.string.status_desc_haram
                    }
                ),
                selected = s == current,
                color = color,
                onClick = { onChoose(s) },
                leading = {
                    Box(Modifier.size(38.dp).clip(CircleShape).background(color), contentAlignment = Alignment.Center) {
                        Text(
                            when (s) {
                                HalalStatus.HALAL -> "✓"
                                HalalStatus.HARAM -> "✕"
                                else -> "!"
                            },
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                        )
                    }
                },
            )
        }
        if (resetLabel != null && onReset != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                resetLabel,
                color = BrandGreen,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onReset).padding(12.dp),
            )
        }
    }
}

/** Single-choice popup (settings units, theme, madhab...). */
@Composable
fun <T> ChoiceDialog(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onDismiss: () -> Unit,
    onSelect: (T) -> Unit,
    icon: ImageVector? = null,
    emoji: String? = null,
) {
    AppDialog(onDismiss = onDismiss, title = title, icon = icon, emoji = emoji) {
        options.forEach { (value, label) -> PopupOption(label = label, selected = value == selected, onClick = { onSelect(value) }) }
    }
}

/** Yes/no question; [destructive] paints it red for deletions. */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    icon: ImageVector? = null,
    destructive: Boolean = false,
) {
    AppDialog(
        onDismiss = onDismiss,
        title = title,
        icon = icon,
        accent = if (destructive) MaterialTheme.colorScheme.error else BrandGreen,
        confirmText = confirmText,
        onConfirm = onConfirm,
    ) {
        Text(message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

/**
 * The app's bottom sheet: green handle, a header with an icon tile, the title and a close button, and
 * content that stays above the keyboard.
 */
@Composable
fun AppSheet(
    onDismiss: () -> Unit,
    title: String,
    icon: ImageVector? = null,
    emoji: String? = null,
    fullHeight: Boolean = false,
    /** Header as "✕  Title" (close button first), without the icon tile. */
    closeFirst: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
        dragHandle = {
            Box(Modifier.padding(top = 10.dp, bottom = 4.dp).size(width = 44.dp, height = 5.dp).clip(CircleShape).background(BrandGreen.copy(alpha = 0.55f)))
        },
    ) {
        BoxWithConstraints {
            val modifier = if (fullHeight) Modifier.heightIn(min = maxHeight * 0.9f) else Modifier
            Column(modifier.fillMaxWidth().navigationBarsPadding().imePadding()) {
                if (closeFirst) {
                    Row(Modifier.fillMaxWidth().padding(start = 6.dp, end = 20.dp, top = 4.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = stringResource(R.string.close)) }
                        Spacer(Modifier.width(6.dp))
                        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                } else Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 6.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (icon != null || emoji != null) {
                        Box(
                            Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (emoji != null) Text(emoji, fontSize = 20.sp)
                            else Icon(icon!!, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                    }
                    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = stringResource(R.string.close)) }
                }
                content()
            }
        }
    }
}

/** Observes [Prefs.adFreeUntilMs] and emits live whole remaining seconds while ad-free is active. */
@Composable
fun rememberAdFreeRemainingSeconds(prefs: Prefs): Long {
    val untilMs by prefs.adFreeUntilMs.collectAsStateWithLifecycle()
    var remaining by remember(untilMs) { mutableLongStateOf(Prefs.remainingAdFreeSeconds(untilMs)) }
    LaunchedEffect(untilMs) {
        remaining = Prefs.remainingAdFreeSeconds(untilMs)
        while (untilMs > System.currentTimeMillis()) {
            delay(1000L)
            remaining = Prefs.remainingAdFreeSeconds(untilMs)
        }
        remaining = 0L
    }
    return remaining
}

/** Formats seconds as MM:SS for ad-free countdown badges. */
fun formatCountdown(seconds: Long): String =
    String.format(Locale.US, "%02d:%02d", seconds / 60L, seconds % 60L)

/**
 * Remove Ads popup under Premium and on Home: plays a brief 3-second sponsor spotlight
 * to unlock 10 minutes ad-free, or displays the active countdown and reset control.
 */
@Composable
fun RemoveAdsDialog(prefs: Prefs, onDismiss: () -> Unit) {
    val remaining = rememberAdFreeRemainingSeconds(prefs)
    val isActive = remaining > 0L
    var previewSeconds by remember { mutableIntStateOf(0) }
    val watching = previewSeconds > 0

    LaunchedEffect(watching) {
        if (!watching) return@LaunchedEffect
        while (previewSeconds > 0) {
            delay(1000L)
            previewSeconds -= 1
        }
        prefs.activateAdFree10Minutes()
    }

    AppDialog(
        onDismiss = onDismiss,
        title = stringResource(R.string.remove_ads_title),
        subtitle = stringResource(R.string.remove_ads_sub),
        icon = Icons.Default.WorkspacePremium,
        accent = BrandGreen,
        confirmText = when {
            watching -> null
            isActive -> stringResource(R.string.remove_ads_extend)
            else -> stringResource(R.string.remove_ads_activate_btn)
        },
        onConfirm = if (watching) null else ({ previewSeconds = 3 }),
        dismissText = stringResource(R.string.close),
    ) {
        when {
            watching -> {
                val animatedProgress by animateFloatAsState(
                    targetValue = (4 - previewSeconds).coerceIn(1, 3) / 3f,
                    label = "adPreviewProgress",
                )
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                        .border(1.dp, BrandGreen.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        stringResource(R.string.remove_ads_watching_title, previewSeconds),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = brandTextColor(),
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        stringResource(R.string.remove_ads_watching_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                        color = BrandGreen,
                        trackColor = BrandGreen.copy(alpha = 0.2f),
                    )
                }
            }
            isActive -> {
                val progress = (remaining.toFloat() / (Prefs.TEN_MINUTES_AD_FREE_MS / 1000f)).coerceIn(0f, 1f)
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                        .border(1.dp, BrandGreen.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        stringResource(R.string.remove_ads_active_title),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = brandTextColor(),
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        stringResource(R.string.remove_ads_active_remaining, formatCountdown(remaining)),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrandGreen,
                        textAlign = TextAlign.Center,
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                        color = BrandGreen,
                        trackColor = BrandGreen.copy(alpha = 0.2f),
                    )
                    Text(
                        stringResource(R.string.remove_ads_show_again),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { prefs.clearAdFree() }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
            else -> {
                val features = listOf(
                    stringResource(R.string.remove_ads_feat_1),
                    stringResource(R.string.remove_ads_feat_2),
                    stringResource(R.string.remove_ads_feat_3),
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    features.forEach { feat ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier.size(24.dp).clip(CircleShape).background(BrandGreen.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(15.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(feat, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}
