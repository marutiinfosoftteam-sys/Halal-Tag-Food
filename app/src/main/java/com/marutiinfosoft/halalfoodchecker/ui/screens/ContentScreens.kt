@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.marutiinfosoft.halalfoodchecker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.outlined.Email
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marutiinfosoft.halalfoodchecker.HalalApp
import com.marutiinfosoft.halalfoodchecker.R
import com.marutiinfosoft.halalfoodchecker.core.Intents
import com.marutiinfosoft.halalfoodchecker.data.content.Benefit
import com.marutiinfosoft.halalfoodchecker.data.content.CertificationBodies
import com.marutiinfosoft.halalfoodchecker.data.content.FoodSource
import com.marutiinfosoft.halalfoodchecker.data.content.HealthTips
import com.marutiinfosoft.halalfoodchecker.data.content.InfoSources
import com.marutiinfosoft.halalfoodchecker.data.content.ProduceType
import com.marutiinfosoft.halalfoodchecker.data.content.ProphetFood
import com.marutiinfosoft.halalfoodchecker.data.content.ProphetFoods
import com.marutiinfosoft.halalfoodchecker.data.content.SeasonalFoods
import com.marutiinfosoft.halalfoodchecker.data.content.SeasonalItem
import com.marutiinfosoft.halalfoodchecker.ui.components.AppSheet
import com.marutiinfosoft.halalfoodchecker.ui.components.AppTopBar
import com.marutiinfosoft.halalfoodchecker.ui.components.EmojiTile
import com.marutiinfosoft.halalfoodchecker.ui.components.EmptyState
import com.marutiinfosoft.halalfoodchecker.ui.components.SoftCard
import com.marutiinfosoft.halalfoodchecker.ui.theme.BrandGreen
import com.marutiinfosoft.halalfoodchecker.ui.theme.BrandGreenDark
import com.marutiinfosoft.halalfoodchecker.ui.theme.HalalGreen
import com.marutiinfosoft.halalfoodchecker.ui.theme.HaramRed
import com.marutiinfosoft.halalfoodchecker.ui.theme.MushboohAmber
import java.time.LocalDate
import java.time.Month
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

// ------------------------------------------------------------------ Foods of the Prophet

@Composable
private fun sourceLabel(s: FoodSource) = stringResource(
    when (s) {
        FoodSource.PROPHET -> R.string.src_prophet
        FoodSource.QURAN -> R.string.src_quran
        FoodSource.TRADITION -> R.string.src_tradition
    }
)

private fun sourceEmoji(s: FoodSource) = when (s) {
    FoodSource.PROPHET -> "✨"
    FoodSource.QURAN -> "📖"
    FoodSource.TRADITION -> "🍃"
}

@Composable
private fun benefitLabel(b: Benefit) = stringResource(
    when (b) {
        Benefit.ENERGY -> R.string.ben_energy
        Benefit.DIGESTION -> R.string.ben_digestion
        Benefit.HEART -> R.string.ben_heart
        Benefit.IMMUNITY -> R.string.ben_immunity
    }
)

private fun benefitEmoji(b: Benefit) = when (b) {
    Benefit.ENERGY -> "⚡"
    Benefit.DIGESTION -> "🥗"
    Benefit.HEART -> "❤️"
    Benefit.IMMUNITY -> "🛡️"
}

private fun benefitColor(b: Benefit) = when (b) {
    Benefit.ENERGY -> MushboohAmber
    Benefit.DIGESTION -> BrandGreen
    Benefit.HEART -> HaramRed
    Benefit.IMMUNITY -> Color(0xFF2F80ED)
}

@Composable
private fun TagPill(emoji: String, text: String, color: Color = BrandGreen) {
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = 0.12f)).padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(emoji, fontSize = 14.sp)
        Spacer(Modifier.width(6.dp))
        Text(text, color = color, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1)
    }
}

