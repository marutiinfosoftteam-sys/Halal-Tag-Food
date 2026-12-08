package com.marutiinfosoft.halalfoodchecker.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marutiinfosoft.halalfoodchecker.R
import com.marutiinfosoft.halalfoodchecker.core.LocaleHelper
import com.marutiinfosoft.halalfoodchecker.core.TipNotifications
import com.marutiinfosoft.halalfoodchecker.data.CriteriaIngredient
import com.marutiinfosoft.halalfoodchecker.data.Prefs
import com.marutiinfosoft.halalfoodchecker.ui.AppLogo
import com.marutiinfosoft.halalfoodchecker.ui.components.PrimaryButton
import com.marutiinfosoft.halalfoodchecker.ui.theme.Accent
import com.marutiinfosoft.halalfoodchecker.ui.theme.BrandGreen
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onDone: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1200)
        onDone()
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(Color(0xFFDDEFE6))) {
        val w = maxWidth
        val h = maxHeight
        val logoSize = minOf(w * 0.56f, h * 0.28f).coerceIn(104.dp, 340.dp)
        val spinnerSize = (logoSize * 0.18f).coerceIn(28.dp, 56.dp)
        val titleSp = minOf(w.value * 0.066f, h.value * 0.036f).coerceIn(18f, 40f).sp
        val loadingSp = (titleSp.value * 0.72f).coerceIn(14f, 28f).sp
        val bottomArtReserve = (h * 0.15f).coerceIn(60.dp, 180.dp)

        SplashBackdrop(bottomArtReserve)

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(0.45f))
            AppLogo(logoSize * 1.07f)
            Spacer(Modifier.weight(0.28f))
            CircularProgressIndicator(
                color = BrandGreen,
                strokeWidth = 3.5.dp,
                modifier = Modifier.size(spinnerSize),
            )
            Spacer(Modifier.weight(0.30f))
            Text(
                stringResource(R.string.app_name),
                fontSize = titleSp,
                lineHeight = titleSp * 1.18f,
                fontWeight = FontWeight.Bold,
                color = BrandGreen,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.weight(0.26f))
            Text(
                stringResource(R.string.splash_loading),
                fontSize = loadingSp,
                fontWeight = FontWeight.SemiBold,
                color = BrandGreen,
                maxLines = 1,
            )
            Spacer(Modifier.weight(0.18f))
            Spacer(Modifier.height(bottomArtReserve))
        }
    }
}

