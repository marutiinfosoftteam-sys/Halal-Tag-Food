@file:OptIn(ExperimentalMaterial3Api::class)

package com.marutiinfosoft.halalfoodchecker.ui.screens

import android.Manifest
import android.os.Build
import android.util.Patterns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marutiinfosoft.halalfoodchecker.HalalApp
import com.marutiinfosoft.halalfoodchecker.R
import com.marutiinfosoft.halalfoodchecker.data.engine.Madhab
import com.marutiinfosoft.halalfoodchecker.ui.components.madhabLabel
import androidx.compose.material.icons.filled.Balance
import com.marutiinfosoft.halalfoodchecker.core.Intents
import com.marutiinfosoft.halalfoodchecker.core.LocaleHelper
import com.marutiinfosoft.halalfoodchecker.core.TipNotifications
import com.marutiinfosoft.halalfoodchecker.core.appVersion
import com.marutiinfosoft.halalfoodchecker.data.HalalStatus
import com.marutiinfosoft.halalfoodchecker.data.LiquidUnit
import com.marutiinfosoft.halalfoodchecker.data.Origin
import com.marutiinfosoft.halalfoodchecker.data.ThemeMode
import com.marutiinfosoft.halalfoodchecker.data.WeekStart
import com.marutiinfosoft.halalfoodchecker.data.WeightUnit
import com.marutiinfosoft.halalfoodchecker.ui.components.AppDialog
import com.marutiinfosoft.halalfoodchecker.ui.components.AppSheet
import com.marutiinfosoft.halalfoodchecker.ui.components.AppTopBar
import com.marutiinfosoft.halalfoodchecker.ui.components.ChoiceDialog
import com.marutiinfosoft.halalfoodchecker.ui.components.PrimaryButton
import com.marutiinfosoft.halalfoodchecker.ui.components.SectionHeader
import com.marutiinfosoft.halalfoodchecker.ui.components.SoftCard
import com.marutiinfosoft.halalfoodchecker.ui.components.ToxicityGauge
import com.marutiinfosoft.halalfoodchecker.ui.components.originLabel
import com.marutiinfosoft.halalfoodchecker.ui.components.statusLabel
import com.marutiinfosoft.halalfoodchecker.ui.components.toxicityLabel
import com.marutiinfosoft.halalfoodchecker.ui.components.NavRow
import com.marutiinfosoft.halalfoodchecker.ui.theme.BrandGreen
import com.marutiinfosoft.halalfoodchecker.ui.theme.statusColor
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

// ------------------------------------------------------------------ Settings

private enum class SettingDialog { EMAIL, LANGUAGE, ITEMS, MADHAB, THEME, NOTIFY, LIQUID, WEIGHT, WEEK }

