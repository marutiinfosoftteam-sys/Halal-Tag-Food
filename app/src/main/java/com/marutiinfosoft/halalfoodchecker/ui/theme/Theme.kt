package com.marutiinfosoft.halalfoodchecker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.marutiinfosoft.halalfoodchecker.data.HalalStatus
import com.marutiinfosoft.halalfoodchecker.data.ThemeMode

val BrandGreen = Color(0xFF4BB583)
val BrandGreenDark = Color(0xFF2E8C62)
val Accent = Color(0xFF45B27F)
val HalalGreen = Color(0xFF28A75E)
val HaramRed = Color(0xFFE53935)
val MushboohAmber = Color(0xFFF29D12)
val UnknownGrey = Color(0xFF8A9199)
val InkDark = Color(0xFF333940)

private val Light = lightColorScheme(
    primary = BrandGreen,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE1F5EB),
    onPrimaryContainer = Color(0xFF18663E),
    secondary = Accent,
    onSecondary = Color.White,
    tertiary = MushboohAmber,
    background = Color(0xFFFAFAFA),
    onBackground = InkDark,
    surface = Color.White,
    onSurface = InkDark,
    surfaceVariant = Color(0xFFF2F4F3),
    onSurfaceVariant = Color(0xFF6B7178),
    outline = Color(0xFFCDE9DA),
    outlineVariant = Color(0xFFE4E7E6),
    error = HaramRed,
    secondaryContainer = Color(0xFFDDF3E8),
    onSecondaryContainer = Color(0xFF18663E),
    surfaceTint = BrandGreen,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7F8F8),
    surfaceContainer = Color(0xFFF2F4F3),
    surfaceContainerHigh = Color(0xFFFFFFFF),
    surfaceContainerHighest = Color(0xFFE9ECEB),
    errorContainer = Color(0xFFFDE7E7),
    onErrorContainer = Color(0xFF7A1C1C),
)

private val Dark = darkColorScheme(
    primary = Color(0xFF48B07F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1A3E2D),
    onPrimaryContainer = Color(0xFFBFEAD4),
    secondary = Accent,
    onSecondary = Color.White,
    tertiary = MushboohAmber,
    background = Color(0xFF101513),
    onBackground = Color(0xFFE3E7E5),
    surface = Color(0xFF1A201D),
    onSurface = Color(0xFFE3E7E5),
    surfaceVariant = Color(0xFF242B28),
    onSurfaceVariant = Color(0xFFA9B2AE),
    outline = Color(0xFF2F4A3D),
    outlineVariant = Color(0xFF2C3330),
    error = Color(0xFFFF6B66),
    secondaryContainer = Color(0xFF234536),
    onSecondaryContainer = Color(0xFFBFEAD4),
    surfaceTint = Color(0xFF48B07F),
    surfaceContainerLowest = Color(0xFF0C100E),
    surfaceContainerLow = Color(0xFF161C19),
    surfaceContainer = Color(0xFF1C2320),
    surfaceContainerHigh = Color(0xFF222A26),
    surfaceContainerHighest = Color(0xFF2A322E),
    errorContainer = Color(0xFF4A1E1E),
    onErrorContainer = Color(0xFFFFDAD6),
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp),
    headlineSmall = TextStyle(fontSize = 19.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp),
    titleLarge = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold, lineHeight = 23.sp),
    titleMedium = TextStyle(fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontSize = 14.5.sp, lineHeight = 20.sp),
    bodyMedium = TextStyle(fontSize = 12.5.sp, lineHeight = 17.sp),
    bodySmall = TextStyle(fontSize = 11.5.sp, lineHeight = 15.sp),
    labelLarge = TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold),
)

@Composable
fun HalalTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(colorScheme = if (dark) Dark else Light, typography = AppTypography, content = content)
}

fun statusColor(status: HalalStatus): Color = when (status) {
    HalalStatus.HALAL -> HalalGreen
    HalalStatus.HARAM -> HaramRed
    HalalStatus.MUSHBOOH -> MushboohAmber
    HalalStatus.UNKNOWN -> UnknownGrey
}
