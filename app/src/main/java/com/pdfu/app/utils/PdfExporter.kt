package com.pdfu.app.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.toArgb
import com.pdfu.app.domain.model.AnnotationItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object PdfExporter {

    /**
     * Re-renders the entire original PDF and overlays annotations directly
     * before saving it out as a brand-new PDF file.
     */
    suspend fun exportFlattenedPdf(
        context: Context,
        originalPdfUri: Uri,
        annotations: Map<Int, List<AnnotationItem>>,
        outputUri: Uri
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            // 1. Open Original PDF
            val originalFile = File(context.cacheDir, "temp_export_source.pdf")
            context.contentResolver.openInputStream(originalPdfUri)?.use { input ->
                originalFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            
            val pfd = ParcelFileDescriptor.open(originalFile, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(pfd)
            
            // 2. Create New blank Document
            val newDocument = PdfDocument()

            // 3. Iterate pages, render base, draw overlay, add to new document
            for (i in 0 until renderer.pageCount) {
                val page = renderer.openPage(i)
                
                // Use standard A4 or the original PDF's dimensions
                val pageWidth = page.width
                val pageHeight = page.height
                
                // Assuming standard screen density scaling ~2.0 to match the Compose UI Canvas 
                // Alternatively, this could be calculated dynamically based on Box size.
                val scaleFactor = 1.0f 
                
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, i + 1).create()
                val newPage = newDocument.startPage(pageInfo)
                val canvas: Canvas = newPage.canvas
                
                // --- Draw Base PDF Layer ---
                val baseBitmap = Bitmap.createBitmap(pageWidth, pageHeight, Bitmap.Config.ARGB_8888)
                baseBitmap.eraseColor(android.graphics.Color.WHITE)
                page.render(baseBitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                canvas.drawBitmap(baseBitmap, 0f, 0f, null)
                baseBitmap.recycle()
                page.close()
                // ---------------------------

                // --- Draw User Annotations ---
                annotations[i]?.forEach { item ->
                    when (item) {
                        is AnnotationItem.PathItem -> {
                            val paint = android.graphics.Paint().apply {
                                color = item.color.toArgb()
                                strokeWidth = item.strokeWidth * scaleFactor
                                style = android.graphics.Paint.Style.STROKE
                                strokeCap = android.graphics.Paint.Cap.ROUND
                                strokeJoin = android.graphics.Paint.Join.ROUND
                                if (item.isHighlight) alpha = 100 // ~0.4 alpha
                            }
                            val androidPath = item.path.asAndroidPath()
                            val matrix = android.graphics.Matrix()
                            matrix.setScale(scaleFactor, scaleFactor)
                            androidPath.transform(matrix)
                            canvas.drawPath(androidPath, paint)
                        }
                        is AnnotationItem.TextItem -> {
                            val paint = android.graphics.Paint().apply {
                                color = item.color.toArgb()
                                textSize = item.fontSize * scaleFactor
                                isFakeBoldText = true
                            }
                            canvas.drawText(
                                item.text, 
                                item.offset.x * scaleFactor, 
                                (item.offset.y + item.fontSize) * scaleFactor, 
                                paint
                            )
                        }
                    }
                }
                // -----------------------------

                newDocument.finishPage(newPage)
            }

            // 4. Write new document to output Uri
            context.contentResolver.openOutputStream(outputUri)?.use { outStream ->
                newDocument.writeTo(outStream)
            }
            
            newDocument.close()
            renderer.close()
            pfd.close()
            originalFile.delete()
            
            return@withContext true
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext false
        }
    }
}
