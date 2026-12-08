package com.marutiinfosoft.halalfoodchecker.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.StarRate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.marutiinfosoft.halalfoodchecker.HalalApp
import com.marutiinfosoft.halalfoodchecker.R
import com.marutiinfosoft.halalfoodchecker.core.Intents
import com.marutiinfosoft.halalfoodchecker.core.appVersion
import com.marutiinfosoft.halalfoodchecker.ui.components.RemoveAdsDialog
import com.marutiinfosoft.halalfoodchecker.ui.components.formatCountdown
import com.marutiinfosoft.halalfoodchecker.ui.components.rememberAdFreeRemainingSeconds
import com.marutiinfosoft.halalfoodchecker.ui.screens.AdditiveDetailScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.AdditivesScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.BarcodeScannerScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.CertificationScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.GuideScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.HistoryScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.HomeScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.IngredientResultScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.OnboardingScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.PreferencesScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.PrivacyScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.ProductResultScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.ProphetFoodDetailScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.ProphetFoodsScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.QuickBenefitsScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.ReportScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.SeasonalScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.SettingsScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.SourcesScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.SplashScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.TipDetailScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.TipsScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.TrackerDayScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.TrackerScreen
import com.marutiinfosoft.halalfoodchecker.ui.screens.TutorialScreen
import com.marutiinfosoft.halalfoodchecker.ui.theme.BrandGreen
import kotlinx.coroutines.launch

/** Side menu width matching the compact proportion in the reference layout. */
private const val DRAWER_WIDTH_FRACTION = 0.66f
private val DRAWER_MAX_WIDTH = 272.dp

private const val SCREEN_SCALE = 0.94f
private const val TEXT_EXTRA_SCALE = 0.98f

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val SCANNER = "scanner"
    const val PRODUCT = "product/{code}?record={record}"
    const val INGREDIENTS = "ingredients?uri={uri}&historyId={historyId}"
    const val ADDITIVES = "additives"
    const val ADDITIVE = "additive/{code}"
    const val HISTORY = "history"
    const val REPORT = "report?barcode={barcode}"
    const val TRACKER = "tracker"
    const val TRACKER_DAY = "tracker/day/{date}"
    const val PROPHET = "prophet"
    const val PROPHET_FOOD = "prophet/{id}"
    const val QUICK = "quick_benefits"
    const val SEASONAL = "seasonal"
    const val TIPS = "tips"
    const val TIP = "tip/{id}"
    const val CERT = "certification"
    const val PREFS = "preferences"
    const val SETTINGS = "settings"
    const val GUIDE = "guide"
    const val TUTORIAL = "tutorial/{kind}"
    const val SOURCES = "sources"
    const val PRIVACY = "privacy"

    fun product(code: String, record: Boolean = true) = "product/${Uri.encode(code)}?record=$record"
    fun ingredients(uri: Uri) = "ingredients?uri=${Uri.encode(uri.toString())}&historyId=-1"
    fun ingredientsFromHistory(id: Long) = "ingredients?historyId=$id"
    fun additive(code: String) = "additive/${Uri.encode(code)}"
    fun report(barcode: String? = null) = if (barcode.isNullOrBlank()) "report" else "report?barcode=${Uri.encode(barcode)}"
    fun trackerDay(date: String) = "tracker/day/$date"
    fun prophetFood(id: String) = "prophet/$id"
    fun tip(id: String) = "tip/$id"
    fun tutorial(kind: String) = "tutorial/$kind"

    /** Screens reachable from the drawer; they show the menu button instead of a back arrow. */
    val topLevel = setOf(HOME, ADDITIVES, HISTORY, TRACKER, PROPHET, SEASONAL, TIPS, CERT, PREFS, SETTINGS, GUIDE, SOURCES)
}