@Composable
fun ProphetFoodsScreen(onMenu: () -> Unit, onOpen: (String) -> Unit, onQuickBenefits: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var source by rememberSaveable { mutableStateOf<FoodSource?>(null) }
    var benefit by rememberSaveable { mutableStateOf<Benefit?>(null) }
    val foods = remember(query, source, benefit) {
        ProphetFoods.all.filter {
            (source == null || source in it.sources) && (benefit == null || benefit in it.benefits) &&
                (query.isBlank() || it.name.contains(query, true) || it.arabic.contains(query) || it.summary.contains(query, true))
        }
    }
    Scaffold(topBar = { AppTopBar(stringResource(R.string.nav_prophet), onMenu = onMenu) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Column(Modifier.padding(horizontal = 16.dp).padding(top = 14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🌴", fontSize = 34.sp)
                        Spacer(Modifier.width(10.dp))
                        Text(stringResource(R.string.nav_prophet), style = MaterialTheme.typography.headlineSmall)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(stringResource(R.string.prophet_sub), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    SearchField(query, { query = it }, stringResource(R.string.search_foods))
                }
            }
            item {
                FilterHeader(stringResource(R.string.sources_label))
                ChipRow(listOf<FoodSource?>(null) + FoodSource.entries, source, { source = it }) { s ->
                    if (s == null) stringResource(R.string.status_all) else sourceEmoji(s) + " " + sourceLabel(s)
                }
            }
            item {
                FilterHeader(stringResource(R.string.benefits_label))
                ChipRow(listOf<Benefit?>(null) + Benefit.entries, benefit, { benefit = it }) { b ->
                    if (b == null) stringResource(R.string.status_all) else benefitEmoji(b) + " " + benefitLabel(b)
                }
            }
            item {
                SoftCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp), onClick = onQuickBenefits) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        EmojiTile("⚡", 52.dp, background = MushboohAmber.copy(alpha = 0.15f))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.quick_benefits), style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(R.string.quick_benefits_sub), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    }
                }
            }
            if (foods.isEmpty()) item { EmptyState(Icons.Default.Search, stringResource(R.string.no_results)) }
            items(foods, key = { it.id }) { food -> FoodCard(food) { onOpen(food.id) } }
            item {
                Text(
                    stringResource(R.string.nutrition_disclaimer),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                )
            }
        }
    }
}

@Composable
private fun FilterHeader(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 16.dp, bottom = 6.dp))
}

@Composable
private fun <T> ChipRow(options: List<T?>, selected: T?, onSelect: (T?) -> Unit, label: @Composable (T?) -> String) {
    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(options) { o ->
            FilterChip(
                selected = selected == o,
                onClick = { onSelect(o) },
                label = { Text(label(o), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(vertical = 6.dp)) },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BrandGreen, selectedLabelColor = Color.White),
            )
        }
    }
}

@Composable
private fun FoodCard(food: ProphetFood, onClick: () -> Unit) {
    SoftCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp), onClick = onClick, padding = PaddingValues(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EmojiTile(food.emoji, 74.dp, corner = 20.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(food.name, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(food.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    food.sources.forEach { TagPill(sourceEmoji(it), sourceLabel(it)) }
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = BrandGreen)
        }
    }
}