@Composable
private fun SplashBackdrop(bottomReserve: Dp) {
    val navBottomPx = WindowInsets.navigationBars.getBottom(LocalDensity.current).toFloat()
    val reservePx = with(LocalDensity.current) { bottomReserve.toPx() }
    val textMeasurer = rememberTextMeasurer()

    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val blob = BrandGreen.copy(alpha = 0.86f)

        // Top-right curved shape & upper-left organic oval matching the overall style.
        drawPath(Path().apply {
            moveTo(w * 0.28f, 0f)
            cubicTo(w * 0.46f, h * 0.12f, w * 0.74f, h * 0.01f, w, h * 0.15f)
            lineTo(w, 0f)
            close()
        }, blob)
        drawOval(blob, topLeft = Offset(-w * 0.26f, h * 0.10f), size = Size(w * 0.44f, h * 0.18f))

        // Anchor the bottom food illustration right above the system navigation bar.
        val baseY = h - navBottomPx
        val unit = minOf(w * 0.24f, reservePx * 0.92f)

        // Left food canister + tilted HARAM tag.
        val canW = unit * 0.88f
        val canH = unit * 0.98f
        val canLeft = w * 0.03f
        val canTop = baseY - canH * 0.90f
        drawRoundRect(Color(0xFF1F4E78), Offset(canLeft, canTop), Size(canW, canH), CornerRadius(unit * 0.10f))
        drawRoundRect(Color(0xFFD5DCE0), Offset(canLeft + canW * 0.04f, canTop - canH * 0.07f), Size(canW * 0.92f, canH * 0.12f), CornerRadius(unit * 0.06f))
        drawRect(Color(0xFFF4EFE6), Offset(canLeft, canTop + canH * 0.24f), Size(canW, canH * 0.36f))
        drawRect(Color(0xFFDF3B36), Offset(canLeft + canW * 0.10f, canTop + canH * 0.31f), Size(canW * 0.56f, canH * 0.20f))
        drawTagBadge(
            textMeasurer = textMeasurer,
            label = "HARAM",
            center = Offset(canLeft + canW * 0.88f, canTop + canH * 0.24f),
            tagW = unit * 0.58f,
            tagH = unit * 0.28f,
            angle = 34f,
            bg = Color(0xFFF26A3D),
        )

        // Center-bottom snack pouches + mini tag.
        val p1Left = w * 0.36f
        val p1Top = baseY - unit * 0.62f
        rotate(-6f, Offset(p1Left + unit * 0.24f, p1Top + unit * 0.30f)) {
            drawRoundRect(Color(0xFF188875), Offset(p1Left, p1Top), Size(unit * 0.48f, unit * 0.60f), CornerRadius(unit * 0.05f))
            drawCircle(Color(0xFFF6C945), radius = unit * 0.11f, center = Offset(p1Left + unit * 0.24f, p1Top + unit * 0.28f))
        }
        val p2Left = w * 0.47f
        val p2Top = baseY - unit * 0.54f
        rotate(16f, Offset(p2Left + unit * 0.23f, p2Top + unit * 0.28f)) {
            drawRoundRect(Color(0xFFE74C3C), Offset(p2Left, p2Top), Size(unit * 0.46f, unit * 0.54f), CornerRadius(unit * 0.05f))
            drawCircle(Color(0xFFFDF8EE), radius = unit * 0.11f, center = Offset(p2Left + unit * 0.23f, p2Top + unit * 0.25f))
        }

        // Right golden jar + tilted HALAL tag.
        val jarW = unit * 0.74f
        val jarH = unit * 0.88f
        val jarLeft = w - jarW - w * 0.05f
        val jarTop = baseY - jarH * 0.90f
        drawRoundRect(Color(0xFFF4A62A), Offset(jarLeft, jarTop), Size(jarW, jarH), CornerRadius(unit * 0.12f))
        drawRoundRect(Color(0xFFD5DCE0), Offset(jarLeft + jarW * 0.06f, jarTop - jarH * 0.08f), Size(jarW * 0.88f, jarH * 0.12f), CornerRadius(unit * 0.06f))
        // Simple leaf emblem on the right jar.
        val leafCenter = Offset(jarLeft + jarW * 0.54f, jarTop + jarH * 0.44f)
        rotate(-26f, leafCenter) {
            drawOval(Color(0xFF3DA35D), topLeft = Offset(leafCenter.x - jarW * 0.16f, leafCenter.y - jarH * 0.22f), size = Size(jarW * 0.32f, jarH * 0.44f))
        }
        drawTagBadge(
            textMeasurer = textMeasurer,
            label = "HALAL",
            center = Offset(jarLeft + jarW * 0.08f, jarTop + jarH * 0.24f),
            tagW = unit * 0.54f,
            tagH = unit * 0.26f,
            angle = -46f,
            bg = Color(0xFF39B57A),
        )

        // Foreground rolling green hills at bottom (opaque so items sit cleanly behind the hill).
        val waveBack = Color(0xFFAADCC5)
        val waveFront = Color(0xFF63BA91)
        drawPath(Path().apply {
            moveTo(0f, h)
            lineTo(0f, baseY - unit * 0.34f)
            cubicTo(w * 0.24f, baseY - unit * 0.46f, w * 0.44f, baseY - unit * 0.06f, w * 0.64f, baseY - unit * 0.18f)
            cubicTo(w * 0.82f, baseY - unit * 0.30f, w * 0.92f, baseY - unit * 0.42f, w, baseY - unit * 0.36f)
            lineTo(w, h)
            close()
        }, waveBack)
        drawPath(Path().apply {
            moveTo(0f, h)
            lineTo(0f, baseY - unit * 0.24f)
            cubicTo(w * 0.26f, baseY - unit * 0.34f, w * 0.42f, baseY - unit * 0.04f, w * 0.62f, baseY - unit * 0.14f)
            cubicTo(w * 0.80f, baseY - unit * 0.24f, w * 0.90f, baseY - unit * 0.36f, w, baseY - unit * 0.30f)
            lineTo(w, h)
            close()
        }, waveFront)
    }
}