@Composable
fun SettingsScreen(app: HalalApp, onMenu: () -> Unit, onLanguageChanged: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = app.prefs
    val email by prefs.email.collectAsStateWithLifecycle()
    val limit by prefs.historyLimit.collectAsStateWithLifecycle()
    val theme by prefs.theme.collectAsStateWithLifecycle()
    val tips by prefs.tipNotifications.collectAsStateWithLifecycle()
    val liquid by prefs.liquidUnit.collectAsStateWithLifecycle()
    val weight by prefs.weightUnit.collectAsStateWithLifecycle()
    val week by prefs.weekStart.collectAsStateWithLifecycle()
    val madhab by prefs.madhab.collectAsStateWithLifecycle()
    var dialog by rememberSaveable { mutableStateOf<SettingDialog?>(null) }

    fun applyTips(enabled: Boolean) {
        prefs.setTipNotifications(enabled)
        TipNotifications.sync(context, enabled)
    }

    val notifPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        applyTips(granted)
        if (!granted) Toast.makeText(context, R.string.notifications_denied, Toast.LENGTH_LONG).show()
    }

    val tipsActive = tips && TipNotifications.canPost(context)
    val languageTag = prefs.language
    val currentLanguage = LocaleHelper.current(languageTag)
    val languageLabel = LocaleHelper.supported.firstOrNull { it.first == currentLanguage }?.let { flagFor(it.first) + "  " + it.second } ?: ""

    Scaffold(topBar = { AppTopBar(stringResource(R.string.nav_settings), onMenu = onMenu) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            SectionHeader(stringResource(R.string.section_account))
            SettingsGroup {
                NavRow(stringResource(R.string.email_title), email.ifBlank { stringResource(R.string.email_sub) }, { SettingIcon(Icons.Default.Email) }) { dialog = SettingDialog.EMAIL }
            }
            SectionHeader(stringResource(R.string.section_general))
            SettingsGroup {
                NavRow(stringResource(R.string.language_title), languageLabel, { SettingIcon(Icons.Default.Translate) }) { dialog = SettingDialog.LANGUAGE }
                GroupDivider()
                NavRow(stringResource(R.string.items_to_save), if (limit <= 0) stringResource(R.string.nothing) else "$limit", { SettingIcon(Icons.Default.History) }) { dialog = SettingDialog.ITEMS }
                GroupDivider()
                NavRow(stringResource(R.string.madhab_title), madhab?.let { madhabLabel(it) } ?: stringResource(R.string.madhab_general), { SettingIcon(Icons.Default.Balance) }) { dialog = SettingDialog.MADHAB }
            }
            SectionHeader(stringResource(R.string.section_appearance))
            SettingsGroup {
                NavRow(stringResource(R.string.app_style), themeLabel(theme), { SettingIcon(Icons.Default.Palette) }) { dialog = SettingDialog.THEME }
            }
            SectionHeader(stringResource(R.string.section_notifications))
            SettingsGroup {
                NavRow(stringResource(R.string.tips_notifications), stringResource(if (tipsActive) R.string.yes else R.string.no), { SettingIcon(Icons.Default.NotificationsActive) }) { dialog = SettingDialog.NOTIFY }
            }
            SectionHeader(stringResource(R.string.section_units))
            SettingsGroup {
                NavRow(stringResource(R.string.liquid_units), stringResource(if (liquid == LiquidUnit.LITRE) R.string.litre else R.string.fl_oz), { SettingIcon(Icons.Default.LocalDrink) }) { dialog = SettingDialog.LIQUID }
                GroupDivider()
                NavRow(stringResource(R.string.weight_units), stringResource(if (weight == WeightUnit.KG) R.string.kilogram else R.string.pound), { SettingIcon(Icons.Default.MonitorWeight) }) { dialog = SettingDialog.WEIGHT }
                GroupDivider()
                NavRow(stringResource(R.string.week_start), dayName(week), { SettingIcon(Icons.Default.CalendarMonth) }) { dialog = SettingDialog.WEEK }
            }
            SectionHeader(stringResource(R.string.section_about))
            SettingsGroup {
                NavRow(stringResource(R.string.app_name), stringResource(R.string.version_format, appVersion(context)), { SettingIcon(Icons.Default.Info) }) {
                    Intents.rateApp(context)
                }
            }
        }
    }

    when (dialog) {
        SettingDialog.EMAIL -> {
            var value by rememberSaveable { mutableStateOf(email) }
            val valid = value.isBlank() || Patterns.EMAIL_ADDRESS.matcher(value.trim()).matches()
            AppDialog(
                onDismiss = { dialog = null },
                title = stringResource(R.string.email_title),
                icon = Icons.Default.Email,
                subtitle = stringResource(R.string.email_usage),
                confirmText = stringResource(R.string.save),
                confirmEnabled = valid,
                onConfirm = { prefs.setEmail(value); dialog = null },
            ) {
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    placeholder = { Text(stringResource(R.string.email_sub)) },
                    singleLine = true,
                    isError = !valid,
                    supportingText = { if (!valid) Text(stringResource(R.string.email_invalid)) },
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        // Same list, order and behaviour as the onboarding language step.
        SettingDialog.LANGUAGE -> AppSheet(
            onDismiss = { dialog = null },
            title = stringResource(R.string.language_title),
            icon = Icons.Default.Translate,
            fullHeight = true,
        ) {
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 6.dp).padding(bottom = 16.dp)) {
                LanguageList(currentLanguage) { tag -> dialog = null; onLanguageChanged(tag) }
            }
        }
        SettingDialog.ITEMS -> ChoiceDialog(
            title = stringResource(R.string.items_to_save),
            emoji = "🕘",
            options = listOf(0, 10, 25, 50, 100).map { n -> n to if (n == 0) stringResource(R.string.nothing) else "$n" },
            selected = limit,
            onDismiss = { dialog = null },
            onSelect = { n ->
                prefs.setHistoryLimit(n)
                scope.launch { app.repository.trimHistory(n) }
                dialog = null
            },
        )
        SettingDialog.MADHAB -> ChoiceDialog(
            title = stringResource(R.string.madhab_title),
            emoji = "🕌",
            options = listOf<Pair<Madhab?, String>>(null to stringResource(R.string.madhab_general)) + Madhab.entries.map { it to madhabLabel(it) },
            selected = madhab,
            onDismiss = { dialog = null },
            onSelect = { prefs.setMadhab(it); dialog = null },
        )
        SettingDialog.THEME -> ChoiceDialog(
            title = stringResource(R.string.app_style),
            icon = Icons.Default.Palette,
            options = ThemeMode.entries.map { it to themeLabel(it) },
            selected = theme,
            onDismiss = { dialog = null },
            onSelect = { prefs.setTheme(it); dialog = null },
        )
        SettingDialog.NOTIFY -> ChoiceDialog(
            title = stringResource(R.string.tips_notifications),
            icon = Icons.Default.NotificationsActive,
            options = listOf(true to stringResource(R.string.yes), false to stringResource(R.string.no)),
            selected = tipsActive,
            onDismiss = { dialog = null },
            onSelect = { enable ->
                dialog = null
                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !TipNotifications.canPost(context)) {
                    notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    applyTips(enable)
                }
            },
        )
        SettingDialog.LIQUID -> ChoiceDialog(
            title = stringResource(R.string.liquid_units),
            emoji = "💧",
            options = listOf(LiquidUnit.LITRE to stringResource(R.string.litre), LiquidUnit.FL_OZ to stringResource(R.string.fl_oz)),
            selected = liquid,
            onDismiss = { dialog = null },
            onSelect = { prefs.setLiquidUnit(it); dialog = null },
        )
        SettingDialog.WEIGHT -> ChoiceDialog(
            title = stringResource(R.string.weight_units),
            emoji = "⚖️",
            options = listOf(WeightUnit.KG to stringResource(R.string.kilogram), WeightUnit.LB to stringResource(R.string.pound)),
            selected = weight,
            onDismiss = { dialog = null },
            onSelect = { prefs.setWeightUnit(it); dialog = null },
        )
        SettingDialog.WEEK -> ChoiceDialog(
            title = stringResource(R.string.week_start),
            icon = Icons.Default.CalendarMonth,
            options = WeekStart.entries.map { it to dayName(it) },
            selected = week,
            onDismiss = { dialog = null },
            onSelect = { prefs.setWeekStart(it); dialog = null },
        )
        null -> Unit
    }
}

