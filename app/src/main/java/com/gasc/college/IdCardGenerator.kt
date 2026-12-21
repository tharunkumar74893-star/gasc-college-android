package com.gasc.college

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.util.Locale

data class RenderedIdCards(
    val front: Bitmap,
    val back: Bitmap
)

object IdCardGenerator {

    // உங்கள் template-க்கு ஏற்ப நுண்ணிய இடம் மாற்ற வேண்டுமென்றால் இந்த விகிதங்களை மட்டும் மாற்றலாம்
    private const val FRONT_NAME_Y = 0.678f
    private const val FRONT_DEGREE_X = 0.335f
    private const val FRONT_DEGREE_Y = 0.735f
    private const val FRONT_REG_X = 0.335f
    private const val FRONT_REG_Y = 0.790f
    private const val FRONT_TEXT_MAX_RIGHT = 0.945f

    private const val BACK_BLOOD_X = 0.215f
    private const val BACK_BLOOD_Y = 0.123f
    private const val BACK_DOB_X = 0.325f
    private const val BACK_DOB_Y = 0.193f
    private const val BACK_ADDR_LEFT = 0.085f
    private const val BACK_ADDR_TOP = 0.325f
    private const val BACK_ADDR_RIGHT = 0.915f
    private const val BACK_ADDR_MAX_HEIGHT = 0.092f
    private const val BACK_CELL_X = 0.265f
    private const val BACK_CELL_Y = 0.812f

    private val ColorNavy = Color.parseColor("#172B3A")
    private val ColorGreen = Color.parseColor("#006B3F")
    private val ColorBloodRed = Color.parseColor("#B91C1C")
    private val ColorMagenta = Color.parseColor("#C21870")

    fun render(
        context: Context,
        profile: Profile,
        studentPhoto: Bitmap?,
        customFrontTemplate: Bitmap? = null,
        customBackTemplate: Bitmap? = null,
        batchLabelOverride: String = ""
    ): RenderedIdCards {
        val frontBase = customFrontTemplate?.copy(Bitmap.Config.ARGB_8888, true)
            ?: decodeMutableDrawable(context, R.drawable.id_card_front)
        val backBase = customBackTemplate?.copy(Bitmap.Config.ARGB_8888, true)
            ?: decodeMutableDrawable(context, R.drawable.id_card_back)

        drawFront(frontBase, profile, studentPhoto, batchLabelOverride.trim())
        drawBack(backBase, profile)

        return RenderedIdCards(front = frontBase, back = backBase)
    }

    private fun drawFront(
        card: Bitmap,
        profile: Profile,
        studentPhoto: Bitmap?,
        batchLabelOverride: String
    ) {
        val w = card.width.toFloat()
        val h = card.height.toFloat()
        val canvas = Canvas(card)

        // 1. ஆரஞ்சு/தங்கப் பெட்டியைத் தானாகக் கண்டறிந்து உள்ளே புகைப்படத்தை அமைக்கும்
        val photoRect = detectPhotoBox(card)
        if (studentPhoto != null) {
            drawCenterCrop(canvas, studentPhoto, photoRect)
        } else {
            val phBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#EAF5EE") }
            canvas.drawRect(photoRect, phBg)
            val phText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = ColorGreen
                textAlign = Paint.Align.CENTER
                textSize = photoRect.width() * 0.14f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText(
                "PHOTO",
                photoRect.centerX(),
                photoRect.centerY() + phText.textSize * 0.35f,
                phText
            )
        }

        // 2. புகைப்படத்திற்குக் கீழே வெள்ளை இடத்தில் மாணவர் பெயர்
        val studentName = profile.name.ifBlank { profile.email }.uppercase(Locale.US)
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ColorNavy
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        drawSingleLineFit(
            canvas = canvas,
            text = studentName,
            x = w * 0.50f,
            y = h * FRONT_NAME_Y,
            maxWidth = w * 0.88f,
            startSize = w * 0.056f,
            minSize = w * 0.032f,
            paint = namePaint
        )

        // 3. Degree : அருகே Degree & Department
        val degreeDisplay = formatDegree(profile.degree, profile.department)
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ColorNavy
            textAlign = Paint.Align.LEFT
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val maxValWidth = w * (FRONT_TEXT_MAX_RIGHT - FRONT_DEGREE_X)
        drawSingleLineFit(
            canvas = canvas,
            text = degreeDisplay.ifBlank { "-" },
            x = w * FRONT_DEGREE_X,
            y = h * FRONT_DEGREE_Y,
            maxWidth = maxValWidth,
            startSize = w * 0.044f,
            minSize = w * 0.024f,
            paint = valuePaint
        )

        // 4. Reg No : அருகே University Register Number
        val regText = profile.universityRegNo.ifBlank { profile.rollNumber.ifBlank { "-" } }
        drawSingleLineFit(
            canvas = canvas,
            text = regText,
            x = w * FRONT_REG_X,
            y = h * FRONT_REG_Y,
            maxWidth = maxValWidth,
            startSize = w * 0.044f,
            minSize = w * 0.026f,
            paint = valuePaint
        )

        // 5. Admin தனி Batch Year மாற்றினால் மட்டுமே கீழ் பிங்க் பட்டையை அப்டேட் செய்யும்
        if (batchLabelOverride.isNotBlank() && batchLabelOverride != "2026 - 2029") {
            val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#EC268F") }
            val barRect = RectF(w * 0.02f, h * 0.916f, w * 0.98f, h * 0.955f)
            canvas.drawRect(barRect, barPaint)
            val yrPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            drawSingleLineFit(
                canvas = canvas,
                text = batchLabelOverride,
                x = w * 0.50f,
                y = h * 0.946f,
                maxWidth = w * 0.70f,
                startSize = w * 0.052f,
                minSize = w * 0.032f,
                paint = yrPaint
            )
        }
    }

