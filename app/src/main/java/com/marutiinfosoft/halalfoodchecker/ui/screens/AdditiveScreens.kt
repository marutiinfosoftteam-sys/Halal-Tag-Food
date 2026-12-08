package com.marutiinfosoft.halalfoodchecker.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marutiinfosoft.halalfoodchecker.HalalApp
import com.marutiinfosoft.halalfoodchecker.R
import com.marutiinfosoft.halalfoodchecker.data.Additive
import com.marutiinfosoft.halalfoodchecker.data.AdditivesData
import com.marutiinfosoft.halalfoodchecker.data.HalalStatus
import com.marutiinfosoft.halalfoodchecker.data.HistoryDetails
import com.marutiinfosoft.halalfoodchecker.data.ScanHistoryEntity
import com.marutiinfosoft.halalfoodchecker.data.status
import com.marutiinfosoft.halalfoodchecker.ui.components.AppSheet
import com.marutiinfosoft.halalfoodchecker.ui.components.AppTopBar
import com.marutiinfosoft.halalfoodchecker.ui.components.ConfirmDialog
import com.marutiinfosoft.halalfoodchecker.ui.components.EmptyState
import com.marutiinfosoft.halalfoodchecker.ui.components.SoftCard
import com.marutiinfosoft.halalfoodchecker.ui.components.StatusBadge
import com.marutiinfosoft.halalfoodchecker.ui.components.StatusChooserDialog
import com.marutiinfosoft.halalfoodchecker.ui.components.StatusOutlinePill
import com.marutiinfosoft.halalfoodchecker.ui.components.ToxicityGauge
import com.marutiinfosoft.halalfoodchecker.ui.components.additiveClassRes
import com.marutiinfosoft.halalfoodchecker.ui.components.brandTextColor
import com.marutiinfosoft.halalfoodchecker.ui.components.displayName
import com.marutiinfosoft.halalfoodchecker.ui.components.localizedExplanation
import com.marutiinfosoft.halalfoodchecker.ui.components.originLabel
import com.marutiinfosoft.halalfoodchecker.ui.components.statusLabel
import com.marutiinfosoft.halalfoodchecker.ui.components.toxicityLabel
import com.marutiinfosoft.halalfoodchecker.ui.theme.BrandGreen
import com.marutiinfosoft.halalfoodchecker.ui.theme.statusColor
import kotlinx.coroutines.launch

@Composable
fun SearchField(value: String, onValueChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier) {
    val focus = LocalFocusManager.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (value.isNotEmpty()) IconButton(onClick = { onValueChange("") }) { Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.clear)) }
        },
        singleLine = true,
        shape = RoundedCornerShape(22.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        ),
    )
}

@Composable
fun StatusFilterRow(selected: HalalStatus?, onSelect: (HalalStatus?) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(horizontal = 16.dp)) {
        val options = listOf<HalalStatus?>(null, HalalStatus.HALAL, HalalStatus.MUSHBOOH, HalalStatus.HARAM)
        items(options) { s ->
            val color = if (s == null) BrandGreen else statusColor(s)
            FilterChip(
                selected = selected == s,
                onClick = { onSelect(s) },
                label = { Text(if (s == null) stringResource(R.string.status_all) else statusLabel(s), fontWeight = FontWeight.SemiBold) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = color,
                    selectedLabelColor = Color.White,
                    labelColor = color,
                ),
                border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selected == s, borderColor = color.copy(alpha = 0.5f)),
            )
        }
    }
}

@Composable
fun AdditivesScreen(app: HalalApp, onMenu: () -> Unit, onOpen: (String) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf<HalalStatus?>(null) }
    val custom by app.repository.customStatuses.collectAsStateWithLifecycle()
    val catalogue by AdditivesData.state.collectAsStateWithLifecycle()
    val list = remember(query, filter, custom, catalogue) {
        val q = query.trim().lowercase().replace(" ", "")
        catalogue.filter { a ->
            val status = custom[a.code] ?: a.status
            (filter == null || status == filter) &&
                (q.isEmpty() || a.code.lowercase().contains(q) || a.code.lowercase().removePrefix("e").startsWith(q) || a.name.lowercase().replace(" ", "").contains(q) || a.displayName().lowercase().replace(" ", "").contains(q))
        }
    }
    Scaffold(topBar = { AppTopBar(stringResource(R.string.nav_additives), onMenu = onMenu) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            SearchField(query, { query = it }, stringResource(R.string.search_additives), Modifier.padding(16.dp))
            StatusFilterRow(filter) { filter = it }
            Spacer(Modifier.height(8.dp))
            if (list.isEmpty()) {
                EmptyState(Icons.Default.Search, stringResource(R.string.no_results))
            }
            LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(list, key = { it.code }) { a -> AdditiveRow(a, custom[a.code]) { onOpen(a.code) } }
            }
        }
    }
}

