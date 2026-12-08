package com.marutiinfosoft.halalfoodchecker.core

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Applies the language chosen in the app (or the device language when none is chosen). */
object LocaleHelper {
    /** App languages, in the order shown on the onboarding and Settings language lists. */
    val supported = listOf(
        "es" to "En Español",
        "en" to "In English",
        "fr" to "En Français",
        "ar" to "بالعربية",
        "de" to "Auf Deutsch",
        "it" to "In Italiano",
        "tr" to "Türkçe",
        "ru" to "По-русски",
        "ja" to "日本語で",
        "zh" to "中文",
        "hi" to "हिन्दी में",
        "pt" to "Em Português",
        "nl" to "In het Nederlands",
        "bn" to "বাংলায়",
        "id" to "Dalam Bahasa Indonesia",
        "ur" to "اردو میں",
        "ms" to "Dalam Bahasa Melayu",
        "sw" to "Kwa Kiswahili",
        "sq" to "Në Shqip",
        "fa" to "به فارسی",
        "ha" to "Da Hausa",
    )

    /** Languages written right to left. */
    val rtl = setOf("ar", "ur", "fa")

    fun wrap(base: Context, tag: String): Context {
        if (tag.isBlank()) return base
        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        // Keep a consistent left-to-right structural layout across all 21 languages so RTL locales
        // do not mirror navigation drawers, back arrows, or chronological charts backwards.
        config.setLayoutDirection(Locale.ENGLISH)
        return base.createConfigurationContext(config)
    }

    /** The language currently in use, as one of the supported tags. */
    fun current(tag: String): String {
        if (tag.isNotBlank()) return tag
        // Android reports Indonesian as the legacy code "in".
        val device = Locale.getDefault().language.let { if (it == "in") "id" else it }
        return supported.firstOrNull { it.first == device }?.first ?: "en"
    }
}

/** FileProvider-backed files for camera captures and copied gallery images. */
object ImageFiles {
    private fun dir(context: Context) = File(context.cacheDir, "images").apply { mkdirs() }

    fun newCaptureUri(context: Context): Uri {
        val file = File(dir(context), "capture_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(context, "${context.packageName}.files", file)
    }

    /** Copies any readable image Uri into our cache so it can be attached to an email. */
    suspend fun copyToCache(context: Context, source: Uri): Uri? = withContext(Dispatchers.IO) {
        if (source.scheme == ContentResolver.SCHEME_CONTENT && source.authority == "${context.packageName}.files") return@withContext source
        runCatching {
            val file = File(dir(context), "picked_${System.currentTimeMillis()}_${(0..9999).random()}.jpg")
            context.contentResolver.openInputStream(source)?.use { input ->
                file.outputStream().use { input.copyTo(it) }
            } ?: return@runCatching null
            FileProvider.getUriForFile(context, "${context.packageName}.files", file)
        }.getOrNull()
    }

    /** Removes cached images older than a day so the cache does not grow. */
    fun cleanup(context: Context) {
        val limit = System.currentTimeMillis() - 24L * 60 * 60 * 1000
        dir(context).listFiles()?.filter { it.lastModified() < limit }?.forEach { it.delete() }
    }
}

object Intents {
    fun openUrl(context: Context, url: String) {
        start(context, Intent(Intent.ACTION_VIEW, url.toUri()))
    }

    fun webSearch(context: Context, query: String) {
        openUrl(context, "https://www.google.com/search?q=" + Uri.encode(query))
    }

    fun email(context: Context, subject: String, body: String = "") {
        val intent = Intent(Intent.ACTION_SENDTO, "mailto:".toUri()).apply {
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        start(context, intent)
    }

    fun emailWithAttachments(context: Context, chooserTitle: String, subject: String, body: String, attachments: List<Uri>) {
        val intent = if (attachments.isEmpty()) {
            Intent(Intent.ACTION_SEND).apply { type = "message/rfc822" }
        } else {
            Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = "image/jpeg"
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(attachments))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }.apply {
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        start(context, Intent.createChooser(intent, chooserTitle))
    }

    fun share(context: Context, chooserTitle: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        start(context, Intent.createChooser(intent, chooserTitle))
    }

    fun playStoreUrl(context: Context) = "https://play.google.com/store/apps/details?id=${context.packageName}"

    fun rateApp(context: Context) {
        val market = Intent(Intent.ACTION_VIEW, "market://details?id=${context.packageName}".toUri())
        try {
            context.startActivity(market.addFlagsIfNeeded(context))
        } catch (e: ActivityNotFoundException) {
            openUrl(context, playStoreUrl(context))
        }
    }

    fun appSettings(context: Context) {
        start(context, Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri()))
    }

    fun notificationSettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri())
        }
        start(context, intent)
    }

    private fun Intent.addFlagsIfNeeded(context: Context) = apply {
        if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    private fun start(context: Context, intent: Intent) {
        try {
            context.startActivity(intent.addFlagsIfNeeded(context))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, com.marutiinfosoft.halalfoodchecker.R.string.no_app_found, Toast.LENGTH_SHORT).show()
        } catch (e: SecurityException) {
            Toast.makeText(context, com.marutiinfosoft.halalfoodchecker.R.string.no_app_found, Toast.LENGTH_SHORT).show()
        }
    }
}

/** Awaits a Play services Task without pulling in an extra coroutines library. */
suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { cont.resume(it) }
    addOnFailureListener { cont.resumeWithException(it) }
    addOnCanceledListener { cont.cancel() }
}

fun appVersion(context: Context): String = runCatching {
    @Suppress("DEPRECATION")
    context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
}.getOrDefault("")