    private fun drawBack(card: Bitmap, profile: Profile) {
        val w = card.width.toFloat()
        val h = card.height.toFloat()
        val canvas = Canvas(card)

        // 1. Blood Group (ரத்தத் துளி அருகே)
        val bloodPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ColorBloodRed
            textAlign = Paint.Align.LEFT
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        drawSingleLineFit(
            canvas = canvas,
            text = profile.bloodGroup.ifBlank { "-" }.uppercase(Locale.US),
            x = w * BACK_BLOOD_X,
            y = h * BACK_BLOOD_Y,
            maxWidth = w * 0.55f,
            startSize = w * 0.068f,
            minSize = w * 0.040f,
            paint = bloodPaint
        )

        // 2. D.O.B :
        val infoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ColorNavy
            textAlign = Paint.Align.LEFT
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        drawSingleLineFit(
            canvas = canvas,
            text = profile.dob.ifBlank { "-" },
            x = w * BACK_DOB_X,
            y = h * BACK_DOB_Y,
            maxWidth = w * 0.60f,
            startSize = w * 0.052f,
            minSize = w * 0.032f,
            paint = infoPaint
        )

        // 3. Address (StaticLayout மூலம் பல வரிகளில் சுருக்கமாக)
        val addrText = profile.address.ifBlank { "-" }.trim()
        val addrWidth = (w * (BACK_ADDR_RIGHT - BACK_ADDR_LEFT)).toInt().coerceAtLeast(100)
        val maxHeight = h * BACK_ADDR_MAX_HEIGHT
        var addrSize = w * 0.042f
        val minAddrSize = w * 0.025f
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ColorNavy
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        var layout: StaticLayout
        while (true) {
            tp.textSize = addrSize
            layout = StaticLayout.Builder.obtain(addrText, 0, addrText.length, tp, addrWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(2f, 1.08f)
                .setMaxLines(4)
                .build()
            if (layout.height <= maxHeight || addrSize <= minAddrSize) break
            addrSize -= 1.5f
        }
        canvas.save()
        canvas.translate(w * BACK_ADDR_LEFT, h * BACK_ADDR_TOP)
        layout.draw(canvas)
        canvas.restore()

        // 4. Cell: Mobile Number
        val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ColorMagenta
            textAlign = Paint.Align.LEFT
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        drawSingleLineFit(
            canvas = canvas,
            text = profile.mobile.ifBlank { "-" },
            x = w * BACK_CELL_X,
            y = h * BACK_CELL_Y,
            maxWidth = w * 0.66f,
            startSize = w * 0.058f,
            minSize = w * 0.034f,
            paint = cellPaint
        )
    }

    private fun detectPhotoBox(base: Bitmap): RectF {
        val w = base.width
        val h = base.height
        val yStart = (h * 0.28f).toInt()
        val yEnd = (h * 0.68f).toInt()
        val xStart = (w * 0.14f).toInt()
        val xEnd = (w * 0.86f).toInt()

        val rowCounts = IntArray(h)
        val colCounts = IntArray(w)
        var total = 0

        for (y in yStart until yEnd step 2) {
            for (x in xStart until xEnd step 2) {
                val px = base.getPixel(x, y)
                val r = Color.red(px)
                val g = Color.green(px)
                val b = Color.blue(px)
                if (r >= 190 && g in 115..195 && b <= 75) {
                    rowCounts[y]++
                    colCounts[x]++
                    total++
                }
            }
        }

        val fallback = RectF(w * 0.312f, h * 0.352f, w * 0.728f, h * 0.630f)
        if (total < 120) return fallback

        var top = -1
        var bottom = -1
        for (y in yStart until yEnd step 2) {
            if (rowCounts[y] >= 25) {
                if (top == -1) top = y
                bottom = y
            }
        }
        var left = -1
        var right = -1
        for (x in xStart until xEnd step 2) {
            if (colCounts[x] >= 25) {
                if (left == -1) left = x
                right = x
            }
        }

        if (top == -1 || left == -1) return fallback
        val bw = right - left
        val bh = bottom - top
        if (bw < w * 0.25f || bw > w * 0.65f || bh < h * 0.15f || bh > h * 0.42f) {
            return fallback
        }

        val inset = w * 0.011f
        return RectF(left + inset, top + inset, right - inset, bottom - inset)
    }

    private fun drawCenterCrop(canvas: Canvas, src: Bitmap, dest: RectF) {
        val srcRatio = src.width.toFloat() / src.height.toFloat()
        val destRatio = dest.width() / dest.height()
        val srcRect = if (srcRatio > destRatio) {
            val cropW = (src.height * destRatio).toInt()
            val offsetX = (src.width - cropW) / 2
            Rect(offsetX, 0, offsetX + cropW, src.height)
        } else {
            val cropH = (src.width / destRatio).toInt()
            val offsetY = (src.height - cropH) / 2
            Rect(0, offsetY, src.width, offsetY + cropH)
        }
        canvas.drawBitmap(src, srcRect, dest, Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG))
    }

