@file:OptIn(ExperimentalMaterial3Api::class)

package com.marutiinfosoft.halalfoodchecker.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marutiinfosoft.halalfoodchecker.R
import com.marutiinfosoft.halalfoodchecker.data.HalalStatus
import com.marutiinfosoft.halalfoodchecker.data.Origin
import com.marutiinfosoft.halalfoodchecker.ui.theme.Accent
import com.marutiinfosoft.halalfoodchecker.ui.theme.HalalGreen
import com.marutiinfosoft.halalfoodchecker.ui.theme.HaramRed
import com.marutiinfosoft.halalfoodchecker.ui.theme.MushboohAmber
import com.marutiinfosoft.halalfoodchecker.ui.theme.statusColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Green app bar. Shows the menu button for top-level screens and a back arrow otherwise. */
@Composable
fun AppTopBar(
    title: String,
    onMenu: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {},
) {
    TopAppBar(
        title = { Text(title, fontSize = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold) },
        navigationIcon = {
            when {
                onMenu != null -> IconButton(onClick = onMenu) {
                    Icon(Icons.Default.Menu, contentDescription = stringResource(R.string.menu))
                }
                onBack != null -> IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                }
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
            actionIconContentColor = Color.White,
        ),
    )
}

@Composable
fun statusLabel(status: HalalStatus): String = stringResource(
    when (status) {
        HalalStatus.HALAL -> R.string.status_halal
        HalalStatus.HARAM -> R.string.status_haram
        HalalStatus.MUSHBOOH -> R.string.status_mushbooh
        HalalStatus.UNKNOWN -> R.string.status_unknown
    }
)

/** Filled pill with the status name ("HALAL", "MUSHBOOH", "HARAM"). */
@Composable
fun StatusBadge(status: HalalStatus, modifier: Modifier = Modifier, compact: Boolean = false) {
    Box(
        modifier
            .clip(RoundedCornerShape(9.dp))
            .background(statusColor(status))
            .padding(horizontal = if (compact) 8.dp else 12.dp, vertical = if (compact) 3.dp else 5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            statusLabel(status).uppercase(),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = if (compact) 11.sp else 12.5.sp,
            maxLines = 1,
        )
    }
}

/** Outlined pill used for the user's VIN / ENZ / ALV choices. */
@Composable
fun StatusOutlinePill(status: HalalStatus, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val color = statusColor(status)
    Box(
        modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.12f))
            .border(1.5.dp, color.copy(alpha = 0.7f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        val icon = when (status) {
            HalalStatus.HALAL -> "✓ "
            HalalStatus.HARAM -> "✕ "
            else -> "⚠ "
        }
        Text(
            icon + statusLabel(status).uppercase(),
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 10.5.sp,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Rounded card with the soft border used across the app. */
@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    container: Color = MaterialTheme.colorScheme.surfaceVariant,
    border: Color = MaterialTheme.colorScheme.outlineVariant,
    padding: PaddingValues = PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    val colors = CardDefaults.cardColors(containerColor = container)
    val elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier, shape = shape, colors = colors, elevation = elevation, border = BorderStroke(1.dp, border)) {
            Column(Modifier.padding(padding), content = content)
        }
    } else {
        Card(modifier = modifier, shape = shape, colors = colors, elevation = elevation, border = BorderStroke(1.dp, border)) {
            Column(Modifier.padding(padding), content = content)
        }
    }
}

/** Emoji on a tinted rounded square, used instead of photos. */
@Composable
fun EmojiTile(emoji: String, size: Dp, background: Color = MaterialTheme.colorScheme.primaryContainer, corner: Dp = 18.dp) {
    Box(
        Modifier.size(size).clip(RoundedCornerShape(corner)).background(background),
        contentAlignment = Alignment.Center,
    ) {
        Text(emoji, fontSize = (size.value * 0.5f).sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun IconCircle(icon: ImageVector, tint: Color, background: Color, size: Dp = 48.dp) {
    Box(Modifier.size(size).clip(CircleShape).background(background), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.55f))
    }
}

/** Row with an icon, a title, an optional subtitle and a chevron. */
@Composable
fun NavRow(title: String, subtitle: String? = null, leading: @Composable (() -> Unit)? = null, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(16.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = brandTextColor())
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun brandTextColor(): Color = if (MaterialTheme.colorScheme.background.luminanceIsDark()) Color(0xFF7BE2AE) else com.marutiinfosoft.halalfoodchecker.ui.theme.BrandGreenDark

private fun Color.luminanceIsDark(): Boolean = (0.299 * red + 0.587 * green + 0.114 * blue) < 0.5

@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        modifier = modifier.padding(start = 20.dp, top = 16.dp, bottom = 6.dp),
        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.5.sp),
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
fun EmptyState(icon: ImageVector, title: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f), modifier = Modifier.size(56.dp))
        Spacer(Modifier.height(10.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        if (subtitle != null) {
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f), textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun LoadingBox(text: String) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        androidx.compose.material3.CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(16.dp))
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.White),
    ) { Text(text, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) }
}

