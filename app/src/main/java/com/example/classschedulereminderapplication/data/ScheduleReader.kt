package com.example.classschedulereminderapplication.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Reads all the text from a photo or a PDF (on the phone, no internet needed). */
object ScheduleReader {

    suspend fun readText(context: Context, uri: Uri): String = withContext(Dispatchers.IO) {
        val type = context.contentResolver.getType(uri).orEmpty()
        if (type == "application/pdf") {
            readPdf(context, uri)
        } else {
            recognize(InputImage.fromFilePath(context, uri))
        }
    }

    private suspend fun recognize(image: InputImage): String =
        suspendCancellableCoroutine { continuation ->
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            recognizer.process(image)
                .addOnSuccessListener { continuation.resume(it.text) }
                .addOnFailureListener { continuation.resumeWithException(it) }
                .addOnCompleteListener { recognizer.close() }
        }

    /** Turns the first 3 pages into pictures, then reads each one. */
    private suspend fun readPdf(context: Context, uri: Uri): String {
        val descriptor = context.contentResolver.openFileDescriptor(uri, "r") ?: return ""
        val text = StringBuilder()
        try {
            val renderer = PdfRenderer(descriptor)
            try {
                val pages = minOf(renderer.pageCount, 3)
                for (i in 0 until pages) {
                    val page = renderer.openPage(i)
                    val bitmap = Bitmap.createBitmap(
                        page.width * 2, page.height * 2, Bitmap.Config.ARGB_8888
                    )
                    bitmap.eraseColor(Color.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    page.close()
                    text.append(recognize(InputImage.fromBitmap(bitmap, 0))).append('\n')
                    bitmap.recycle()
                }
            } finally {
                renderer.close()
            }
        } finally {
            descriptor.close()
        }
        return text.toString()
    }
}