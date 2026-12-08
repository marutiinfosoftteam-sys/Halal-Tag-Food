@file:OptIn(ExperimentalMaterial3Api::class)

package com.marutiinfosoft.halalfoodchecker.ui.screens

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.NoMeals
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RiceBowl
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marutiinfosoft.halalfoodchecker.HalalApp
import com.marutiinfosoft.halalfoodchecker.R
import com.marutiinfosoft.halalfoodchecker.data.FastingType
import com.marutiinfosoft.halalfoodchecker.data.LiquidUnit
import com.marutiinfosoft.halalfoodchecker.data.TrackerEntry
import com.marutiinfosoft.halalfoodchecker.data.WeightUnit
import com.marutiinfosoft.halalfoodchecker.ui.components.AppTopBar
import com.marutiinfosoft.halalfoodchecker.ui.components.ConfirmDialog
import com.marutiinfosoft.halalfoodchecker.ui.components.EmojiTile
import com.marutiinfosoft.halalfoodchecker.ui.components.SoftCard
import com.marutiinfosoft.halalfoodchecker.ui.components.appLocale
import com.marutiinfosoft.halalfoodchecker.ui.theme.Accent
import com.marutiinfosoft.halalfoodchecker.ui.theme.BrandGreen
import com.marutiinfosoft.halalfoodchecker.ui.theme.BrandGreenDark
import com.marutiinfosoft.halalfoodchecker.ui.theme.HalalGreen
import com.marutiinfosoft.halalfoodchecker.ui.theme.HaramRed
import com.marutiinfosoft.halalfoodchecker.ui.theme.MushboohAmber
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

private const val KG_PER_LB = 0.45359237
private const val ML_PER_FL_OZ = 29.5735

/** Shown in the Weight and Height fields until the user enters a value. */
private const val ZERO_METRIC = "0.0"
private const val WATER_GLASSES = 12
private const val WATER_GLASS_ML = 250
private val WaterBlue = Color(0xFF1E88E5)
private val MoodYellow = Color(0xFFF4C524)

fun formatWater(ml: Double, unit: LiquidUnit): String = when (unit) {
    LiquidUnit.LITRE -> String.format(Locale.US, "%.1f L", ml / 1000.0)
    LiquidUnit.FL_OZ -> String.format(Locale.US, "%.0f fl oz", ml / ML_PER_FL_OZ)
}

fun formatWeight(kg: Double, unit: WeightUnit, signed: Boolean = false): String {
    val value = if (unit == WeightUnit.KG) kg else kg / KG_PER_LB
    val label = if (unit == WeightUnit.KG) "kg" else "lb"
    return String.format(Locale.US, if (signed) "%+.1f %s" else "%.1f %s", value, label)
}

/** Normalizes localized Arabic/Persian/comma numeric strings to an ASCII Double. */
private fun parseDecimalInput(raw: String): Double? {
    val normalized = buildString(raw.length) {
        for (ch in raw.trim()) {
            when {
                ch in '0'..'9' -> append(ch)
                ch == '.' || ch == ',' || ch == '\u066B' -> append('.')
                ch.isDigit() -> append(('0'.code + Character.getNumericValue(ch)).toChar())
            }
        }
    }
    return normalized.toDoubleOrNull()
}

private fun sanitizeNumericField(raw: String, maxLen: Int = 6): String {
    var dotSeen = false
    return buildString {
        for (ch in raw) {
            if (length >= maxLen) break
            when {
                ch in '0'..'9' -> append(ch)
                ch.isDigit() -> append(('0'.code + Character.getNumericValue(ch)).toChar())
                (ch == '.' || ch == ',' || ch == '\u066B') && !dotSeen -> {
                    dotSeen = true
                    append('.')
                }
            }
        }
    }
}

