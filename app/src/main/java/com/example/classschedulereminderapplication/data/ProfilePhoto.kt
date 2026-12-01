package com.example.classschedulereminderapplication.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

/** Saves the chosen profile photo on the phone (small, upright, one file per change). */
object ProfilePhoto {
    private const val MAX_SIZE = 512

    /** Returns the saved file's path, or null if the picture could not be read. */
    fun save(context: Context, uri: Uri): String? {
        try {
            val resolver = context.contentResolver

            // 1. find the size first, so a huge photo doesn't fill the memory
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            var sample = 1
            while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_SIZE) sample *= 2

            // 2. load it
            val options = BitmapFactory.Options().apply { inSampleSize = sample }
            val loaded = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, options)
            } ?: return null

            // 3. turn it upright and make it at most 512 px
            val orientation = runCatching {
                resolver.openInputStream(uri)?.use {
                    ExifInterface(it).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
                    )
                }
            }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL

            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            }
            val scale = MAX_SIZE.toFloat() / maxOf(loaded.width, loaded.height)
            if (scale < 1f) matrix.postScale(scale, scale)
            val bitmap = Bitmap.createBitmap(loaded, 0, 0, loaded.width, loaded.height, matrix, true)

            // 4. save it under a new name (so the screens show the new picture) and delete the old one
            val file = File(context.filesDir, "profile_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it) }

            val old = AuthRepository.currentProfile().photoPath
            if (old.isNotBlank()) File(old).delete()

            AuthRepository.setPhotoPath(file.absolutePath)
            AppStorage.save(context)
            return file.absolutePath
        } catch (e: Exception) {
            return null
        }
    }

    /** Removes the photo, the first letter is shown again. */
    fun remove(context: Context) {
        val old = AuthRepository.currentProfile().photoPath
        if (old.isNotBlank()) File(old).delete()
        AuthRepository.setPhotoPath("")
        AppStorage.save(context)
    }
}