@Composable
private fun AdditiveRow(additive: Additive, custom: HalalStatus?, onClick: () -> Unit) {
    val status = custom ?: additive.status
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(additive.code, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(additive.displayName(), style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                ToxicityGauge(additive.toxicity)
                Spacer(Modifier.width(8.dp))
                Text(toxicityLabel(additive.toxicity), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            StatusBadge(status, compact = true)
            if (custom != null) {
                Text(stringResource(R.string.custom_badge), style = MaterialTheme.typography.bodyMedium, color = BrandGreen, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(5.dp))
            Text(additive.origin.emoji, fontSize = 24.sp)
        }
    }
}

@Composable
fun AdditiveDetailScreen(app: HalalApp, code: String, onBack: () -> Unit) {
    val catalogue by AdditivesData.state.collectAsStateWithLifecycle()
    val additive = remember(code, catalogue) { AdditivesData.find(code) }
    val custom by app.repository.customStatuses.collectAsStateWithLifecycle()
    var choosing by rememberSaveable { mutableStateOf(false) }
    Scaffold(topBar = { AppTopBar(additive?.code ?: code, onBack = onBack) }) { padding ->
        if (additive == null) {
            EmptyState(Icons.Default.Search, stringResource(R.string.no_results), modifier = Modifier.padding(padding))
            return@Scaffold
        }
        val userStatus = custom[additive.code]
        val status = userStatus ?: additive.status
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp)) {
            Text(additive.code, style = MaterialTheme.typography.headlineMedium)
            Text(additive.displayName(), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Normal))
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusBadge(status)
                if (userStatus != null) {
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.custom_status_note, statusLabel(additive.status)), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(18.dp))
            SoftCard(Modifier.fillMaxWidth(), padding = PaddingValues(0.dp)) {
                InfoRow(stringResource(R.string.category_label), stringResource(additiveClassRes(additive.category)))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                InfoRow(stringResource(R.string.origin_label), additive.origin.emoji + "  " + originLabel(additive.origin))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.toxicity_label), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    ToxicityGauge(additive.toxicity)
                    Spacer(Modifier.width(8.dp))
                    Text(toxicityLabel(additive.toxicity), style = MaterialTheme.typography.titleMedium)
                }
            }
            if (additive.note.isNotBlank()) {
                Spacer(Modifier.height(16.dp))
                SoftCard(Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.description), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(localizedExplanation(additive.explanationKey, additive.note), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(20.dp))
            com.marutiinfosoft.halalfoodchecker.ui.components.PrimaryButton(stringResource(R.string.change_my_status), { choosing = true }, Modifier.fillMaxWidth())
        }
        if (choosing) {
            StatusChooserDialog(
                title = stringResource(R.string.your_status),
                current = status,
                onDismiss = { choosing = false },
                onChoose = {
                    app.repository.setCustomStatus(additive.code, if (it == additive.status) null else it)
                    choosing = false
                },
                resetLabel = stringResource(R.string.reset_default, statusLabel(additive.status)),
                onReset = {
                    app.repository.setCustomStatus(additive.code, null)
                    choosing = false
                },
            )
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun HistoryScreen(app: HalalApp, onMenu: () -> Unit, onOpen: (ScanHistoryEntity) -> Unit) {
    val scope = rememberCoroutineScope()
    val history by app.repository.history.collectAsStateWithLifecycle(initialValue = null)
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf<HalalStatus?>(null) }
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    val items = remember(history, query, filter) {
        history.orEmpty().filter { h ->
            (filter == null || h.status == filter) &&
                (query.isBlank() || h.productName.contains(query, true) || HistoryDetails.parse(h.resultJson).brand.contains(query, true) || h.barcode.orEmpty().contains(query))
        }
    }
    Scaffold(
        topBar = {
            AppTopBar(stringResource(R.string.nav_history), onMenu = onMenu, actions = {
                if (!history.isNullOrEmpty()) {
                    IconButton(onClick = { confirmClear = true }) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = stringResource(R.string.clear_history))
                    }
                }
            })
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (!history.isNullOrEmpty()) {
                SearchField(query, { query = it }, stringResource(R.string.search_history), Modifier.padding(16.dp))
                StatusFilterRow(filter) { filter = it }
                Spacer(Modifier.height(8.dp))
            }
            when {
                history == null -> Unit
                history!!.isEmpty() -> EmptyState(Icons.Default.History, stringResource(R.string.history_empty), stringResource(R.string.no_scans_sub))
                items.isEmpty() -> EmptyState(Icons.Default.Search, stringResource(R.string.no_results))
            }
            LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(items, key = { it.id }) { item ->
                    HistoryRow(item, trailing = {
                        IconButton(onClick = { scope.launch { app.repository.deleteHistory(item.id) } }) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }) { onOpen(item) }
                }
            }
        }
    }
    if (confirmClear) {
        ConfirmDialog(
            title = stringResource(R.string.clear_history),
            message = stringResource(R.string.clear_history_confirm),
            confirmText = stringResource(R.string.delete),
            icon = Icons.Default.DeleteSweep,
            destructive = true,
            onDismiss = { confirmClear = false },
            onConfirm = {
                confirmClear = false
                scope.launch { app.repository.clearHistory() }
            },
        )
    }
}