@Composable
fun AppRoot(
    app: HalalApp,
    pendingTipId: String?,
    onTipConsumed: () -> Unit,
    onLanguageChanged: (String) -> Unit,
) {
    val nav = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val onboardingDone by app.prefs.onboardingDone.collectAsStateWithLifecycle()
    val adRemainingSec = rememberAdFreeRemainingSeconds(app.prefs)
    var showRemoveAds by rememberSaveable { mutableStateOf(false) }

    val openDrawer: () -> Unit = { scope.launch { drawerState.open() } }
    BackHandler(enabled = drawerState.isOpen) { scope.launch { drawerState.close() } }

    LaunchedEffect(pendingTipId, route) {
        val id = pendingTipId
        if (id != null && route != null && route != Routes.SPLASH && route != Routes.ONBOARDING) {
            nav.navigate(Routes.tip(id))
            onTipConsumed()
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    ModalNavigationDrawer(
        drawerState = drawerState,
        // The drawer opens only from the menu button. Swipe gestures are enabled only while it is fully open,
        // so it can still be closed by swiping or tapping outside, but touching or swiping a screen never opens it.
        gesturesEnabled = drawerState.currentValue == DrawerValue.Open,
        drawerContent = {
            AppDrawer(current = route, adRemainingSec = adRemainingSec) { target ->
                scope.launch { drawerState.close() }
                when (target) {
                    DrawerTarget.RemoveAds -> showRemoveAds = true
                    DrawerTarget.Suggest -> Intents.email(nav.context, nav.context.getString(R.string.suggest_subject))
                    DrawerTarget.Rate -> Intents.rateApp(nav.context)
                    DrawerTarget.Share -> Intents.share(
                        nav.context,
                        nav.context.getString(R.string.nav_share),
                        nav.context.getString(R.string.share_text, Intents.playStoreUrl(nav.context)),
                    )
                    is DrawerTarget.Screen -> if (target.route != route) nav.navigateTopLevel(target.route)
                }
            }
        },
    ) {
        // Screens use a slightly smaller scale (about 8% for layout, 10% for text). The drawer is
        // outside this provider, so it keeps its original size.
        val base = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(base.density * SCREEN_SCALE, base.fontScale * TEXT_EXTRA_SCALE)) {
        NavHost(
            navController = nav,
            startDestination = Routes.SPLASH,
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() },
        ) {
            composable(Routes.SPLASH, enterTransition = { EnterTransition.None }, exitTransition = { ExitTransition.None }) {
                SplashScreen {
                    val next = if (onboardingDone) Routes.HOME else Routes.ONBOARDING
                    nav.navigate(next) { popUpTo(Routes.SPLASH) { inclusive = true } }
                }
            }
            composable(Routes.ONBOARDING) {
                OnboardingScreen(
                    prefs = app.prefs,
                    onLanguageChanged = onLanguageChanged,
                    onOpenPrivacy = { nav.navigate(Routes.PRIVACY) },
                    onFinished = {
                        app.prefs.setOnboardingDone()
                        nav.navigate(Routes.HOME) { popUpTo(Routes.ONBOARDING) { inclusive = true } }
                    },
                )
            }
            composable(Routes.HOME) {
                HomeScreen(
                    app = app,
                    onMenu = openDrawer,
                    onScanBarcode = { nav.navigate(Routes.SCANNER) },
                    onImageForIngredients = { nav.navigate(Routes.ingredients(it)) },
                    onOpenHistory = { nav.navigateTopLevel(Routes.HISTORY) },
                    onOpenHistoryItem = { item -> nav.openHistoryItem(item.id, item.barcode, item.scanType) },
                    onReport = { nav.navigate(Routes.report()) },
                    onTracker = { nav.navigateTopLevel(Routes.TRACKER) },
                    onProphetFoods = { nav.navigateTopLevel(Routes.PROPHET) },
                    onCertifications = { nav.navigateTopLevel(Routes.CERT) },
                    onRemoveAds = { showRemoveAds = true },
                )
            }
            composable(Routes.SCANNER) {
                BarcodeScannerScreen(
                    onBack = { nav.popBackStack() },
                    onBarcode = { code ->
                        nav.navigate(Routes.product(code)) { popUpTo(Routes.SCANNER) { inclusive = true } }
                    },
                )
            }
            composable(
                Routes.PRODUCT,
                arguments = listOf(
                    navArgument("code") { type = NavType.StringType },
                    navArgument("record") { type = NavType.BoolType; defaultValue = true },
                ),
            ) { entry ->
                ProductResultScreen(
                    app = app,
                    barcode = entry.arguments?.getString("code").orEmpty(),
                    record = entry.arguments?.getBoolean("record") ?: true,
                    onBack = { nav.popBackStack() },
                    onScanAgain = { nav.navigate(Routes.SCANNER) { popUpTo(Routes.HOME) } },
                    onScanIngredients = { uri -> nav.navigate(Routes.ingredients(uri)) },
                    onReport = { nav.navigate(Routes.report(it)) },
                    onAdditive = { nav.navigate(Routes.additive(it)) },
                )
            }
            composable(
                Routes.INGREDIENTS,
                arguments = listOf(
                    navArgument("uri") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("historyId") { type = NavType.LongType; defaultValue = -1L },
                ),
            ) { entry ->
                IngredientResultScreen(
                    app = app,
                    imageUri = entry.arguments?.getString("uri")?.let(Uri::parse),
                    historyId = entry.arguments?.getLong("historyId") ?: -1L,
                    onBack = { nav.popBackStack() },
                    onAdditive = { nav.navigate(Routes.additive(it)) },
                )
            }
            composable(Routes.ADDITIVES) {
                AdditivesScreen(app = app, onMenu = openDrawer, onOpen = { nav.navigate(Routes.additive(it)) })
            }
            composable(Routes.ADDITIVE, arguments = listOf(navArgument("code") { type = NavType.StringType })) { entry ->
                AdditiveDetailScreen(app = app, code = entry.arguments?.getString("code").orEmpty(), onBack = { nav.popBackStack() })
            }
            composable(Routes.HISTORY) {
                HistoryScreen(app = app, onMenu = openDrawer, onOpen = { item -> nav.openHistoryItem(item.id, item.barcode, item.scanType) })
            }
            composable(Routes.REPORT, arguments = listOf(navArgument("barcode") { type = NavType.StringType; nullable = true; defaultValue = null })) { entry ->
                ReportScreen(
                    app = app,
                    initialBarcode = entry.arguments?.getString("barcode").orEmpty(),
                    onBack = { nav.popBackStack() },
                )
            }
            composable(Routes.TRACKER) {
                TrackerScreen(
                    app = app,
                    onMenu = openDrawer,
                    onSettings = { nav.navigateTopLevel(Routes.SETTINGS) },
                    onProphetFoods = { nav.navigateTopLevel(Routes.PROPHET) },
                    onOpenDay = { date -> nav.navigate(Routes.trackerDay(date.toString())) },
                )
            }
            composable(Routes.TRACKER_DAY, arguments = listOf(navArgument("date") { type = NavType.StringType })) { entry ->
                TrackerDayScreen(
                    app = app,
                    dateIso = entry.arguments?.getString("date").orEmpty(),
                    onBack = { nav.popBackStack() },
                )
            }
            composable(Routes.PROPHET) {
                ProphetFoodsScreen(
                    onMenu = openDrawer,
                    onOpen = { nav.navigate(Routes.prophetFood(it)) },
                    onQuickBenefits = { nav.navigate(Routes.QUICK) },
                )
            }
            composable(Routes.PROPHET_FOOD, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                ProphetFoodDetailScreen(id = entry.arguments?.getString("id").orEmpty(), onBack = { nav.popBackStack() })
            }
            composable(Routes.QUICK) {
                QuickBenefitsScreen(onBack = { nav.popBackStack() }, onOpen = { nav.navigate(Routes.prophetFood(it)) })
            }
            composable(Routes.SEASONAL) { SeasonalScreen(onMenu = openDrawer) }
            composable(Routes.TIPS) { TipsScreen(onMenu = openDrawer, onOpen = { nav.navigate(Routes.tip(it)) }) }
            composable(Routes.TIP, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                TipDetailScreen(id = entry.arguments?.getString("id").orEmpty(), onBack = { nav.popBackStack() })
            }
            composable(Routes.CERT) { CertificationScreen(app = app, onMenu = openDrawer) }
            composable(Routes.PREFS) {
                PreferencesScreen(app = app, onMenu = openDrawer, onOpenAdditive = { nav.navigate(Routes.additive(it)) })
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(app = app, onMenu = openDrawer, onLanguageChanged = onLanguageChanged)
            }
            composable(Routes.GUIDE) { GuideScreen(onMenu = openDrawer, onTutorial = { nav.navigate(Routes.tutorial(it)) }) }
            composable(Routes.TUTORIAL, arguments = listOf(navArgument("kind") { type = NavType.StringType })) { entry ->
                TutorialScreen(kind = entry.arguments?.getString("kind").orEmpty(), onClose = { nav.popBackStack() })
            }
            composable(Routes.SOURCES) { SourcesScreen(onMenu = openDrawer) }
            composable(Routes.PRIVACY) { PrivacyScreen(onBack = { nav.popBackStack() }) }
        }
        if (showRemoveAds) {
            RemoveAdsDialog(prefs = app.prefs, onDismiss = { showRemoveAds = false })
        }
        }
    }
    }
}