@Composable
fun originLabel(origin: Origin): String = stringResource(
    when (origin) {
        Origin.PORK -> R.string.origin_pork
        Origin.ANIMAL -> R.string.origin_animal
        Origin.INSECTS -> R.string.origin_insects
        Origin.ALCOHOL -> R.string.origin_alcohol
        Origin.VEGETABLE -> R.string.origin_vegetable
        Origin.PETROLEUM -> R.string.origin_petroleum
        Origin.SYNTHETIC -> R.string.origin_synthetic
        Origin.MINERAL -> R.string.origin_mineral
    }
)

@Composable
fun toxicityLabel(level: Int): String = stringResource(
    when (level) {
        1 -> R.string.tox_1
        2 -> R.string.tox_2
        3 -> R.string.tox_3
        4 -> R.string.tox_4
        else -> R.string.tox_5
    }
)

/** Half-circle gauge (red - orange - yellow - green) with a needle for toxicity levels 1..5. */
@Composable
fun ToxicityGauge(level: Int, modifier: Modifier = Modifier.size(width = 48.dp, height = 26.dp)) {
    val needle = MaterialTheme.colorScheme.onSurface
    Canvas(modifier) {
        val stroke = size.height * 0.42f
        val radius = minOf(size.width / 2f, size.height) - stroke / 2f
        val center = Offset(size.width / 2f, size.height)
        val topLeft = Offset(center.x - radius, center.y - radius)
        val arc = Size(radius * 2, radius * 2)
        val colors = listOf(HaramRed, Color(0xFFFF8A1F), Color(0xFFFFC928), Color(0xFFB4D334), HalalGreen)
        colors.forEachIndexed { i, c ->
            drawArc(c, 180f + i * 36f, 36.5f, useCenter = false, topLeft = topLeft, size = arc, style = Stroke(stroke))
        }
        // Level 1 (least toxic) points to green on the right, level 5 to red on the left.
        val angle = PI * (level.coerceIn(1, 5) - 1) / 4.0
        val len = radius * 0.95f
        val end = Offset(center.x + (len * cos(angle)).toFloat(), center.y - (len * sin(angle)).toFloat())
        drawLine(needle, center, end, strokeWidth = size.height * 0.1f, cap = StrokeCap.Round)
        drawCircle(needle, radius = size.height * 0.09f, center = center)
    }
}

@Composable
fun LegendDot(color: Color) {
    Box(Modifier.size(12.dp).clip(CircleShape).background(color))
}

/** The locale of the current configuration (observable, so text updates if the language changes). */
@Composable
fun appLocale(): java.util.Locale = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]

/** Localised name of a school of jurisprudence. */
@Composable
fun madhabLabel(m: com.marutiinfosoft.halalfoodchecker.data.engine.Madhab): String = stringResource(
    when (m) {
        com.marutiinfosoft.halalfoodchecker.data.engine.Madhab.HANAFI -> R.string.madhab_hanafi
        com.marutiinfosoft.halalfoodchecker.data.engine.Madhab.SHAFII -> R.string.madhab_shafii
        com.marutiinfosoft.halalfoodchecker.data.engine.Madhab.MALIKI -> R.string.madhab_maliki
        com.marutiinfosoft.halalfoodchecker.data.engine.Madhab.HANBALI -> R.string.madhab_hanbali
        com.marutiinfosoft.halalfoodchecker.data.engine.Madhab.JAFARI -> R.string.madhab_jafari
    }
)
