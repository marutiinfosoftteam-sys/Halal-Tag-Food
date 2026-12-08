package com.marutiinfosoft.halalfoodchecker.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import com.google.android.gms.common.moduleinstall.ModuleInstall
import com.google.android.gms.common.moduleinstall.ModuleInstallRequest
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** ML Kit entry points (models are provided by Google Play services). */
object Vision {

    val barcodeScanner: BarcodeScanner by lazy {
        BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(
                    Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8, Barcode.FORMAT_UPC_A,
                    Barcode.FORMAT_UPC_E, Barcode.FORMAT_CODE_128, Barcode.FORMAT_ITF,
                )
                .build()
        )
    }

    val textRecognizer: TextRecognizer by lazy { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    private val chineseRecognizer: TextRecognizer by lazy {
        TextRecognition.getClient(com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions.Builder().build())
    }
    private val japaneseRecognizer: TextRecognizer by lazy {
        TextRecognition.getClient(com.google.mlkit.vision.text.japanese.JapaneseTextRecognizerOptions.Builder().build())
    }
    private val devanagariRecognizer: TextRecognizer by lazy {
        TextRecognition.getClient(com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions.Builder().build())
    }

    /**
     * Recognizer for the app language: Chinese, Japanese and Devanagari (Hindi) labels need their own
     * models (they also read Latin text); every other language uses the Latin model.
     */
    private fun recognizerFor(language: String): TextRecognizer? = when (language) {
        "zh" -> chineseRecognizer
        "ja" -> japaneseRecognizer
        "hi" -> devanagariRecognizer
        else -> null
    }

    /** Asks Play services to download the scanner models now so the first scan is instant. */
    fun preload(context: Context, language: String = "en") {
        runCatching {
            val request = ModuleInstallRequest.newBuilder().addApi(barcodeScanner).addApi(textRecognizer)
            recognizerFor(language)?.let { request.addApi(it) }
            ModuleInstall.getClient(context).installModules(request.build())
        }
    }

    /**
     * Returns the product code (GTIN) of a detected barcode, or null when the read is not a valid
     * product code. The check digit is verified so a partial or blurred read is never looked up.
     */
    fun productCode(barcode: Barcode): String? {
        val digits = barcode.rawValue?.filter { it.isDigit() } ?: return null
        val code = when (barcode.format) {
            // UPC-E is a compressed UPC-A; product databases store the full 12-digit form.
            Barcode.FORMAT_UPC_E -> com.marutiinfosoft.halalfoodchecker.data.Barcodes.upcEToUpcA(digits) ?: return null
            // GS1-128 carries the GTIN after application identifier (01).
            Barcode.FORMAT_CODE_128 -> if (digits.length >= 16 && digits.startsWith("01")) digits.substring(2, 16) else digits
            else -> digits
        }
        return code.takeIf { com.marutiinfosoft.halalfoodchecker.data.Barcodes.hasValidCheckDigit(it) }
    }

    suspend fun barcodeFromImage(context: Context, uri: Uri): String? {
        val bitmap = loadBitmap(context, uri) ?: return null
        val codes = barcodeScanner.process(InputImage.fromBitmap(bitmap, 0)).await()
        return codes.firstNotNullOfOrNull { productCode(it) }
    }

    suspend fun textFromImage(context: Context, uri: Uri, language: String = "en"): String {
        val bitmap = loadBitmap(context, uri) ?: throw IllegalArgumentException("Unreadable image")
        val image = InputImage.fromBitmap(bitmap, 0)
        val scriptRecognizer = recognizerFor(language)
        val result = if (scriptRecognizer != null) {
            // Model still downloading or unavailable: read the Latin text (E-numbers, Latin words) instead.
            runCatching { scriptRecognizer.process(image).await() }.getOrNull() ?: textRecognizer.process(image).await()
        } else {
            textRecognizer.process(image).await()
        }
        return result.textBlocks.joinToString("\n") { it.text }.trim()
    }

    /** Decodes an image at a size suitable for ML Kit (max 2048 px) and applies the EXIF rotation. */
    private suspend fun loadBitmap(context: Context, uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= 1600 || bounds.outHeight / (sample * 2) >= 1600) sample *= 2
            val decoded = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
            } ?: return@runCatching null
            val rotation = resolver.openInputStream(uri)?.use {
                when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
            if (rotation == 0f) decoded
            else Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, Matrix().apply { postRotate(rotation) }, true)
        }.getOrNull()
    }
}