@Composable
fun TrackerScreen(
    app: HalalApp,
    onMenu: () -> Unit,
    onSettings: () -> Unit,
    onProphetFoods: () -> Unit,
    onOpenDay: (LocalDate) -> Unit,
) {
    val today = remember { LocalDate.now() }
    var monthText by rememberSaveable { mutableStateOf(YearMonth.from(today).toString()) }
    val month = YearMonth.parse(monthText)
    var pickDate by rememberSaveable { mutableStateOf(false) }
    val weekStart by app.prefs.weekStart.collectAsStateWithLifecycle()
    val weightUnit by app.prefs.weightUnit.collectAsStateWithLifecycle()

    val monthEntries by remember(monthText) { app.repository.trackerRange(month.atDay(1), month.atEndOfMonth()) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val last30 by remember { app.repository.trackerRange(today.minusDays(29), today) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val byDate = remember(monthEntries) { monthEntries.associateBy { it.date } }

    Scaffold(
        topBar = {
            AppTopBar(stringResource(R.string.nav_tracker), onMenu = onMenu, actions = {
                IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.nav_settings)) }
            })
        },
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilledIconButton(
                        onClick = { monthText = month.minusMonths(1).toString() },
                        modifier = Modifier.size(40.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = BrandGreen),
                    ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = stringResource(R.string.previous), tint = Color.White) }
                    Text(
                        month.atDay(1).format(DateTimeFormatter.ofPattern("LLLL yyyy", appLocale())).replaceFirstChar { it.titlecase() },
                        modifier = Modifier.weight(1f).clickable { pickDate = true }.padding(6.dp),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleLarge,
                    )
                    FilledIconButton(
                        onClick = { monthText = month.plusMonths(1).toString() },
                        modifier = Modifier.size(40.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = BrandGreen),
                    ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = stringResource(R.string.next), tint = Color.White) }
                }
            }
            item { MonthGrid(month, today, weekStart.isoDay, byDate) { onOpenDay(it) } }
            item {
                SoftCard(Modifier.fillMaxWidth(), onClick = onProphetFoods) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        EmojiTile("🌴", 46.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.nav_prophet), style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(R.string.prophet_card_sub), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = BrandGreen)
                    }
                }
            }
            item { WeightChartCard(last30, today, weightUnit) }
            item { WellnessSummaryCard(app, last30) }
        }
    }

    if (pickDate) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = month.atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) =
                    Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneOffset.UTC).toLocalDate() <= today
            },
        )
        DatePickerDialog(
            onDismissRequest = { pickDate = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        val d = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                        monthText = YearMonth.from(d).toString()
                        onOpenDay(d)
                    }
                    pickDate = false
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = { TextButton(onClick = { pickDate = false }) { Text(stringResource(R.string.cancel)) } },
        ) { DatePicker(state) }
    }
}