@Composable
fun ProphetFoodDetailScreen(id: String, onBack: () -> Unit) {
    val food = remember(id) { ProphetFoods.byId(id) }
    Scaffold(topBar = { AppTopBar(food?.name ?: "", onBack = onBack) }) { padding ->
        if (food == null) {
            EmptyState(Icons.Default.Search, stringResource(R.string.no_results), modifier = Modifier.padding(padding))
            return@Scaffold
        }
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
            Box(
                Modifier.fillMaxWidth().height(176.dp).background(
                    Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.background))
                ),
                contentAlignment = Alignment.Center,
            ) { Text(food.emoji, fontSize = 92.sp) }
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(food.name, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
                    Text(food.arabic, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    food.sources.forEach { TagPill(sourceEmoji(it), sourceLabel(it)) }
                    food.benefits.forEach { TagPill(benefitEmoji(it), benefitLabel(it), benefitColor(it)) }
                }
                SoftCard(Modifier.fillMaxWidth()) {
                    CardTitle(Icons.Default.CheckCircle, stringResource(R.string.main_benefits))
                    food.mainBenefits.forEachIndexed { i, text ->
                        Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.Top) {
                            Box(Modifier.size(30.dp).clip(CircleShape).background(BrandGreen), contentAlignment = Alignment.Center) {
                                Text("${i + 1}", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(text, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
                SoftCard(Modifier.fillMaxWidth()) {
                    CardTitle(Icons.AutoMirrored.Filled.MenuBook, stringResource(R.string.islamic_reference))
                    food.references.forEachIndexed { i, ref ->
                        if (i > 0) HorizontalDivider(Modifier.padding(vertical = 10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(ref.title, style = MaterialTheme.typography.titleMedium, color = BrandGreen, modifier = Modifier.weight(1f))
                            Text(
                                ref.badge,
                                color = BrandGreen,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.primaryContainer).padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(ref.text, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                SoftCard(Modifier.fillMaxWidth()) {
                    CardTitle(Icons.Default.Description, stringResource(R.string.description))
                    Text(food.description, style = MaterialTheme.typography.bodyLarge)
                }
                SoftCard(Modifier.fillMaxWidth()) {
                    CardTitle(Icons.Default.Restaurant, stringResource(R.string.how_to_include))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        food.howToInclude.forEachIndexed { i, way ->
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                EmojiTile(listOf("🍃", "💧", "🍽️")[i % 3], 60.dp, corner = 30.dp)
                                Spacer(Modifier.height(6.dp))
                                Text(way, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
                Text(stringResource(R.string.nutrition_disclaimer), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun CardTitle(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 10.dp)) {
        Icon(icon, contentDescription = null, tint = BrandGreen)
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
fun QuickBenefitsScreen(onBack: () -> Unit, onOpen: (String) -> Unit) {
    Scaffold(topBar = { AppTopBar(stringResource(R.string.quick_benefits), onBack = onBack) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                Text(stringResource(R.string.quick_benefits_header), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items(Benefit.entries) { benefit ->
                val color = benefitColor(benefit)
                val foods = ProphetFoods.all.filter { benefit in it.benefits }
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(color.copy(alpha = 0.07f))
                        .border(1.5.dp, color.copy(alpha = 0.25f), RoundedCornerShape(26.dp))
                        .padding(18.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        EmojiTile(benefitEmoji(benefit), 58.dp, background = color.copy(alpha = 0.15f))
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                stringResource(
                                    when (benefit) {
                                        Benefit.ENERGY -> R.string.for_energy
                                        Benefit.DIGESTION -> R.string.for_digestion
                                        Benefit.HEART -> R.string.for_heart
                                        Benefit.IMMUNITY -> R.string.for_immunity
                                    }
                                ),
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Text(
                                stringResource(
                                    when (benefit) {
                                        Benefit.ENERGY -> R.string.for_energy_sub
                                        Benefit.DIGESTION -> R.string.for_digestion_sub
                                        Benefit.HEART -> R.string.for_heart_sub
                                        Benefit.IMMUNITY -> R.string.for_immunity_sub
                                    }
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(foods, key = { it.id }) { food ->
                            Column(
                                Modifier.width(80.dp).clip(RoundedCornerShape(16.dp)).clickable { onOpen(food.id) },
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                EmojiTile(food.emoji, 76.dp, background = MaterialTheme.colorScheme.surface)
                                Spacer(Modifier.height(4.dp))
                                Text(food.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, maxLines = 2)
                            }
                        }
                    }
                }
            }
            item {
                Text(stringResource(R.string.nutrition_disclaimer), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            }
        }
    }
}

// ------------------------------------------------------------------ Seasonal foods

@Composable
fun SeasonalScreen(onMenu: () -> Unit) {
    var month by rememberSaveable { mutableStateOf(LocalDate.now().monthValue) }
    var expanded by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<SeasonalItem?>(null) }
    val locale = com.marutiinfosoft.halalfoodchecker.ui.components.appLocale()
    fun monthName(m: Int) = Month.of(m).getDisplayName(TextStyle.FULL_STANDALONE, locale).uppercase(locale)
    val items = remember(month) { SeasonalFoods.forMonth(month).sortedBy { it.type } }

    val rows = remember(items) { items.chunked(3) }

    Scaffold(topBar = { AppTopBar(stringResource(R.string.nav_seasonal), onMenu = onMenu) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                    TextField(
                        value = monthName(month),
                        onValueChange = {},
                        readOnly = true,
                        leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = BrandGreen) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        textStyle = MaterialTheme.typography.titleMedium,
                        shape = RoundedCornerShape(20.dp),
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        ),
                        modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        (1..12).forEach { m ->
                            DropdownMenuItem(
                                text = { Text(monthName(m), style = MaterialTheme.typography.titleMedium) },
                                onClick = { month = m; expanded = false },
                            )
                        }
                    }
                }
            }
            items(rows) { row ->
                Row(
                    Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    row.forEach { item ->
                        Column(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { selected = item }
                                .padding(vertical = 14.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(item.emoji, fontSize = 40.sp)
                            Spacer(Modifier.height(6.dp))
                            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(
                                    item.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = 18.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                stringResource(if (item.type == ProduceType.FRUIT) R.string.fruit else R.string.vegetable),
                                fontSize = 12.sp,
                                color = BrandGreen,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                            )
                        }
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }

    selected?.let { item ->
        AppSheet(onDismiss = { selected = null }, title = item.name, emoji = item.emoji) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp).padding(bottom = 16.dp)) {
                Text(stringResource(if (item.type == ProduceType.FRUIT) R.string.fruit else R.string.vegetable), color = BrandGreen, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(10.dp))
                Text(item.note, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.in_season), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..12).forEach { m ->
                        val on = m in item.months
                        Text(
                            Month.of(m).getDisplayName(TextStyle.SHORT_STANDALONE, locale),
                            color = if (on) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (on) BrandGreen else MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------------ Health tips

@Composable
private fun tipDate(date: LocalDate): String {
    val today = LocalDate.now()
    return when (date) {
        today -> stringResource(R.string.today)
        today.minusDays(1) -> stringResource(R.string.yesterday)
        else -> date.format(DateTimeFormatter.ofPattern(if (date.year == today.year) "dd MMM" else "dd MMM yyyy", com.marutiinfosoft.halalfoodchecker.ui.components.appLocale()))
    }
}

@Composable
fun TipsScreen(onMenu: () -> Unit, onOpen: (String) -> Unit) {
    val tips = remember { HealthTips.all() }
    Scaffold(topBar = { AppTopBar(stringResource(R.string.nav_tips), onMenu = onMenu) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(tips, key = { it.id }) { tip ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                        .clickable { onOpen(tip.id) }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    EmojiTile(tip.emoji, 72.dp, corner = 18.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(tipDate(tip.date), color = BrandGreen, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(tip.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(tip.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = BrandGreen)
                }
            }
        }
    }
}

@Composable
fun TipDetailScreen(id: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val tip = remember(id) { HealthTips.byId(id) }
    val shareLabel = stringResource(R.string.share)
    Scaffold(
        topBar = {
            AppTopBar(stringResource(R.string.app_name), onBack = onBack, actions = {
                if (tip != null) {
                    IconButton(onClick = {
                        Intents.share(context, shareLabel, "${tip.title}\n\n${tip.body}\n\n${Intents.playStoreUrl(context)}")
                    }) { Icon(Icons.Default.Share, contentDescription = stringResource(R.string.share)) }
                }
            })
        },
    ) { padding ->
        if (tip == null) {
            EmptyState(Icons.Default.Search, stringResource(R.string.no_results), modifier = Modifier.padding(padding))
            return@Scaffold
        }
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Box(
                Modifier.fillMaxWidth().aspectRatio(1.75f).clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primaryContainer, MushboohAmber.copy(alpha = 0.25f)))),
                contentAlignment = Alignment.Center,
            ) { Text(tip.emoji, fontSize = 84.sp) }
            Spacer(Modifier.height(14.dp))
            SoftCard(Modifier.fillMaxWidth(), container = MaterialTheme.colorScheme.surfaceVariant) {
                Text(tipDate(tip.date), color = BrandGreen, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Text(tip.title, style = MaterialTheme.typography.headlineSmall)
                HorizontalDivider(Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline)
                Text(tip.body, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp, lineHeight = 23.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ------------------------------------------------------------------ Certification bodies & sources

@Composable
fun CertificationScreen(app: HalalApp, onMenu: () -> Unit) {
    val context = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    val language = com.marutiinfosoft.halalfoodchecker.data.content.ContentLocalizer.language
    // Certification bodies come from the halal_certifiers table (assets/halal_certifiers.json).
    val all by app.repository.certifiers.collectAsStateWithLifecycle(initialValue = emptyList())
    val collator = remember(language) { java.text.Collator.getInstance(java.util.Locale.forLanguageTag(language)) }
    val bodies = remember(query, all, collator) {
        all.filter {
            query.isBlank() || it.name.contains(query, true) || it.acronym.contains(query, true) ||
                it.country.contains(query, true) || CertificationBodies.countryName(it.country, language).contains(query, true)
        }.sortedWith { x, y -> collator.compare(x.name, y.name) }
    }
    val emailSubject = stringResource(R.string.nav_cert)
    Scaffold(
        topBar = {
            AppTopBar(stringResource(R.string.nav_cert), onMenu = onMenu, actions = {
                IconButton(onClick = { Intents.email(context, emailSubject) }) {
                    Icon(Icons.Outlined.Email, contentDescription = stringResource(R.string.nav_suggest))
                }
            })
        },
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                SearchField(query, { query = it }, stringResource(R.string.search_cert))
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.cert_count, bodies.size), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (bodies.isEmpty()) item { EmptyState(Icons.Default.Search, stringResource(R.string.no_results)) }
            items(bodies, key = { it.id }) { body -> CertifierCard(body, language) { url -> Intents.openUrl(context, url) } }
        }
    }
}

/** One certification body: emblem, name, acronym chip, flag and country, and its website when known. */
@Composable
private fun CertifierCard(body: com.marutiinfosoft.halalfoodchecker.data.HalalCertifierEntity, language: String, onWebsite: (String) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CertifierEmblem(body)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(body.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (body.acronym.isNotBlank()) {
                    Text(
                        body.acronym,
                        color = BrandGreenDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.primaryContainer).padding(horizontal = 9.dp, vertical = 3.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                }
                Text(CertificationBodies.flagFor(body.country), fontSize = 14.sp)
                Spacer(Modifier.width(6.dp))
                Text(
                    CertificationBodies.countryName(body.country, language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        val url = body.websiteUrl
        if (url != null) {
            Spacer(Modifier.width(8.dp))
            Column(
                Modifier.clip(RoundedCornerShape(12.dp)).clickable { onWebsite(url) }.padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(Icons.Default.Language, contentDescription = null, tint = HalalGreen, modifier = Modifier.size(28.dp))
                Spacer(Modifier.height(4.dp))
                Text(stringResource(R.string.website), color = HalalGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
            }
        }
    }
}

/** Round seal with the body's acronym (or initials), in a colour derived from its id. */
@Composable
private fun CertifierEmblem(body: com.marutiinfosoft.halalfoodchecker.data.HalalCertifierEntity) {
    val palette = listOf(Color(0xFF1F7A4D), Color(0xFFB3261E), Color(0xFF1E5AA8), Color(0xFF8A5A00), Color(0xFF6A1B9A), Color(0xFF00796B), Color(0xFFC2185B), Color(0xFF37474F))
    val color = palette[Math.floorMod(body.id.hashCode(), palette.size)]
    val label = body.acronym.takeIf { it.isNotBlank() && it.length <= 6 }
        ?: body.name.split(" ", "-", "–").filter { it.length > 2 && it.first().isLetter() }.take(3).joinToString("") { it.first().uppercase() }
    Box(Modifier.size(58.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            drawCircle(color.copy(alpha = 0.10f), radius = r)
            drawCircle(color, radius = r - 2.dp.toPx(), style = Stroke(width = 2.5.dp.toPx()))
            drawCircle(color, radius = r - 6.dp.toPx(), style = Stroke(width = 1.dp.toPx()))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("حلال", color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold, lineHeight = 11.sp)
            Text(label, color = color, fontSize = if (label.length > 4) 9.sp else 11.sp, fontWeight = FontWeight.Black, maxLines = 1, lineHeight = 12.sp)
        }
    }
}

@Composable
fun SourcesScreen(onMenu: () -> Unit) {
    val context = LocalContext.current
    val rows = remember { InfoSources.all.chunked(2) }
    Scaffold(topBar = { AppTopBar(stringResource(R.string.nav_sources), onMenu = onMenu) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                    Text(stringResource(R.string.sources_title), style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(R.string.sources_intro), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                }
            }
            items(rows) { row ->
                Row(
                    Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    row.forEach { source ->
                        Column(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(18.dp))
                                .border(2.dp, BrandGreen, RoundedCornerShape(18.dp))
                                .clickable { Intents.openUrl(context, source.website) }
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(Modifier.size(64.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                                Text(source.emoji, fontSize = 30.sp)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(source.name, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(2.dp))
                            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(source.fullName, fontSize = 12.5.sp, lineHeight = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                            }
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
