package com.marutiinfosoft.halalfoodchecker

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marutiinfosoft.halalfoodchecker.core.ImageFiles
import com.marutiinfosoft.halalfoodchecker.core.LocaleHelper
import com.marutiinfosoft.halalfoodchecker.core.TipNotifications
import com.marutiinfosoft.halalfoodchecker.core.Vision
import com.marutiinfosoft.halalfoodchecker.ui.AppRoot
import com.marutiinfosoft.halalfoodchecker.ui.theme.HalalTheme

class MainActivity : ComponentActivity() {

    /** Tip to open when the activity was started from a notification. */
    private var pendingTipId by mutableStateOf<String?>(null)

    override fun attachBaseContext(newBase: Context) {
        val tag = newBase.getSharedPreferences("settings", MODE_PRIVATE).getString("language", "") ?: ""
        com.marutiinfosoft.halalfoodchecker.data.content.ContentLocalizer.setLanguage(LocaleHelper.current(tag))
        super.attachBaseContext(LocaleHelper.wrap(newBase, tag))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as HalalApp
        if (savedInstanceState == null) {
            pendingTipId = intent?.getStringExtra(TipNotifications.EXTRA_TIP_ID)
            Vision.preload(this, LocaleHelper.current(app.prefs.language))
            ImageFiles.cleanup(this)
        }
        setContent {
            val theme by app.prefs.theme.collectAsStateWithLifecycle()
            HalalTheme(theme) {
                AppRoot(
                    app = app,
                    pendingTipId = pendingTipId,
                    onTipConsumed = { pendingTipId = null },
                    onLanguageChanged = { tag ->
                        app.prefs.setLanguage(tag)
                        com.marutiinfosoft.halalfoodchecker.data.content.ContentLocalizer.setLanguage(LocaleHelper.current(tag))
                        // Rename the notification channel in the new language too.
                        TipNotifications.createChannel(LocaleHelper.wrap(app, tag))
                        recreate()
                    },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.getStringExtra(TipNotifications.EXTRA_TIP_ID)?.let { pendingTipId = it }
    }
}