@Composable
private fun MonthGrid(month: YearMonth, today: LocalDate, weekStartIso: Int, entries: Map<String, TrackerEntry>, onDay: (LocalDate) -> Unit) {
    val first = month.atDay(1)
    val offset = ((first.dayOfWeek.value - weekStartIso) + 7) % 7
    val days = month.lengthOfMonth()
    val cells = offset + days
    val rows = (cells + 6) / 7
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth()) {
            for (i in 0 until 7) {
                val dow = DayOfWeek.of(((weekStartIso - 1 + i) % 7) + 1)
                Text(
                    dow.getDisplayName(TextStyle.SHORT, appLocale()).uppercase(Locale.ROOT),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (c in 0 until 7) {
                    val dayNum = r * 7 + c - offset + 1
                    Box(Modifier.weight(1f).aspectRatio(0.80f)) {
                        if (dayNum in 1..days) {
                            val date = month.atDay(dayNum)
                            val entry = entries[date.toString()]
                            val isToday = date == today
                            val future = date.isAfter(today)
                            val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
                            val bg = when {
                                isToday -> BrandGreen
                                future -> if (dark) Color(0xFF2B3033) else Color(0xFFE3E5E7)
                                else -> if (dark) Color(0xFF353B3F) else Color(0xFFF0F1F2)
                            }
                            Column(
                                Modifier
                                    .fillMaxSize()
                                    .shadow(if (future || isToday) 0.dp else 1.dp, RoundedCornerShape(12.dp))
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bg)
                                    .then(if (future) Modifier else Modifier.clickable { onDay(date) })
                                    .padding(top = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    "$dayNum",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = when {
                                        isToday -> Color.White
                                        future -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                        else -> MaterialTheme.colorScheme.onSurface
                                    },
                                )
                                if (entry != null) DayCellIcons(entry, onGreen = isToday)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Full-screen daily wellness & fasting detail matching the reference screenshots:
 * Fasting + Fasting type + Suhur, 12-glass Hydration Tracker, Weight & Height + BMI,
 * Sleep & Energy side by side, Mood selector, and Day Note (auto-saved on changes).
 */
@Composable
fun TrackerDayScreen(app: HalalApp, dateIso: String, onBack: () -> Unit) {
    val date = remember(dateIso) { runCatching { LocalDate.parse(dateIso) }.getOrElse { LocalDate.now() } }
    val scope = rememberCoroutineScope()
    val liquid by app.prefs.liquidUnit.collectAsStateWithLifecycle()
    val weightUnit by app.prefs.weightUnit.collectAsStateWithLifecycle()

    var loaded by remember(dateIso) { mutableStateOf(false) }
    var hasEdits by rememberSaveable(dateIso) { mutableStateOf(false) }
    var fasted by rememberSaveable(dateIso) { mutableStateOf(false) }
    var fastingType by rememberSaveable(dateIso) { mutableStateOf<FastingType?>(null) }
    var suhur by rememberSaveable(dateIso) { mutableStateOf(false) }
    var waterMl by rememberSaveable(dateIso) { mutableStateOf<Int?>(null) }
    var weightText by rememberSaveable(dateIso) { mutableStateOf("") }
    var heightText by rememberSaveable(dateIso) { mutableStateOf("") }
    var sleepMin by rememberSaveable(dateIso) { mutableStateOf<Int?>(null) }
    var sleepQuality by rememberSaveable(dateIso) { mutableStateOf<Int?>(null) }
    var energy by rememberSaveable(dateIso) { mutableStateOf<Int?>(null) }
    var mood by rememberSaveable(dateIso) { mutableStateOf<Int?>(null) }
    var note by rememberSaveable(dateIso) { mutableStateOf("") }
    var confirmClear by rememberSaveable(dateIso) { mutableStateOf(false) }

    fun buildEntry(): TrackerEntry {
        val parsedWeight = parseDecimalInput(weightText)?.takeIf { it in 1.0..700.0 }?.let {
            if (weightUnit == WeightUnit.KG) it else it * KG_PER_LB
        }
        val parsedHeight = parseDecimalInput(heightText)?.takeIf { it in 30.0..300.0 }
        return TrackerEntry(
            date = date.toString(),
            fasted = fasted,
            suhur = if (fasted) suhur else false,
            waterMl = waterMl,
            sleepMinutes = sleepMin,
            energy = energy,
            weightKg = parsedWeight,
            fastingType = if (fasted) fastingType?.name else null,
            heightCm = parsedHeight,
            sleepQuality = sleepQuality,
            mood = mood,
            note = note.trim().takeIf { it.isNotEmpty() },
        )
    }

    fun persistNow() {
        if (!loaded) return
        hasEdits = true
        val entry = buildEntry()
        scope.launch { app.repository.saveTracker(entry) }
    }

    LaunchedEffect(dateIso) {
        val day = app.repository.trackerDay(date)
        val e = day.entry
        fasted = e.fasted
        fastingType = e.fastingType?.let { name -> FastingType.entries.firstOrNull { it.name == name } }
        suhur = e.suhur
        waterMl = e.waterMl
        // The day's own values, else the ones the user entered last, else 0.0 for a first-time user.
        val initW = e.weightKg ?: app.prefs.lastWeightKg ?: day.lastWeightKg
        weightText = initW?.let {
            val v = if (weightUnit == WeightUnit.KG) it else it / KG_PER_LB
            String.format(Locale.US, "%.1f", v)
        } ?: ZERO_METRIC
        val initH = e.heightCm ?: app.prefs.lastHeightCm ?: day.lastHeightCm
        heightText = initH?.let { String.format(Locale.US, "%.1f", it) } ?: ZERO_METRIC
        sleepMin = e.sleepMinutes
        sleepQuality = e.sleepQuality
        energy = e.energy
        mood = e.mood
        note = e.note.orEmpty()
        loaded = true
    }

    DisposableEffect(dateIso) {
        onDispose {
            if (loaded && hasEdits) {
                val entry = buildEntry()
                scope.launch { app.repository.saveTracker(entry) }
            }
        }
    }

    val locale = appLocale()
    val headerDate = remember(date, locale) {
        date.format(DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy", locale))
            .replaceFirstChar { it.titlecase() }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = headerDate,
                onBack = {
                    if (hasEdits) persistNow()
                    onBack()
                },
                actions = {
                    if (!buildEntry().isEmpty) {
                        IconButton(onClick = { confirmClear = true }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = stringResource(R.string.clear_day))
                        }
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // 1. Fasting switch
            SoftCard(Modifier.fillMaxWidth(), padding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)) {
                Row(
                    Modifier.fillMaxWidth().clickable {
                        fasted = !fasted
                        if (!fasted) {
                            fastingType = null
                            suhur = false
                        } else if (fastingType == null) {
                            fastingType = FastingType.MONDAY_THURSDAY
                        }
                        persistNow()
                    },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TrackerIconTile(Icons.Default.NoMeals, Color(0xFFDFF0E6), BrandGreenDark)
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.day_fasting), fontSize = 15.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Switch(
                        checked = fasted,
                        onCheckedChange = {
                            fasted = it
                            if (!it) {
                                fastingType = null
                                suhur = false
                            } else if (fastingType == null) {
                                fastingType = FastingType.MONDAY_THURSDAY
                            }
                            persistNow()
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = BrandGreen,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color(0xFFBDC2C6),
                            uncheckedBorderColor = Color.Transparent,
                        ),
                    )
                }
            }

            // 1b & 1c. Fasting type + Suhur (revealed smoothly when Fasting is enabled, screenshots 5 & 6)
            AnimatedVisibility(
                visible = fasted,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SoftCard(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Bedtime, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(stringResource(R.string.fasting_type), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(FastingType.entries) { type ->
                                val selected = fastingType == type
                                Text(
                                    stringResource(fastingTypeLabel(type)),
                                    fontSize = 12.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) BrandGreenDark else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (selected) BrandGreen.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface)
                                        .border(1.2.dp, if (selected) BrandGreen else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(50))
                                        .clickable {
                                            fastingType = if (selected) null else type
                                            persistNow()
                                        }
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }

                    SoftCard(Modifier.fillMaxWidth(), padding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)) {
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                suhur = !suhur
                                persistNow()
                            },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TrackerIconTile(Icons.Default.RiceBowl, Color(0xFFE7F2E8), BrandGreenDark)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(stringResource(R.string.suhur), fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                                Text(stringResource(R.string.suhur_question), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = suhur,
                                onCheckedChange = {
                                    suhur = it
                                    persistNow()
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = BrandGreen,
                                    uncheckedThumbColor = Color.White,
                                    uncheckedTrackColor = Color(0xFFBDC2C6),
                                    uncheckedBorderColor = Color.Transparent,
                                ),
                            )
                        }
                    }
                }
            }

            // 2. Hydration Tracker (12 interactive glasses)
            val glassesFilled = ((waterMl ?: 0) / WATER_GLASS_ML).coerceIn(0, WATER_GLASSES)
            val hydrationValueText = when (liquid) {
                LiquidUnit.LITRE -> stringResource(
                    R.string.litres_value,
                    String.format(Locale.US, if ((glassesFilled * 25) % 100 == 0) "%.1f" else "%.2f", (waterMl ?: 0) / 1000.0),
                )
                LiquidUnit.FL_OZ -> stringResource(
                    R.string.floz_value,
                    String.format(Locale.US, "%.0f", (waterMl ?: 0) / ML_PER_FL_OZ),
                )
            }
            SoftCard(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TrackerIconTile(Icons.Default.LocalDrink, Color(0xFFDCECFB), WaterBlue)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(stringResource(R.string.hydration_title), fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                        Text(hydrationValueText, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = WaterBlue)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (i in 0 until WATER_GLASSES) {
                        val isFilled = i < glassesFilled
                        WaterGlassButton(
                            filled = isFilled,
                            onClick = {
                                val nextCount = if (glassesFilled == i + 1) i else i + 1
                                waterMl = if (nextCount == 0) null else nextCount * WATER_GLASS_ML
                                persistNow()
                            },
                        )
                    }
                }
            }

            // 3. Weight & Height + BMI
            val wKg = parseDecimalInput(weightText)?.takeIf { it in 1.0..700.0 }?.let { if (weightUnit == WeightUnit.KG) it else it * KG_PER_LB }
            val hCm = parseDecimalInput(heightText)?.takeIf { it in 30.0..300.0 }
            val bmi = if (wKg != null && hCm != null) wKg / ((hCm / 100.0) * (hCm / 100.0)) else null
            val bmiMeta = bmi?.let {
                when {
                    it < 18.5 -> Triple(R.string.bmi_under, Color(0xFF2F80ED), String.format(Locale.US, "%.1f", it))
                    it < 25.0 -> Triple(R.string.bmi_normal, HalalGreen, String.format(Locale.US, "%.1f", it))
                    it < 30.0 -> Triple(R.string.bmi_over, MushboohAmber, String.format(Locale.US, "%.1f", it))
                    else -> Triple(R.string.bmi_obese, HaramRed, String.format(Locale.US, "%.1f", it))
                }
            }
            SoftCard(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TrackerIconTile(Icons.Default.MonitorWeight, Color(0xFFE0EDE5), Color(0xFF496A57))
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.weight_height), fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LabeledMetricInput(
                        label = stringResource(R.string.weight),
                        value = weightText,
                        unit = if (weightUnit == WeightUnit.KG) "Kg" else "Lb",
                        onValueChange = {
                            weightText = sanitizeNumericField(it, 6)
                            // Remembered so every other date opens with the user's latest weight.
                            parseDecimalInput(weightText)?.takeIf { v -> v in 1.0..700.0 }?.let { v ->
                                app.prefs.setLastWeightKg(if (weightUnit == WeightUnit.KG) v else v * KG_PER_LB)
                            }
                            persistNow()
                        },
                        modifier = Modifier.weight(1f),
                    )
                    LabeledMetricInput(
                        label = stringResource(R.string.height),
                        value = heightText,
                        unit = "Cm",
                        onValueChange = {
                            heightText = sanitizeNumericField(it, 5)
                            parseDecimalInput(heightText)?.takeIf { v -> v in 30.0..300.0 }?.let { v -> app.prefs.setLastHeightCm(v) }
                            persistNow()
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                HorizontalDivider(Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.bmi), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        // "-" until both weight and height are entered.
                        Text(bmiMeta?.third ?: "-", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                    val badgeColor = bmiMeta?.second ?: MushboohAmber
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(badgeColor.copy(alpha = 0.08f))
                            .border(1.2.dp, badgeColor, RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(bmiMeta?.let { stringResource(it.first) } ?: "-", color = badgeColor, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }
            }

            // 4. Sleep & Energy (2-column equal height row)
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SoftCard(Modifier.weight(1f).fillMaxHeight(), padding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Bedtime, contentDescription = null, tint = Color(0xFF3949AB), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.sleep), fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    val totalMin = sleepMin ?: 0
                    val sleepLabel = if (totalMin >= 60) {
                        stringResource(R.string.hours_minutes_value, totalMin / 60, totalMin % 60)
                    } else {
                        stringResource(R.string.minutes_value, totalMin)
                    }
                    Text(sleepLabel, fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        CircleStepButton(Icons.Default.Remove, stringResource(R.string.decrease)) {
                            sleepMin = (totalMin - 30).takeIf { it > 0 }
                            persistNow()
                        }
                        CircleStepButton(Icons.Default.Add, stringResource(R.string.increase)) {
                            sleepMin = (totalMin + 30).coerceAtMost(24 * 60)
                            persistNow()
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(stringResource(R.string.sleep_quality), fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(1 to R.string.sleep_poor, 2 to R.string.sleep_average, 3 to R.string.sleep_good).forEach { (q, res) ->
                            val sel = sleepQuality == q
                            Box(
                                Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (sel) BrandGreen else MaterialTheme.colorScheme.surface)
                                    .border(1.dp, if (sel) BrandGreen else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(50))
                                    .clickable {
                                        sleepQuality = if (sel) null else q
                                        persistNow()
                                    }
                                    .padding(vertical = 5.dp, horizontal = 2.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    stringResource(res),
                                    fontSize = 10.sp,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (sel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                SoftCard(Modifier.weight(1f).fillMaxHeight(), padding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = MushboohAmber, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.energy), fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.energy_today), fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(14.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        for (level in 1..5) {
                            val selected = energy == level
                            Box(
                                Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) MushboohAmber else MaterialTheme.colorScheme.surface)
                                    .border(1.dp, if (selected) MushboohAmber else MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                    .clickable {
                                        energy = if (selected) null else level
                                        persistNow()
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "$level",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }

            // 5. Mood selector ("How are you feeling this day?")
            SoftCard(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SentimentSatisfied, contentDescription = null, tint = Color(0xFF4E545A), modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.mood_question), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (m in 1..6) {
                        MoodFaceButton(
                            level = m,
                            selected = mood == m,
                            onClick = {
                                mood = if (mood == m) null else m
                                persistNow()
                            },
                        )
                    }
                }
            }

            // 6. My Note for the Day
            SoftCard(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.note_title), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 96.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                ) {
                    if (note.isEmpty()) {
                        Text(stringResource(R.string.note_hint), fontSize = 13.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                    }
                    BasicTextField(
                        value = note,
                        onValueChange = {
                            note = it.take(1000)
                            persistNow()
                        },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                        cursorBrush = SolidColor(BrandGreen),
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 72.dp),
                    )
                }
            }

            Text(
                stringResource(R.string.saved_auto),
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 12.dp),
            )
        }
    }

    if (confirmClear) {
        ConfirmDialog(
            title = stringResource(R.string.clear_day),
            message = stringResource(R.string.clear_day_confirm),
            confirmText = stringResource(R.string.delete),
            icon = Icons.Default.DeleteOutline,
            destructive = true,
            onDismiss = { confirmClear = false },
            onConfirm = {
                confirmClear = false
                scope.launch {
                    app.repository.deleteTrackerDay(date)
                    onBack()
                }
            },
        )
    }
}

private fun fastingTypeLabel(type: FastingType): Int = when (type) {
    FastingType.RAMADAN -> R.string.ftype_ramadan
    FastingType.MONDAY_THURSDAY -> R.string.ftype_monday_thursday
    FastingType.AYYAM_AL_BID -> R.string.ftype_ayyam_al_bid
    FastingType.ASHURA -> R.string.ftype_ashura
    FastingType.ARAFAH -> R.string.ftype_arafah
    FastingType.SHAWWAL -> R.string.ftype_shawwal
    FastingType.QADA -> R.string.ftype_qada
    FastingType.VOLUNTARY -> R.string.ftype_voluntary
}

@Composable
private fun TrackerIconTile(icon: ImageVector, background: Color, tint: Color) {
    Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(background), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun CircleStepButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(Color(0xFFCDE9DA))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = description, tint = BrandGreenDark, modifier = Modifier.size(17.dp))
    }
}

@Composable
private fun LabeledMetricInput(
    label: String,
    value: String,
    unit: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(5.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .height(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                var focused by remember { mutableStateOf(false) }
                if (value.isEmpty()) {
                    Text(ZERO_METRIC, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.5.sp)
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    cursorBrush = SolidColor(BrandGreen),
                    // A "0.0" placeholder value is cleared when the field is tapped and comes back if it is left empty.
                    modifier = Modifier.fillMaxWidth().onFocusChanged { f ->
                        if (f.isFocused && !focused && parseDecimalInput(value) == 0.0) onValueChange("")
                        if (!f.isFocused && focused && value.isBlank()) onValueChange(ZERO_METRIC)
                        focused = f.isFocused
                    },
                )
            }
            Text(unit, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun WaterGlassButton(filled: Boolean, onClick: () -> Unit) {
    val strokeColor = if (filled) WaterBlue.copy(alpha = 0.85f) else Color(0xFF7B8187)
    Box(
        Modifier
            .size(width = 24.dp, height = 34.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val inset = w * 0.14f
            if (filled) {
                val topW = h * 0.16f
                val t = topW / h
                val lx = inset * t
                val water = Path().apply {
                    moveTo(lx, topW)
                    lineTo(w - lx, topW)
                    lineTo(w - inset, h)
                    lineTo(inset, h)
                    close()
                }
                drawPath(water, WaterBlue)
                drawLine(Color(0xFF64B5F6), Offset(lx + 1f, topW), Offset(w - lx - 1f, topW), strokeWidth = 2f)
            }
            val outline = Path().apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                lineTo(w - inset, h)
                lineTo(inset, h)
                close()
            }
            drawPath(outline, strokeColor, style = Stroke(width = 2f, join = StrokeJoin.Round))
        }
    }
}

@Composable
private fun MoodFaceButton(level: Int, selected: Boolean, onClick: () -> Unit) {
    val bg = if (selected) MoodYellow else Color(0xFF757A80)
    val ink = if (selected) Color(0xFF3E3410) else Color(0xFFF3F4F4)
    Box(
        Modifier
            .size(38.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) { drawMoodFace(level, bg, ink) }
    }
}

/**
 * Small summary of a recorded day inside a calendar cell: glasses of water ("7" + glass), then the mood
 * face and the fasting icon.
 */
@Composable
private fun DayCellIcons(entry: TrackerEntry, onGreen: Boolean) {
    val glasses = ((entry.waterMl ?: 0) / WATER_GLASS_ML).coerceIn(0, WATER_GLASSES)
    val ink = if (onGreen) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    if (glasses > 0) {
        Spacer(Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("$glasses", fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = ink, lineHeight = 10.sp)
            Spacer(Modifier.width(2.dp))
            Canvas(Modifier.size(width = 8.dp, height = 11.dp)) {
                val w = size.width
                val h = size.height
                val inset = w * 0.16f
                val glass = Path().apply { moveTo(0f, 0f); lineTo(w, 0f); lineTo(w - inset, h); lineTo(inset, h); close() }
                drawPath(glass, if (onGreen) Color.White else WaterBlue)
            }
        }
    }
    val mood = entry.mood
    if (mood != null || entry.fasted) {
        Spacer(Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (mood != null) {
                Canvas(Modifier.size(12.dp)) { drawMoodFace(mood, moodColor(mood), Color.White) }
            }
            if (entry.fasted) {
                Box(
                    Modifier.size(12.dp).border(1.dp, ink, CircleShape),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Default.NoMeals, contentDescription = null, tint = ink, modifier = Modifier.size(8.dp)) }
            }
        }
    }
}

/** Colour of a mood face in the calendar: red for sad or angry days through green for happy ones. */
private fun moodColor(level: Int): Color = when (level) {
    1, 2 -> Color(0xFFE5534B)
    3 -> Color(0xFFF08A3C)
    4 -> Color(0xFFE9B421)
    else -> Color(0xFF34A86B)
}

/** One of the six mood faces (1 very sad .. 6 very happy), drawn to fill the canvas. */
private fun DrawScope.drawMoodFace(level: Int, bg: Color, ink: Color) {
    val r = size.minDimension / 2f
    val cx = size.width / 2f
    val cy = size.height / 2f
    drawCircle(bg, radius = r, center = Offset(cx, cy))
    val eyeY = cy - r * 0.20f
    val eyeDx = r * 0.34f
    val eyeR = r * 0.10f
    val stroke = Stroke(width = r * 0.13f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    // Eyes & brows
    drawCircle(ink, radius = eyeR, center = Offset(cx - eyeDx, eyeY))
    drawCircle(ink, radius = eyeR, center = Offset(cx + eyeDx, eyeY))
    when (level) {
        1 -> {
            // Tear drop + sad frown
            drawCircle(Color(0xFF64B5F6), radius = r * 0.12f, center = Offset(cx - eyeDx * 1.15f, eyeY + r * 0.30f))
            drawArc(ink, 200f, 140f, false, Offset(cx - r * 0.34f, cy + r * 0.18f), androidx.compose.ui.geometry.Size(r * 0.68f, r * 0.44f), style = stroke)
        }
        2 -> {
            // Angry slanted brows + straight/frown mouth
            drawLine(ink, Offset(cx - eyeDx - r * 0.16f, eyeY - r * 0.24f), Offset(cx - eyeDx + r * 0.12f, eyeY - r * 0.10f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            drawLine(ink, Offset(cx + eyeDx + r * 0.16f, eyeY - r * 0.24f), Offset(cx + eyeDx - r * 0.12f, eyeY - r * 0.10f), strokeWidth = stroke.width, cap = StrokeCap.Round)
            drawArc(ink, 200f, 140f, false, Offset(cx - r * 0.32f, cy + r * 0.22f), androidx.compose.ui.geometry.Size(r * 0.64f, r * 0.34f), style = stroke)
        }
        3 -> {
            drawArc(ink, 200f, 140f, false, Offset(cx - r * 0.32f, cy + r * 0.20f), androidx.compose.ui.geometry.Size(r * 0.64f, r * 0.34f), style = stroke)
        }
        4 -> {
            drawLine(ink, Offset(cx - r * 0.30f, cy + r * 0.26f), Offset(cx + r * 0.30f, cy + r * 0.26f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        }
        5 -> {
            drawArc(ink, 20f, 140f, false, Offset(cx - r * 0.34f, cy - r * 0.04f), androidx.compose.ui.geometry.Size(r * 0.68f, r * 0.44f), style = stroke)
        }
        else -> {
            // Big happy smile
            drawArc(ink, 10f, 160f, false, Offset(cx - r * 0.40f, cy - r * 0.12f), androidx.compose.ui.geometry.Size(r * 0.80f, r * 0.60f), style = stroke)
        }
    }
}

@Composable
private fun WeightChartCard(entries: List<TrackerEntry>, today: LocalDate, unit: WeightUnit) {
    val points = entries.mapNotNull { e ->
        val weight = e.weightKg ?: return@mapNotNull null
        runCatching { LocalDate.parse(e.date) }.getOrNull()?.let { it to weight }
    }.sortedBy { it.first }
    val start = today.minusDays(29)
    val lineColor = Accent
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    SoftCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EmojiTile("⚖️", 42.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.weight), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.weight_30d), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(points.lastOrNull()?.let { formatWeight(it.second, unit) } ?: "—", style = MaterialTheme.typography.titleMedium)
                if (points.size >= 2) {
                    Text(formatWeight(points.last().second - points.first().second, unit, signed = true), color = BrandGreen, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 6.dp)) {
                for (i in 0..3) {
                    val y = size.height * i / 3f
                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 2f)
                }
                if (points.isNotEmpty()) {
                    val min = points.minOf { it.second } - 0.5
                    val max = points.maxOf { it.second } + 0.5
                    fun x(d: LocalDate) = size.width * (d.toEpochDay() - start.toEpochDay()) / 29f
                    fun y(v: Double) = (size.height * (1 - (v - min) / (max - min))).toFloat()
                    val path = Path()
                    points.forEachIndexed { i, (d, v) -> if (i == 0) path.moveTo(x(d), y(v)) else path.lineTo(x(d), y(v)) }
                    if (points.size > 1) drawPath(path, lineColor, style = Stroke(width = 6f, cap = StrokeCap.Round))
                    points.forEach { (d, v) -> drawCircle(lineColor, radius = 9f, center = Offset(x(d), y(v))) }
                }
            }
            if (points.isEmpty()) Text("—", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        val fmt = DateTimeFormatter.ofPattern("dd MMM", appLocale())
        Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
            Text(start.format(fmt), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            Text(start.plusDays(14).format(fmt), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Text(today.format(fmt), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
        }
    }
}

/** "Fasting wellness summary – last 30 days at a glance". */
@Composable
fun WellnessSummaryCard(app: HalalApp, entries: List<TrackerEntry>, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val liquid by app.prefs.liquidUnit.collectAsStateWithLifecycle()
    val weightUnit by app.prefs.weightUnit.collectAsStateWithLifecycle()
    val fastingDays = entries.count { it.fasted }
    val suhurDays = entries.count { it.suhur }
    val water = entries.mapNotNull { it.waterMl }.takeIf { it.isNotEmpty() }?.average()
    val sleep = entries.mapNotNull { it.sleepMinutes }.takeIf { it.isNotEmpty() }?.average()
    val energy = entries.mapNotNull { it.energy }.takeIf { it.isNotEmpty() }?.average()
    val weights = entries.filter { it.weightKg != null }.sortedBy { it.date }
    val weightChange = if (weights.size >= 2) weights.last().weightKg!! - weights.first().weightKg!! else null

    SoftCard(modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.BarChart, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(stringResource(R.string.wellness_title), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.wellness_sub), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(10.dp))
        val tiles = listOf(
            Triple("🌙", "$fastingDays", R.string.fasting_days),
            Triple("🥣", if (suhurDays > 0) "$suhurDays" else "—", R.string.suhur),
            Triple("💧", water?.let { formatWater(it, liquid) } ?: "—", R.string.avg_water),
            Triple("🛏️", sleep?.let { String.format(Locale.US, "%.1f h", it / 60) } ?: "—", R.string.avg_sleep),
            Triple("⚡", energy?.let { String.format(Locale.US, "%.1f/5", it) } ?: "—", R.string.avg_energy),
            Triple("↕️", weightChange?.let { formatWeight(it, weightUnit, signed = true) } ?: "—", R.string.weight_change),
        )
        tiles.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max).padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (emoji, value, label) ->
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                            .padding(vertical = 9.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(Modifier.size(32.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                            Text(emoji, fontSize = 16.sp)
                        }
                        Spacer(Modifier.height(5.dp))
                        Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(2.dp))
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(
                                stringResource(label),
                                fontSize = 11.sp,
                                lineHeight = 13.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                minLines = 2,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