private fun NavHostController.navigateTopLevel(route: String) {
    navigate(route) {
        popUpTo(Routes.HOME) { saveState = route != Routes.HOME }
        launchSingleTop = true
        restoreState = true
    }
}

private fun NavHostController.openHistoryItem(id: Long, barcode: String?, scanType: String) {
    if (scanType == "BARCODE" && !barcode.isNullOrBlank()) navigate(Routes.product(barcode, record = false))
    else navigate(Routes.ingredientsFromHistory(id))
}

private sealed interface DrawerTarget {
    data class Screen(val route: String) : DrawerTarget
    data object RemoveAds : DrawerTarget
    data object Suggest : DrawerTarget
    data object Rate : DrawerTarget
    data object Share : DrawerTarget
}

@Composable
private fun AppDrawer(current: String?, adRemainingSec: Long, onSelect: (DrawerTarget) -> Unit) {
    val context = LocalContext.current
    ModalDrawerSheet(
        // Narrower drawer matching the reference screenshot so the current screen stays visible on the right.
        modifier = Modifier.fillMaxWidth(DRAWER_WIDTH_FRACTION).widthIn(max = DRAWER_MAX_WIDTH),
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        windowInsets = androidx.compose.foundation.layout.WindowInsets(0),
    ) {
        Column(
            Modifier.fillMaxWidth().background(BrandGreen).statusBarsPadding().padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            AppLogo(size = 56.dp)
            Spacer(Modifier.height(10.dp))
            Text(stringResource(R.string.app_name), color = Color.White, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(stringResource(R.string.version_format, appVersion(context)), color = Color.White.copy(alpha = 0.92f), fontSize = 12.sp)
        }
        LazyColumn(contentPadding = PaddingValues(top = 4.dp, bottom = 20.dp), modifier = Modifier.navigationBarsPadding()) {
            item { DrawerEntry(Icons.Default.Home, R.string.nav_home, current == Routes.HOME) { onSelect(DrawerTarget.Screen(Routes.HOME)) } }
            item { DrawerEntry(Icons.AutoMirrored.Filled.List, R.string.nav_additives, current == Routes.ADDITIVES) { onSelect(DrawerTarget.Screen(Routes.ADDITIVES)) } }
            item { DrawerEntry(Icons.Default.History, R.string.nav_history, current == Routes.HISTORY) { onSelect(DrawerTarget.Screen(Routes.HISTORY)) } }
            item { DrawerEntry(Icons.Default.ReportProblem, R.string.nav_report, false) { onSelect(DrawerTarget.Screen(Routes.report())) } }
            item { DrawerSection(R.string.nav_section_health) }
            item { DrawerEntry(Icons.Default.CalendarMonth, R.string.nav_tracker, current == Routes.TRACKER) { onSelect(DrawerTarget.Screen(Routes.TRACKER)) } }
            item { DrawerEmojiEntry("🌴", R.string.nav_prophet, current == Routes.PROPHET) { onSelect(DrawerTarget.Screen(Routes.PROPHET)) } }
            item { DrawerEmojiEntry("🍎", R.string.nav_seasonal, current == Routes.SEASONAL) { onSelect(DrawerTarget.Screen(Routes.SEASONAL)) } }
            item { DrawerEntry(Icons.Default.NotificationsActive, R.string.nav_tips, current == Routes.TIPS) { onSelect(DrawerTarget.Screen(Routes.TIPS)) } }
            item { DrawerEntry(Icons.Default.VerifiedUser, R.string.nav_cert, current == Routes.CERT) { onSelect(DrawerTarget.Screen(Routes.CERT)) } }
            item { DrawerSection(R.string.nav_section_personal) }
            item { DrawerEntry(Icons.Default.Tune, R.string.nav_preferences, current == Routes.PREFS) { onSelect(DrawerTarget.Screen(Routes.PREFS)) } }
            item { DrawerEntry(Icons.Default.Settings, R.string.nav_settings, current == Routes.SETTINGS) { onSelect(DrawerTarget.Screen(Routes.SETTINGS)) } }
            item { DrawerSection(R.string.nav_section_premium) }
            item {
                DrawerEntry(
                    Icons.Default.WorkspacePremium,
                    R.string.nav_remove_ads,
                    false,
                    badgeText = if (adRemainingSec > 0L) formatCountdown(adRemainingSec) else null,
                ) { onSelect(DrawerTarget.RemoveAds) }
            }
            item { DrawerSection(R.string.nav_section_help) }
            item { DrawerEntry(Icons.AutoMirrored.Filled.Help, R.string.nav_guide, current == Routes.GUIDE) { onSelect(DrawerTarget.Screen(Routes.GUIDE)) } }
            item { DrawerEntry(Icons.Default.LocalLibrary, R.string.nav_sources, current == Routes.SOURCES) { onSelect(DrawerTarget.Screen(Routes.SOURCES)) } }
            item { DrawerEntry(Icons.Default.Policy, R.string.nav_privacy, false) { onSelect(DrawerTarget.Screen(Routes.PRIVACY)) } }
            item { DrawerSection(R.string.nav_section_community) }
            item { DrawerEntry(Icons.Default.Email, R.string.nav_suggest, false) { onSelect(DrawerTarget.Suggest) } }
            item { DrawerEntry(Icons.Default.StarRate, R.string.nav_rate, false) { onSelect(DrawerTarget.Rate) } }
            item { DrawerEntry(Icons.Default.Share, R.string.nav_share, false) { onSelect(DrawerTarget.Share) } }
        }
    }
}

@Composable
private fun DrawerSection(label: Int) {
    HorizontalDivider(Modifier.padding(top = 4.dp), thickness = 0.8.dp, color = MaterialTheme.colorScheme.outlineVariant)
    Text(
        stringResource(label),
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 4.dp),
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun DrawerRow(label: Int, selected: Boolean, onClick: () -> Unit, badgeText: String? = null, leading: @Composable () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(if (selected) BrandGreen.copy(alpha = 0.11f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        Spacer(Modifier.width(18.dp))
        Text(
            stringResource(label),
            fontSize = 13.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) BrandGreen else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (!badgeText.isNullOrBlank()) {
            Spacer(Modifier.width(6.dp))
            Box(
                Modifier
                    .background(BrandGreen.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp),
            ) {
                Text(badgeText, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandGreen)
            }
        }
    }
}

@Composable
private fun DrawerEntry(icon: ImageVector, label: Int, selected: Boolean, badgeText: String? = null, onClick: () -> Unit) {
    DrawerRow(label, selected, onClick, badgeText = badgeText) {
        Icon(icon, contentDescription = null, tint = if (selected) BrandGreen else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f), modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun DrawerEmojiEntry(emoji: String, label: Int, selected: Boolean, onClick: () -> Unit) {
    DrawerRow(label, selected, onClick) {
        Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) { Text(emoji, fontSize = 15.sp) }
    }
}

/** The app's own logo: "حلال / HALAL" and scanner-food emblem on a green disc, shared across all screens. */
@Composable
fun AppLogo(size: Dp, modifier: Modifier = Modifier) {
    val disc = size * 0.935f
    val density = LocalDensity.current
    val halalSp = with(density) { (disc * 0.25f).toSp() }
    val latinSp = with(density) { (disc * 0.125f).toSp() }
    val latinTracking = with(density) { (disc * 0.01f).toSp() }
    val noPadStyle = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
    val rimWidth = (size * 0.01f).coerceIn(1.dp, 2.dp)

    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(BrandGreen.copy(alpha = 0.22f)),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(disc)
                .clip(CircleShape)
                .background(BrandGreen)
                .border(rimWidth, Color.White.copy(alpha = 0.34f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(top = disc * 0.09f, bottom = disc * 0.09f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "حلال",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = halalSp,
                        lineHeight = halalSp * 1.02f,
                        style = noPadStyle,
                    )
                    Text(
                        "HALAL",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = latinSp,
                        lineHeight = latinSp * 1.02f,
                        letterSpacing = latinTracking,
                        style = noPadStyle,
                    )
                }
                AppLogoEmblem(Modifier.size(width = disc * 0.42f, height = disc * 0.28f))
            }
        }
    }
}

@Composable
private fun AppLogoEmblem(modifier: Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val outline = Color(0xFF28373E)
        val stroke = Stroke(width = (w * 0.032f).coerceAtLeast(1f), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val bracketStroke = Stroke(width = (w * 0.05f).coerceAtLeast(1.3f), cap = StrokeCap.Round, join = StrokeJoin.Round)

        val cornerLen = minOf(w, h) * 0.20f
        val padX = w * 0.06f
        val padY = h * 0.06f
        val brackets = listOf(
            listOf(Offset(padX, padY + cornerLen), Offset(padX, padY), Offset(padX + cornerLen, padY)),
            listOf(Offset(w - padX - cornerLen, padY), Offset(w - padX, padY), Offset(w - padX, padY + cornerLen)),
            listOf(Offset(padX, h - padY - cornerLen), Offset(padX, h - padY), Offset(padX + cornerLen, h - padY)),
            listOf(Offset(w - padX - cornerLen, h - padY), Offset(w - padX, h - padY), Offset(w - padX, h - padY - cornerLen)),
        )
        brackets.forEach { pts ->
            drawPath(Path().apply { moveTo(pts[0].x, pts[0].y); lineTo(pts[1].x, pts[1].y); lineTo(pts[2].x, pts[2].y) }, Color.White.copy(alpha = 0.92f), style = bracketStroke)
        }

        val cLeft = w * 0.25f
        val cW = w * 0.31f
        val cTop = h * 0.22f
        val cBot = h * 0.90f
        drawRoundRect(Color(0xFF4FB3E8), Offset(cLeft, cTop), Size(cW, cBot - cTop), CornerRadius(w * 0.04f))
        drawRoundRect(outline, Offset(cLeft, cTop), Size(cW, cBot - cTop), CornerRadius(w * 0.04f), style = stroke)
        drawRoundRect(Color(0xFF2E5D88), Offset(cLeft + cW * 0.22f, h * 0.10f), Size(cW * 0.56f, h * 0.13f), CornerRadius(w * 0.02f))
        drawRoundRect(outline, Offset(cLeft + cW * 0.22f, h * 0.10f), Size(cW * 0.56f, h * 0.13f), CornerRadius(w * 0.02f), style = stroke)
        drawRect(Color.White.copy(alpha = 0.92f), Offset(cLeft + w * 0.015f, cTop + (cBot - cTop) * 0.26f), Size(cW - w * 0.03f, (cBot - cTop) * 0.44f))
        drawCircle(Color(0xFFF6C64F), radius = cW * 0.26f, center = Offset(cLeft + cW / 2f, cTop + (cBot - cTop) * 0.48f))

        val jLeft = w * 0.54f
        val jW = w * 0.24f
        val jTop = h * 0.46f
        val jBot = h * 0.90f
        drawRoundRect(Color(0xFFF0675B), Offset(jLeft, jTop), Size(jW, jBot - jTop), CornerRadius(w * 0.05f))
        drawRoundRect(outline, Offset(jLeft, jTop), Size(jW, jBot - jTop), CornerRadius(w * 0.05f), style = stroke)
        drawRoundRect(Color(0xFFF8F9F8), Offset(jLeft + jW * 0.14f, jTop - h * 0.09f), Size(jW * 0.72f, h * 0.10f), CornerRadius(w * 0.02f))
        drawRoundRect(outline, Offset(jLeft + jW * 0.14f, jTop - h * 0.09f), Size(jW * 0.72f, h * 0.10f), CornerRadius(w * 0.02f), style = stroke)
        drawRoundRect(Color(0xFFFFF5E6), Offset(jLeft + jW * 0.16f, jTop + (jBot - jTop) * 0.26f), Size(jW * 0.68f, (jBot - jTop) * 0.46f), CornerRadius(w * 0.02f))
        drawCircle(Color(0xFF2FA26C), radius = jW * 0.16f, center = Offset(jLeft + jW / 2f, jTop + (jBot - jTop) * 0.49f))

        drawSparkle(Offset(w * 0.19f, h * 0.24f), minOf(w, h) * 0.08f, Color(0xFFFFEA8A))
        drawSparkle(Offset(w * 0.80f, h * 0.26f), minOf(w, h) * 0.09f, Color(0xFFFFEA8A))
    }
}

private fun DrawScope.drawSparkle(center: Offset, r: Float, color: Color) {
    val inner = r * 0.28f
    val path = Path().apply {
        moveTo(center.x, center.y - r)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + r, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + r)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - r, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path, color)
}