    private fun drawSingleLineFit(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        maxWidth: Float,
        startSize: Float,
        minSize: Float,
        paint: Paint
    ) {
        var size = startSize
        while (size > minSize) {
            paint.textSize = size
            if (paint.measureText(text) <= maxWidth) break
            size -= 1f
        }
        paint.textSize = size
        canvas.drawText(text, x, y, paint)
    }

    private fun formatDegree(degree: String, department: String): String {
        val deg = degree.trim()
        val dept = department.trim()
        if (deg.isBlank()) return dept
        if (dept.isBlank()) return deg
        if (dept.contains(deg, ignoreCase = true)) return dept
        if (deg.contains(dept, ignoreCase = true)) return deg
        return "$deg $dept"
    }

    private fun decodeMutableDrawable(context: Context, resId: Int): Bitmap {
        val opts = BitmapFactory.Options().apply { inScaled = false }
        val raw = BitmapFactory.decodeResource(context.resources, resId, opts)
        val out = raw.copy(Bitmap.Config.ARGB_8888, true)
        if (out != raw) raw.recycle()
        return out
    }

    fun savePngPairToDownloads(
        context: Context,
        cards: RenderedIdCards,
        idToken: String
    ): Result<String> = runCatching {
        val safe = sanitizeFileName(idToken)
        val frontName = "${safe}_GASC_ID_Front.png"
        val backName = "${safe}_GASC_ID_Back.png"
        writeToDownloads(context, frontName, "image/png") { out ->
            cards.front.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        writeToDownloads(context, backName, "image/png") { out ->
            cards.back.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        "Downloads/GASC_ID_Cards-ல் சேமிக்கப்பட்டது:\n• $frontName\n• $backName"
    }

    fun savePdfToDownloads(
        context: Context,
        cards: RenderedIdCards,
        idToken: String
    ): Result<String> = runCatching {
        val safe = sanitizeFileName(idToken)
        val fileName = "${safe}_GASC_ID_Card.pdf"
        val pdf = PdfDocument()
        try {
            val p1Info = PdfDocument.PageInfo.Builder(cards.front.width, cards.front.height, 1).create()
            val p1 = pdf.startPage(p1Info)
            p1.canvas.drawBitmap(cards.front, 0f, 0f, null)
            pdf.finishPage(p1)

            val p2Info = PdfDocument.PageInfo.Builder(cards.back.width, cards.back.height, 2).create()
            val p2 = pdf.startPage(p2Info)
            p2.canvas.drawBitmap(cards.back, 0f, 0f, null)
            pdf.finishPage(p2)

            writeToDownloads(context, fileName, "application/pdf") { out ->
                pdf.writeTo(out)
            }
        } finally {
            pdf.close()
        }
        "Downloads/GASC_ID_Cards-ல் சேமிக்கப்பட்டது:\n• $fileName"
    }

    private fun writeToDownloads(
        context: Context,
        fileName: String,
        mimeType: String,
        writer: (OutputStream) -> Unit
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/GASC_ID_Cards")
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("File create panna mudiyala.")
            try {
                resolver.openOutputStream(uri)?.use(writer)
                    ?: throw IllegalStateException("Output stream open aagala.")
                values.clear()
                values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            } catch (e: Exception) {
                resolver.delete(uri, null, null)
                throw e
            }
        } else {
            @Suppress("DEPRECATION")
            val dir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "GASC_ID_Cards"
            )
            if (!dir.exists()) dir.mkdirs()
            FileOutputStream(File(dir, fileName)).use(writer)
        }
    }

    private fun sanitizeFileName(raw: String): String {
        val cleaned = raw.trim().replace(Regex("[^A-Za-z0-9_-]"), "_").take(40)
        return cleaned.ifBlank { "student" }
    }
}
