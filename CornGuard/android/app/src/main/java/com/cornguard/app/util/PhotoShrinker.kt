package com.cornguard.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Prepares an ID or document photo for upload: turns it upright (camera photos often store their rotation
 * in EXIF only), scales the long side down to [MAX_SIDE] px and saves it as a JPEG in the app's cache.
 * A 12 MP phone photo of a few MB becomes a few hundred KB that is still sharp enough to read text.
 */
class PhotoShrinker(context: Context) {
    private val appContext = context.applicationContext
    private val resolver = appContext.contentResolver
    private val dir = File(appContext.cacheDir, "verification_upload")

    /** Returns the path of the shrunk JPEG. Throws when the photo can't be read. */
    suspend fun shrink(uri: Uri): String = withContext(Dispatchers.IO) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        check(bounds.outWidth > 0 && bounds.outHeight > 0) { "A photo couldn't be read. Please add it again." }

        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_SIDE) sample *= 2
        val decoded = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: error("A photo couldn't be read. Please add it again.")

        val rotation = runCatching {
            resolver.openInputStream(uri)?.use { ExifInterface(it).rotationDegrees } ?: 0
        }.getOrDefault(0)
        val longSide = maxOf(decoded.width, decoded.height)
        val scale = if (longSide > MAX_SIDE) MAX_SIDE.toFloat() / longSide else 1f
        val matrix = Matrix().apply {
            if (scale != 1f) postScale(scale, scale)
            if (rotation != 0) postRotate(rotation.toFloat())
        }
        val upright = if (matrix.isIdentity) decoded
        else Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)

        dir.mkdirs()
        val out = File(dir, "photo_${System.nanoTime()}.jpg")
        FileOutputStream(out).use { upright.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it) }
        if (upright !== decoded) upright.recycle()
        decoded.recycle()
        out.absolutePath
    }

    fun discard(path: String) {
        runCatching { File(path).delete() }
    }

    private companion object {
        const val MAX_SIDE = 1600
        const val JPEG_QUALITY = 85
    }
}
