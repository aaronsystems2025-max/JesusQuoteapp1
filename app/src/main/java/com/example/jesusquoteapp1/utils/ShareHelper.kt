package com.example.jesusquoteapp1.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.jesusquoteapp1.data.model.Verse
import java.io.File
import java.io.FileOutputStream

object ShareHelper {

    fun shareVerseText(context: Context, verse: Verse, language: String = "en") {
        val shareText = """
            "${verse.getDisplayText(language)}"
            
            — ${verse.reference}
            
            Shared with 🙏 via Daily Bible Verse
        """.trimIndent()

        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
        }

        context.startActivity(
            Intent.createChooser(sendIntent, "Share this verse")
        )
    }

    fun shareVerseAsImage(context: Context, verse: Verse, language: String = "en") {
        val bitmap = createVerseImage(context, verse, language)
        val file = File(context.cacheDir, "verse_${System.currentTimeMillis()}.png")

        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )

        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_STREAM, uri)
            type = "image/png"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(
            Intent.createChooser(shareIntent, "Share verse as image")
        )
    }

    private fun createVerseImage(context: Context, verse: Verse, language: String): Bitmap {
        val width = 1080
        val height = 1080
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Background
        canvas.drawColor(android.graphics.Color.parseColor("#FDF5E6"))

        // Text paints
        val versePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#5D4037")
            textSize = 48f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }

        val referencePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#6A4E8C")
            textSize = 36f
            textAlign = Paint.Align.CENTER
        }

        // Draw verse
        val words = verse.getDisplayText(language).split(" ")
        val lines = mutableListOf<String>()
        var currentLine = ""

        words.forEach { word ->
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (versePaint.measureText(testLine) < width - 200f) {
                currentLine = testLine
            } else {
                lines.add(currentLine)
                currentLine = word
            }
        }
        if (currentLine.isNotEmpty()) lines.add(currentLine)

        var y = height / 3f
        lines.forEach { line ->
            canvas.drawText(line, width / 2f, y, versePaint)
            y += 70f
        }

        // Draw reference
        y += 40f
        canvas.drawText("— ${verse.reference}", width / 2f, y, referencePaint)

        return bitmap
    }
}