private fun filterAdditives(catalogue: List<Additive>, rawQuery: String): List<Additive> {
    val q = rawQuery.trim().lowercase().replace(" ", "")
    if (q.isEmpty()) return catalogue
    return catalogue.filter { a ->
        a.code.lowercase().contains(q) ||
            a.code.lowercase().removePrefix("e").startsWith(q) ||
            a.name.lowercase().replace(" ", "").contains(q) ||
            a.displayName().lowercase().replace(" ", "").contains(q)
    }
}

private fun resolveAdditiveInput(raw: String): Additive? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null
    val codeCandidate = if (trimmed.first().isDigit()) "E$trimmed" else trimmed
    val normalized = AdditivesData.normalize(codeCandidate)
    if (normalized != null) {
        AdditivesData.find(normalized)?.let { return it }
    }
    return null
}

@Composable
fun PreferencesScreen(app: HalalApp, onMenu: () -> Unit, onOpenAdditive: (String) -> Unit) {
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val custom by app.repository.customStatuses.collectAsStateWithLifecycle()
    val catalogue by AdditivesData.state.collectAsStateWithLifecycle()
    var input by rememberSaveable { mutableStateOf("") }
    var showPickerSheet by rememberSaveable { mutableStateOf(false) }
    var sheetQuery by rememberSaveable { mutableStateOf("") }
    var adding by rememberSaveable { mutableStateOf<String?>(null) }
    var editing by rememberSaveable { mutableStateOf<String?>(null) }

    val inlineSuggestions = remember(input, catalogue) {
        if (input.isBlank()) emptyList() else filterAdditives(catalogue, input).take(4)
    }

    fun openAddFlow() {
        focusManager.clearFocus()
        keyboard?.hide()
        val exact = resolveAdditiveInput(input)
        if (exact != null) {
            adding = exact.code
            input = ""
        } else {
            sheetQuery = input.trim()
            showPickerSheet = true
        }
    }

    Scaffold(topBar = { AppTopBar(stringResource(R.string.nav_preferences), onMenu = onMenu) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(14.dp)) {
            item {
                Text(stringResource(R.string.criteria_title), style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(4.dp))
                Text(stringResource(R.string.criteria_subtitle), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                CriteriaCards(app.prefs)
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.custom_codes_title), style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(4.dp))
                Text(stringResource(R.string.custom_codes_sub), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                // Typing + Add bar matching screenshot 7: always responsive, Add opens the E-code list (screenshot 8).
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.4.dp, BrandGreen, RoundedCornerShape(14.dp))
                        .padding(start = 12.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (input.isEmpty()) {
                            Text(
                                stringResource(R.string.add_additive_hint),
                                fontSize = 13.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        BasicTextField(
                            value = input,
                            onValueChange = { input = it.take(32) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                            cursorBrush = SolidColor(BrandGreen),
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { openAddFlow() }),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (input.isNotEmpty()) {
                        IconButton(onClick = { input = "" }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.clear), tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        }
                    }
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable { openAddFlow() }
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(stringResource(R.string.add), fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = brandTextColor())
                    }
                }
                if (inlineSuggestions.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
                    ) {
                        inlineSuggestions.forEachIndexed { idx, sug ->
                            val effective = custom[sug.code] ?: sug.status
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        focusManager.clearFocus()
                                        keyboard?.hide()
                                        input = ""
                                        adding = sug.code
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(sug.code, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text(sug.displayName(), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                StatusOutlinePill(effective, onClick = {
                                    focusManager.clearFocus()
                                    keyboard?.hide()
                                    input = ""
                                    adding = sug.code
                                })
                            }
                            if (idx < inlineSuggestions.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.your_preferences, custom.size), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
            }
            if (custom.isEmpty()) {
                item {
                    SoftCard(Modifier.fillMaxWidth(), container = MaterialTheme.colorScheme.surfaceVariant, border = MaterialTheme.colorScheme.outlineVariant) {
                        EmptyState(Icons.AutoMirrored.Filled.FormatListBulleted, stringResource(R.string.no_custom), stringResource(R.string.no_custom_sub))
                    }
                }
            }
            items(custom.entries.sortedBy { it.key }.toList(), key = { it.key }) { (code, status) ->
                val additive = AdditivesData.find(code)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                        .clickable { onOpenAdditive(code) }
                        .padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(code, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(additive?.displayName().orEmpty(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Box(Modifier.clickable { editing = code }) { StatusBadge(status, compact = true) }
                    IconButton(onClick = { app.repository.setCustomStatus(code, null) }) {
                        Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    if (showPickerSheet) {
        val sheetItems = remember(sheetQuery, catalogue) { filterAdditives(catalogue, sheetQuery) }
        AppSheet(
            onDismiss = { showPickerSheet = false },
            title = stringResource(R.string.add_e_code),
            fullHeight = true,
            closeFirst = true,
        ) {
            Column(Modifier.fillMaxWidth().weight(1f, fill = false)) {
                AddCodeSearchField(
                    value = sheetQuery,
                    onValueChange = { sheetQuery = it },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
                Spacer(Modifier.height(4.dp))
                if (sheetItems.isEmpty()) {
                    EmptyState(Icons.Default.Search, stringResource(R.string.no_results))
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(sheetItems, key = { it.code }) { item ->
                            val currentStatus = custom[item.code] ?: item.status
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .shadow(1.5.dp, RoundedCornerShape(16.dp))
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { adding = item.code }
                                    .padding(start = 16.dp, end = 10.dp, top = 14.dp, bottom = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(item.code, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Spacer(Modifier.height(2.dp))
                                    Text(item.displayName(), fontSize = 13.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Spacer(Modifier.width(8.dp))
                                AddCodeStatusPill(currentStatus)
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    (adding ?: editing)?.let { code ->
        val additive = AdditivesData.find(code)
        StatusChooserDialog(
            title = "$code – ${additive?.displayName().orEmpty()}",
            current = custom[code] ?: additive?.status,
            onDismiss = { adding = null; editing = null },
            onChoose = {
                app.repository.setCustomStatus(code, it)
                adding = null
                editing = null
                showPickerSheet = false
                input = ""
            },
        )
    }
}

/** Search box of the Add E code sheet: light green fill with a green outline. */
@Composable
private fun AddCodeSearchField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
            .border(1.4.dp, BrandGreen.copy(alpha = 0.6f), shape)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text(stringResource(R.string.search_code_name), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            BasicTextField(
                value = value,
                onValueChange = { onValueChange(it.take(32)) },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(BrandGreen),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (value.isNotEmpty()) {
            IconButton(onClick = { onValueChange("") }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.clear), tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
        }
    }
}

/**
 * Outlined status pill of the Add E code list ("✓ HALAL", "⚠ MUSHBOOH", "✕ HARAM"). It is wide enough for
 * the whole word, which is never cut off.
 */
@Composable
private fun AddCodeStatusPill(status: HalalStatus) {
    val color = statusColor(status)
    val mark = when (status) {
        HalalStatus.HALAL -> "✓"
        HalalStatus.HARAM -> "✕"
        else -> "⚠"
    }
    Box(
        Modifier
            .widthIn(min = 118.dp)
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.12f))
            .border(1.4.dp, color.copy(alpha = 0.75f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text("$mark ${statusLabel(status).uppercase()}", color = color, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, maxLines = 1, softWrap = false)
    }
}