private fun DrawScope.drawTagBadge(
    textMeasurer: TextMeasurer,
    label: String,
    center: Offset,
    tagW: Float,
    tagH: Float,
    angle: Float,
    bg: Color,
) {
    rotate(angle, center) {
        val left = center.x - tagW / 2f
        val top = center.y - tagH / 2f
        val tip = tagH * 0.38f
        val path = Path().apply {
            moveTo(left + tip, top)
            lineTo(left + tagW, top)
            lineTo(left + tagW, top + tagH)
            lineTo(left + tip, top + tagH)
            lineTo(left, center.y)
            close()
        }
        drawPath(path, bg)
        drawCircle(Color.White, radius = tagH * 0.12f, center = Offset(left + tip * 0.72f, center.y))
        val fontSizePx = tagH * 0.42f
        val layout = textMeasurer.measure(
            text = label,
            style = TextStyle(
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = fontSizePx.toSp(),
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
            maxLines = 1,
        )
        val textX = left + tip + (tagW - tip - layout.size.width) / 2f
        val textY = center.y - layout.size.height / 2f
        drawText(layout, topLeft = Offset(textX.coerceAtLeast(left + tip * 0.9f), textY))
    }
}

@Composable
fun OnboardingScreen(
    prefs: Prefs,
    onLanguageChanged: (String) -> Unit,
    onOpenPrivacy: () -> Unit,
    onFinished: () -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var step by rememberSaveable { mutableStateOf(0) }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        prefs.setTipNotifications(granted)
        TipNotifications.sync(context, granted)
        onFinished()
    }
    BackHandler(enabled = step > 0) { step-- }

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).statusBarsPadding().navigationBarsPadding(),
    ) {
        StepIndicator(step)
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (step) {
                0 -> LanguageStep(onLanguageChanged)
                1 -> CriteriaStep(prefs)
                else -> PrivacyStep(onOpenPrivacy)
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
            when (step) {
                0 -> PrimaryButton(stringResource(R.string.continue_), { step = 1 }, Modifier.fillMaxWidth())
                1 -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = { step = 0 },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(18.dp),
                    ) { Text(stringResource(R.string.back), fontSize = 15.sp, fontWeight = FontWeight.Bold) }
                    PrimaryButton(stringResource(R.string.continue_), { step = 2 }, Modifier.weight(1f))
                }
                else -> {
                    PrimaryButton(stringResource(R.string.agree_continue), {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !TipNotifications.canPost(context)) {
                            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onFinished()
                        }
                    }, Modifier.fillMaxWidth())
                    TextButton(onClick = { step = 1 }, modifier = Modifier.fillMaxWidth().height(40.dp)) {
                        Text(stringResource(R.string.back), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun StepIndicator(step: Int) {
    Row(
        Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 0..2) {
            val active = i == step
            Box(
                Modifier.size(36.dp).clip(CircleShape).background(if (active) BrandGreen else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Text("${i + 1}", color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            if (i < 2) {
                Box(Modifier.padding(horizontal = 10.dp).width(40.dp).height(3.dp).background(if (i < step) BrandGreen else MaterialTheme.colorScheme.outlineVariant))
            }
        }
    }
}

@Composable
private fun LanguageStep(onLanguageChanged: (String) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val app = context.applicationContext as com.marutiinfosoft.halalfoodchecker.HalalApp
    val current = LocaleHelper.current(app.prefs.language)
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(92.dp).clip(RoundedCornerShape(24.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) { AppLogo(70.dp) }
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.onboarding_welcome), fontSize = 23.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(stringResource(R.string.onboarding_choose_language), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        LanguageList(current, onLanguageChanged)
    }
}

fun flagFor(tag: String) = when (tag) {
    "es" -> "🇪🇸"
    "en" -> "🇺🇸"
    "fr" -> "🇫🇷"
    "ar" -> "🇦🇪"
    "de" -> "🇩🇪"
    "it" -> "🇮🇹"
    "tr" -> "🇹🇷"
    "ru" -> "🇷🇺"
    "ja" -> "🇯🇵"
    "zh" -> "🇨🇳"
    "hi" -> "🇮🇳"
    "pt" -> "🇵🇹"
    "nl" -> "🇳🇱"
    "bn" -> "🇧🇩"
    "id" -> "🇮🇩"
    "ur" -> "🇵🇰"
    "ms" -> "🇲🇾"
    "sw" -> "🇹🇿"
    "sq" -> "🇦🇱"
    "fa" -> "🇮🇷"
    "ha" -> "🇳🇬"
    else -> "🌐"
}

/**
 * The language list used by both onboarding and Settings, so the two always show the same
 * languages in the same order and behave the same way (tap = switch the app language).
 */
@Composable
fun LanguageList(current: String, onLanguageChanged: (String) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        LocaleHelper.supported.forEach { (tag, label) ->
            val selected = tag == current
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(if (selected) 2.dp else 1.dp, if (selected) BrandGreen else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                    .clickable { if (!selected) onLanguageChanged(tag) }
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(flagFor(tag), fontSize = 20.sp)
                Spacer(Modifier.width(12.dp))
                Text(
                    label,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 14.5.sp,
                        textDirection = TextDirection.Content,
                    ),
                    modifier = Modifier.weight(1f),
                )
                if (selected) Icon(Icons.Default.Check, contentDescription = null, tint = Accent, modifier = Modifier.size(19.dp))
                else Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
            }
        }
    }
}

@Composable
private fun CriteriaStep(prefs: Prefs) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(stringResource(R.string.criteria_title), fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp)
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.criteria_subtitle), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        CriteriaCards(prefs)
        Spacer(Modifier.height(16.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(16.dp).clip(CircleShape).background(BrandGreen))
            Spacer(Modifier.width(12.dp))
            Text(stringResource(R.string.criteria_hint), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** The three VIN / ENZ / ALV cards. Tapping the pill lets the user choose the status. */
@Composable
fun CriteriaCards(prefs: Prefs) {
    val criteria by prefs.criteria.collectAsStateWithLifecycle()
    var editing by rememberSaveable { mutableStateOf<CriteriaIngredient?>(null) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max)) {
        CriteriaIngredient.entries.forEach { item ->
            val status = criteria[item] ?: com.marutiinfosoft.halalfoodchecker.data.HalalStatus.MUSHBOOH
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .widthIn(min = 0.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { editing = item }
                    .padding(horizontal = 6.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier.size(50.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFFF3E7D3)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        when (item) {
                            CriteriaIngredient.VINEGAR -> "💧"
                            CriteriaIngredient.ENZYME -> "⚗️"
                            CriteriaIngredient.VANILLA -> "🌼"
                        },
                        fontSize = 24.sp,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(item.shortCode, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        stringResource(
                            when (item) {
                                CriteriaIngredient.VINEGAR -> R.string.criteria_vinegar
                                CriteriaIngredient.ENZYME -> R.string.criteria_enzyme
                                CriteriaIngredient.VANILLA -> R.string.criteria_vanilla
                            }
                        ),
                        fontSize = 12.sp,
                        lineHeight = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(8.dp))
                com.marutiinfosoft.halalfoodchecker.ui.components.StatusOutlinePill(status, { editing = item }, Modifier.fillMaxWidth())
            }
        }
    }
    editing?.let { item ->
        com.marutiinfosoft.halalfoodchecker.ui.components.StatusChooserDialog(
            title = item.shortCode + " – " + stringResource(
                when (item) {
                    CriteriaIngredient.VINEGAR -> R.string.criteria_vinegar
                    CriteriaIngredient.ENZYME -> R.string.criteria_enzyme
                    CriteriaIngredient.VANILLA -> R.string.criteria_vanilla
                }
            ),
            current = criteria[item],
            onDismiss = { editing = null },
            onChoose = {
                prefs.setCriteria(item, it)
                editing = null
            },
        )
    }
}

@Composable
private fun PrivacyStep(onOpenPrivacy: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(110.dp).clip(RoundedCornerShape(28.dp)).background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(70.dp).clip(RoundedCornerShape(20.dp)).background(Accent), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(stringResource(R.string.privacy_title), fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(stringResource(R.string.privacy_subtitle), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(14.dp))
        Text(
            stringResource(R.string.privacy_summary),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                .clickable(onClick = onOpenPrivacy)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(stringResource(R.string.privacy_policy), style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp), modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, modifier = Modifier.size(20.dp))
        }
    }
}