private fun dayName(start: WeekStart) =
    DayOfWeek.of(start.isoDay).getDisplayName(TextStyle.FULL_STANDALONE, Locale.getDefault()).replaceFirstChar { it.titlecase() }

@Composable
private fun themeLabel(mode: ThemeMode) = stringResource(
    when (mode) {
        ThemeMode.SYSTEM -> R.string.theme_system
        ThemeMode.LIGHT -> R.string.theme_light
        ThemeMode.DARK -> R.string.theme_dark
    }
)

@Composable
private fun SettingsGroup(content: @Composable () -> Unit) {
    SoftCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp), padding = PaddingValues(0.dp)) { content() }
}

@Composable
private fun GroupDivider() = HorizontalDivider(Modifier.padding(start = 74.dp), color = MaterialTheme.colorScheme.outlineVariant)

@Composable
private fun SettingIcon(icon: ImageVector) {
    Box(Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
    }
}

// ------------------------------------------------------------------ Guide & tutorials

@Composable
fun GuideScreen(onMenu: () -> Unit, onTutorial: (String) -> Unit) {
    Scaffold(topBar = { AppTopBar(stringResource(R.string.nav_guide), onMenu = onMenu) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            GuideButton(Icons.Default.QrCodeScanner, stringResource(R.string.guide_barcode)) { onTutorial("barcode") }
            GuideButton(Icons.Default.DocumentScanner, stringResource(R.string.guide_ingredients)) { onTutorial("ingredients") }
            GuideButton(Icons.Default.Tune, stringResource(R.string.guide_prefs)) { onTutorial("preferences") }
            Spacer(Modifier.height(10.dp))
            GuideBox(stringResource(R.string.what_is_halal), stringResource(R.string.halal_text), statusColor(HalalStatus.HALAL))
            GuideBox(stringResource(R.string.what_is_haram), stringResource(R.string.haram_text), statusColor(HalalStatus.HARAM))
            GuideBox(stringResource(R.string.what_is_mushbooh), stringResource(R.string.mushbooh_text), statusColor(HalalStatus.MUSHBOOH))
            LegendBox(stringResource(R.string.toxicity_level)) {
                (1..5).chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        row.forEach { level ->
                            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                ToxicityGauge(level, Modifier.size(width = 48.dp, height = 26.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(toxicityLabel(level), style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            LegendBox(stringResource(R.string.origin_of_additive)) {
                Origin.entries.chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        row.forEach { origin ->
                            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                Text(origin.emoji, fontSize = 26.sp)
                                Spacer(Modifier.width(10.dp))
                                Text(originLabel(origin), style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            }
            Text(stringResource(R.string.disclaimer), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun GuideButton(icon: ImageVector, text: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(BrandGreen).clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
        Spacer(Modifier.width(14.dp))
        Text(text.uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
    }
}

@Composable
private fun GuideBox(title: String, text: String, accent: Color) {
    Column(Modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).border(2.5.dp, accent.copy(alpha = 0.8f), RoundedCornerShape(18.dp)).padding(14.dp),
        )
    }
}

@Composable
private fun LegendBox(title: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).border(2.5.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f), RoundedCornerShape(18.dp)).padding(14.dp),
        ) { content() }
    }
}

private data class TutorialPage(val art: @Composable () -> Unit, val title: Int, val text: Int)

@Composable
fun TutorialScreen(kind: String, onClose: () -> Unit) {
    val pages = when (kind) {
        "ingredients" -> listOf(
            TutorialPage({ Art("🥛", "📋") }, R.string.tut_i1_t, R.string.tut_i1_d),
            TutorialPage({ Art("📷", "🧾") }, R.string.tut_i2_t, R.string.tut_i2_d),
            TutorialPage({ Art("📝", "✏️") }, R.string.tut_i3_t, R.string.tut_i3_d),
            TutorialPage({ StatusArt() }, R.string.tut_i4_t, R.string.tut_i4_d),
        )
        "preferences" -> listOf(
            TutorialPage({ PillArt() }, R.string.tut_p1_t, R.string.tut_p1_d),
            TutorialPage({ Art("☰", "🎚️") }, R.string.tut_p2_t, R.string.tut_p2_d),
            TutorialPage({ Art("📱", "🔎") }, R.string.tut_p3_t, R.string.tut_p3_d),
        )
        else -> listOf(
            TutorialPage({ Art("📦", "🔍") }, R.string.tut_b1_t, R.string.tut_b1_d),
            TutorialPage({ Art("📱", "▥") }, R.string.tut_b2_t, R.string.tut_b2_d),
            TutorialPage({ StatusArt() }, R.string.tut_b3_t, R.string.tut_b3_d),
        )
    }
    val pager = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.End) {
            IconButton(onClick = onClose, modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)) {
                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.close))
            }
        }
        HorizontalPager(pager, modifier = Modifier.weight(1f)) { index ->
            val page = pages[index]
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                page.art()
                Spacer(Modifier.height(24.dp))
                Text(stringResource(page.title), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = BrandGreen, textAlign = TextAlign.Center, lineHeight = 32.sp)
                Spacer(Modifier.height(14.dp))
                Text(stringResource(page.text), fontSize = 17.sp, color = BrandGreen, textAlign = TextAlign.Center, lineHeight = 24.sp)
            }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.Center) {
            repeat(pages.size) { i ->
                Box(
                    Modifier.padding(horizontal = 8.dp).size(14.dp).clip(CircleShape)
                        .background(if (pager.currentPage == i) BrandGreen.copy(alpha = 0.4f) else Color(0xFF0E7A2A))
                )
            }
        }
        PrimaryButton(
            stringResource(if (pager.currentPage == pages.lastIndex) R.string.finish else R.string.next),
            {
                if (pager.currentPage == pages.lastIndex) onClose()
                else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
            },
            Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
        )
    }
}

