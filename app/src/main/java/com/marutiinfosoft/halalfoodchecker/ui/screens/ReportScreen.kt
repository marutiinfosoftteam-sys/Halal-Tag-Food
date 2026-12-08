package com.marutiinfosoft.halalfoodchecker.ui.screens

import android.net.Uri
import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import coil.compose.AsyncImage
import com.marutiinfosoft.halalfoodchecker.HalalApp
import com.marutiinfosoft.halalfoodchecker.R
import com.marutiinfosoft.halalfoodchecker.core.ImageFiles
import com.marutiinfosoft.halalfoodchecker.core.Intents
import com.marutiinfosoft.halalfoodchecker.ui.components.AppTopBar
import com.marutiinfosoft.halalfoodchecker.ui.components.PrimaryButton
import com.marutiinfosoft.halalfoodchecker.ui.theme.BrandGreen
import kotlinx.coroutines.launch

private const val SLOTS = 3

@Composable
fun ReportScreen(app: HalalApp, initialBarcode: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var barcode by rememberSaveable { mutableStateOf(initialBarcode) }
    var email by rememberSaveable { mutableStateOf(app.prefs.email.value) }
    var comment by rememberSaveable { mutableStateOf("") }
    // Six photo slots: 0-2 front of the product, 3-5 ingredient list. Stored as Uri strings ("" = empty).
    var photos by rememberSaveable { mutableStateOf(List(SLOTS * 2) { "" }) }
    var target by rememberSaveable { mutableStateOf(-1) }
    var showSheet by rememberSaveable { mutableStateOf(false) }

    val picker = rememberIngredientImagePicker { uri ->
        val slot = target
        if (slot in photos.indices) photos = photos.toMutableList().also { it[slot] = uri.toString() }
        target = -1
    }

    val fmtBarcode = stringResource(R.string.barcode_label)
    val fmtPhotos = stringResource(R.string.report_photos_summary)
    val labelEmail = stringResource(R.string.email_title)
    val labelSend = stringResource(R.string.send)
    val fmtSubject = stringResource(R.string.report_subject)

    fun send() {
        val attached = photos.filter { it.isNotBlank() }.map(Uri::parse)
        if (barcode.isBlank() && attached.isEmpty()) {
            Toast.makeText(context, R.string.report_need_content, Toast.LENGTH_LONG).show()
            return
        }
        if (email.isNotBlank() && !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            Toast.makeText(context, R.string.email_invalid, Toast.LENGTH_LONG).show()
            return
        }
        if (email.isNotBlank()) app.prefs.setEmail(email)
        scope.launch {
            val uris = attached.mapNotNull { ImageFiles.copyToCache(context, it) }
            val front = photos.take(SLOTS).count { it.isNotBlank() }
            val body = buildString {
                appendLine(fmtBarcode.format(barcode.ifBlank { "-" }))
                appendLine(fmtPhotos.format(front, uris.size - front))
                if (email.isNotBlank()) appendLine(labelEmail + ": " + email.trim())
                appendLine()
                append(comment.trim())
            }
            Intents.emailWithAttachments(
                context,
                labelSend,
                fmtSubject.format(barcode.ifBlank { "-" }),
                body,
                uris,
            )
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(stringResource(R.string.report_title), onBack = onBack, actions = {
                IconButton(onClick = ::send) { Icon(Icons.AutoMirrored.Filled.Send, contentDescription = stringResource(R.string.send)) }
            })
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(16.dp)) {
            SectionTitle(Icons.Default.QrCode, stringResource(R.string.barcode_section))
            OutlinedTextField(
                value = barcode,
                onValueChange = { v -> barcode = v.filter { it.isDigit() }.take(14) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            )
            Spacer(Modifier.height(20.dp))
            SectionTitle(Icons.Default.Inventory2, stringResource(R.string.front_photos))
            PhotoRow(photos.subList(0, SLOTS), onAdd = { i -> target = i; showSheet = true }, onRemove = { i ->
                photos = photos.toMutableList().also { it[i] = "" }
            })
            Spacer(Modifier.height(20.dp))
            SectionTitle(Icons.AutoMirrored.Filled.ListAlt, stringResource(R.string.ingredient_photos))
            PhotoRow(photos.subList(SLOTS, SLOTS * 2), onAdd = { i -> target = SLOTS + i; showSheet = true }, onRemove = { i ->
                photos = photos.toMutableList().also { it[SLOTS + i] = "" }
            })
            Spacer(Modifier.height(20.dp))
            SectionTitle(Icons.Default.Person, stringResource(R.string.tell_us))
            TextField(
                value = email,
                onValueChange = { email = it },
                placeholder = { Text(stringResource(R.string.email_hint)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = TextFieldDefaults.colors(unfocusedContainerColor = Color.Transparent, focusedContainerColor = Color.Transparent),
                modifier = Modifier.fillMaxWidth(),
            )
            TextField(
                value = comment,
                onValueChange = { comment = it.take(2000) },
                placeholder = { Text(stringResource(R.string.explain_hint)) },
                minLines = 4,
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
            PrimaryButton(stringResource(R.string.send), ::send, Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.report_note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }

    if (showSheet) {
        IngredientSourceSheet(
            title = stringResource(R.string.add_photo),
            onDismiss = { showSheet = false; target = -1 },
            onCamera = { showSheet = false; picker.takePhoto() },
            onGallery = { showSheet = false; picker.pickFromGallery() },
        )
    }
}

@Composable
private fun SectionTitle(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(26.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PhotoRow(slots: List<String>, onAdd: (Int) -> Unit, onRemove: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        slots.forEachIndexed { i, uri ->
            Box(
                Modifier
                    .weight(1f)
                    .aspectRatio(0.8f)
                    .clip(RoundedCornerShape(18.dp))
                    .border(2.dp, BrandGreen.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                    .clickable { onAdd(i) },
                contentAlignment = Alignment.Center,
            ) {
                if (uri.isBlank()) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = stringResource(R.string.add_photo), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f), modifier = Modifier.size(40.dp))
                } else {
                    AsyncImage(model = uri.toUri(), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    IconButton(
                        onClick = { onRemove(i) },
                        modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(30.dp).clip(CircleShape).background(Color(0xAA000000)),
                    ) { Icon(Icons.Default.Close, contentDescription = stringResource(R.string.remove_photo), tint = Color.White, modifier = Modifier.size(18.dp)) }
                }
            }
        }
    }
}
