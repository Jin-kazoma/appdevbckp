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

/** The text of one photo or PDF page: as plain text, and as words with their positions. */
class ScanPage(val text: String, val words: List<ScanWord>)

/** Reads all the text from a photo or a PDF (on the phone, no internet needed). */
object ScheduleReader {

    /**
     * Reads the file and finds the classes in it.
     * Tables such as a registration form (COR) are read by position first,
     * everything else is read by the line-by-line parser.
     */
    suspend fun readAndParse(context: Context, uri: Uri): List<FoundClass> = withContext(Dispatchers.IO) {
        val pages = readPages(context, uri)
        val fromTables = pages.flatMap { CorParser.parse(it.words) }
            .distinctBy { Triple(it.name.lowercase(), it.day, it.start to it.end) }
        if (fromTables.isNotEmpty()) {
            fromTables
        } else {
            ScheduleParser.parse(pages.joinToString("\n") { it.text })
        }
    }

    suspend fun readText(context: Context, uri: Uri): String = withContext(Dispatchers.IO) {
        readPages(context, uri).joinToString("\n") { it.text }
    }

    private suspend fun readPages(context: Context, uri: Uri): List<ScanPage> {
        val type = context.contentResolver.getType(uri).orEmpty()
        return if (type == "application/pdf") {
            readPdf(context, uri)
        } else {
            listOf(scan(InputImage.fromFilePath(context, uri)))
        }
    }

    private suspend fun scan(image: InputImage): ScanPage =
        suspendCancellableCoroutine { continuation ->
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            recognizer.process(image)
                .addOnSuccessListener { result ->
                    val words = ArrayList<ScanWord>()
                    for (block in result.textBlocks) {
                        for (line in block.lines) {
                            for (element in line.elements) {
                                val box = element.boundingBox ?: continue
                                words.add(
                                    ScanWord(
                                        text = element.text,
                                        left = box.left.toFloat(),
                                        right = box.right.toFloat(),
                                        centerY = (box.top + box.bottom) / 2f,
                                        height = (box.bottom - box.top).toFloat()
                                    )
                                )
                            }
                        }
                    }
                    continuation.resume(ScanPage(result.text, words))
                }
                .addOnFailureListener { continuation.resumeWithException(it) }
                .addOnCompleteListener { recognizer.close() }
        }

    /** Turns the first 3 pages into pictures, then reads each one. */
    private suspend fun readPdf(context: Context, uri: Uri): List<ScanPage> {
        val descriptor = context.contentResolver.openFileDescriptor(uri, "r") ?: return emptyList()
        val pages = ArrayList<ScanPage>()
        try {
            val renderer = PdfRenderer(descriptor)
            try {
                val count = minOf(renderer.pageCount, 3)
                for (i in 0 until count) {
                    val page = renderer.openPage(i)
                    val scale = if (page.width * 3 <= 3200) 3 else 2
                    val bitmap = Bitmap.createBitmap(
                        page.width * scale, page.height * scale, Bitmap.Config.ARGB_8888
                    )
                    bitmap.eraseColor(Color.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    page.close()
                    pages.add(scan(InputImage.fromBitmap(bitmap, 0)))
                    bitmap.recycle()
                }
            } finally {
                renderer.close()
            }
        } finally {
            descriptor.close()
        }
        return pages
    }
}