@Composable
private fun ArtCircle(content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit) {
    Box(
        Modifier.size(200.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)).border(3.dp, BrandGreen, CircleShape),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun Art(main: String, badge: String) = ArtCircle {
    Text(main, fontSize = 84.sp)
    Box(Modifier.align(Alignment.BottomEnd).padding(20.dp).size(64.dp).clip(CircleShape).background(Color(0xFF2B2224)), contentAlignment = Alignment.Center) {
        Text(badge, fontSize = 30.sp, color = Color.White)
    }
}

@Composable
private fun StatusArt() = ArtCircle {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(HalalStatus.HALAL, HalalStatus.HARAM, HalalStatus.MUSHBOOH).forEach {
            Text(
                statusLabel(it).uppercase(),
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
                modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(statusColor(it)).padding(horizontal = 14.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun PillArt() = ArtCircle {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(HalalStatus.HALAL, HalalStatus.MUSHBOOH, HalalStatus.HARAM).forEach {
                Text(
                    "471",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(statusColor(it)).padding(horizontal = 8.dp, vertical = 5.dp),
                )
            }
        }
        Text("👤", fontSize = 48.sp)
    }
}

// ------------------------------------------------------------------ Privacy policy

@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    Scaffold(topBar = { AppTopBar(stringResource(R.string.privacy_policy), onBack = onBack) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp)) {
            Text(stringResource(R.string.privacy_policy_body), style = MaterialTheme.typography.bodyLarge)
        }
    }
}
