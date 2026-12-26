package com.example.pdf

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import com.example.model.FormKeys
import com.example.util.IndoFormat
import com.example.util.SignatureCodec

/**
 * Helper drawing context mapping normalized [0..1] template ratios onto the exact
 * aspect-fitted destination rectangle of an A4 page, plus printer mm calibration offset.
 */
class PdfDrawContext(
    val canvas: Canvas,
    val dest: RectF,
    val payload: Map<String, String>,
    val offsetXPt: Float = 0f,
    val offsetYPt: Float = 0f,
    normalTypeface: Typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL),
    boldTypeface: Typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD),
    private val inkColor: Int = Color.rgb(12, 28, 56),
    private val fontSizeMultiplier: Float = 1.0f
) {
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = inkColor
        typeface = normalTypeface
    }

    private val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = inkColor
        typeface = boldTypeface
    }

    private val checkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = inkColor
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val erasePaint = Paint().apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    fun px(nx: Float): Float = dest.left + nx * dest.width() + offsetXPt
    fun py(ny: Float): Float = dest.top + ny * dest.height() + offsetYPt
    fun pw(nw: Float): Float = nw * dest.width()
    fun ph(nh: Float): Float = nh * dest.height()

    fun get(key: String): String = payload[key].orEmpty().trim()
    fun upper(key: String): String = get(key).uppercase()

    fun ttlCombined(placeKey: String = FormKeys.TEMPAT_LAHIR, dateKey: String = FormKeys.TGL_LAHIR): String {
        val place = get(placeKey)
        val date = get(dateKey)
        return when {
            place.isNotBlank() && date.isNotBlank() -> "$place, $date"
            place.isNotBlank() -> place
            else -> date
        }
    }

    fun fullAlamatKtp(): String {
        val base = get(FormKeys.ALAMAT_KTP)
        val rtRw = get(FormKeys.RT_RW_KTP).takeIf { it.isNotBlank() }?.let { "RT/RW $it" }.orEmpty()
        val kel = get(FormKeys.KEL_KTP).takeIf { it.isNotBlank() }?.let { "Kel. $it" }.orEmpty()
        val kec = get(FormKeys.KEC_KTP).takeIf { it.isNotBlank() }?.let { "Kec. $it" }.orEmpty()
        val kota = get(FormKeys.KOTA_KTP)
        return listOf(base, rtRw, kel, kec, kota).filter { it.isNotBlank() }.joinToString(", ")
    }

    fun domisiliOrKtp(domKey: String, ktpKey: String): String {
        val same = get(FormKeys.DOMISILI_SAMA_KTP) != "false"
        return if (same) get(ktpKey) else get(domKey).ifBlank { get(ktpKey) }
    }

    fun fullAlamatDomisili(): String {
        if (get(FormKeys.DOMISILI_SAMA_KTP) != "false") return fullAlamatKtp()
        val base = get(FormKeys.ALAMAT_DOMISILI)
        val rtRw = get(FormKeys.RT_RW_DOMISILI).takeIf { it.isNotBlank() }?.let { "RT/RW $it" }.orEmpty()
        val kel = get(FormKeys.KEL_DOMISILI).takeIf { it.isNotBlank() }?.let { "Kel. $it" }.orEmpty()
        val kec = get(FormKeys.KEC_DOMISILI).takeIf { it.isNotBlank() }?.let { "Kec. $it" }.orEmpty()
        val kota = get(FormKeys.KOTA_DOMISILI)
        return listOf(base, rtRw, kel, kec, kota).filter { it.isNotBlank() }.joinToString(", ").ifBlank { fullAlamatKtp() }
    }

    fun kotaDanTanggalSurat(): String {
        val kota = get(FormKeys.KOTA_SURAT)
        val tgl = get(FormKeys.TGL_SURAT)
        return listOf(kota, tgl).filter { it.isNotBlank() }.joinToString(", ")
    }

    fun drawText(
        text: String,
        nx: Float,
        ny: Float,
        sizePt: Float = 8.2f,
        maxWidthN: Float = 0.50f,
        bold: Boolean = false,
        align: Paint.Align = Paint.Align.LEFT,
        minSizePt: Float = 4.2f,
        maxHeightN: Float = 0f
    ) {
        if (text.isBlank()) return
        val p = if (bold) boldPaint else textPaint
        p.textAlign = align
        p.textScaleX = 1.0f

        var sz = sizePt * fontSizeMultiplier
        p.textSize = sz
        val maxW = pw(maxWidthN)
        val maxH = if (maxHeightN > 0f) ph(maxHeightN) else Float.MAX_VALUE

        // 1. Respect maximum vertical space if specified (prevents spilling up/down)
        while (sz > minSizePt && maxH < Float.MAX_VALUE) {
            val fm = p.fontMetrics
            if ((fm.descent - fm.ascent) <= maxH) break
            sz = (sz - 0.25f).coerceAtLeast(minSizePt)
            p.textSize = sz
        }

        // 2. Smoothly shrink font size so text fits horizontally (prevents spilling sideways)
        while (sz > minSizePt && maxW > 0f && p.measureText(text) > maxW) {
            sz = (sz - 0.25f).coerceAtLeast(minSizePt)
            p.textSize = sz
        }

        // 3. If still wider at minSizePt, gently condense letter width (down to 0.68x)
        var measured = p.measureText(text)
        if (maxW > 0f && measured > maxW) {
            val scale = (maxW / measured).coerceIn(0.68f, 1.0f)
            p.textScaleX = scale
            measured = p.measureText(text)
        }

        // 4. Hard-safety clip to the field boundary so zero ink leaks onto nearby labels
        val baseX = px(nx)
        val baseY = py(ny)
        val fm = p.fontMetrics
        val drawTextFinal = if (maxW > 0f && measured > maxW) {
            ellipsizeToWidth(text, p, maxW)
        } else {
            text
        }

        val clipLeft = when (align) {
            Paint.Align.LEFT -> baseX - 1f
            Paint.Align.CENTER -> baseX - maxW / 2f - 1f
            Paint.Align.RIGHT -> baseX - maxW - 1f
        }
        val clipRight = when (align) {
            Paint.Align.LEFT -> baseX + maxW + 1f
            Paint.Align.CENTER -> baseX + maxW / 2f + 1f
            Paint.Align.RIGHT -> baseX + 1f
        }
        val clipTop = baseY + fm.ascent - 1.5f
        val clipBottom = baseY + fm.descent + 1.5f

        canvas.save()
        if (maxW > 0f) {
            canvas.clipRect(clipLeft, clipTop, clipRight, clipBottom)
        }
        canvas.drawText(drawTextFinal, baseX, baseY, p)
        canvas.restore()
        p.textScaleX = 1.0f
    }

    fun drawWrapped(
        text: String,
        nx: Float,
        ny: Float,
        maxWidthN: Float,
        lineHeightN: Float = 0.015f,
        maxLines: Int = 2,
        sizePt: Float = 7.6f,
        bold: Boolean = false,
        minSizePt: Float = 4.0f
    ) {
        if (text.isBlank()) return
        val p = if (bold) boldPaint else textPaint
        p.textAlign = Paint.Align.LEFT
        p.textScaleX = 1.0f

        val maxW = pw(maxWidthN)
        val baseLineH = ph(lineHeightN)
        if (maxW <= 0f || maxLines <= 0) return

        // Try progressively smaller sizes until ALL words fit cleanly within maxLines
        var sz = sizePt * fontSizeMultiplier
        var chosenLines: List<String> = emptyList()
        var chosenLineH = baseLineH

        while (true) {
            p.textSize = sz
            val fm = p.fontMetrics
            val minNaturalH = (fm.descent - fm.ascent) * 1.05f
            chosenLineH = if (minNaturalH < baseLineH) baseLineH else minNaturalH
            val totalAvailableH = baseLineH * maxLines
            if (maxLines > 1 && chosenLineH * (maxLines - 1) + (fm.descent - fm.ascent) > totalAvailableH * 1.05f) {
                chosenLineH = ((totalAvailableH - (fm.descent - fm.ascent)) / (maxLines - 1)).coerceAtLeast(minNaturalH * 0.92f)
            }

            val wrapped = wrapTextToWidth(text, p, maxW)
            val verticalFits = (wrapped.size - 1) * chosenLineH + (fm.descent - fm.ascent) <= totalAvailableH * 1.08f
            if ((wrapped.size <= maxLines && verticalFits) || sz <= minSizePt) {
                chosenLines = wrapped
                break
            }
            sz = (sz - 0.25f).coerceAtLeast(minSizePt)
        }

        // If still slightly more lines than maxLines at minSizePt, condense horizontally once
        if (chosenLines.size > maxLines) {
            p.textScaleX = 0.78f
            chosenLines = wrapTextToWidth(text, p, maxW)
        }

        val linesToDraw = if (chosenLines.size > maxLines) {
            val head = chosenLines.take(maxLines - 1)
            val tailMerged = chosenLines.drop(maxLines - 1).joinToString(" ")
            head + ellipsizeToWidth(tailMerged, p, maxW)
        } else {
            chosenLines
        }

        val baseX = px(nx)
        val baseY = py(ny)
        val fm = p.fontMetrics
        val clipTop = baseY + fm.ascent - 1.5f
        val clipBottom = baseY + (maxLines - 1) * chosenLineH + fm.descent + 1.5f

        canvas.save()
        canvas.clipRect(baseX - 1f, clipTop, baseX + maxW + 1f, clipBottom)
        linesToDraw.forEachIndexed { idx, line ->
            canvas.drawText(line, baseX, baseY + idx * chosenLineH, p)
        }
        canvas.restore()
        p.textScaleX = 1.0f
    }

    private fun wrapTextToWidth(text: String, paint: Paint, maxW: Float): List<String> {
        val words = text.split(Regex("\\s+")).filter { it.isNotEmpty() }
        val lines = mutableListOf<String>()
        var current = StringBuilder()

        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxW) {
                current = StringBuilder(candidate)
            } else {
                if (current.isNotEmpty()) {
                    lines.add(current.toString())
                    current = StringBuilder()
                }
                if (paint.measureText(word) <= maxW) {
                    current.append(word)
                } else {
                    // Break an extra-long single token (e.g., long account/email/code) cleanly
                    var start = 0
                    while (start < word.length) {
                        val count = paint.breakText(word, start, word.length, true, maxW, null).coerceAtLeast(1)
                        val chunk = word.substring(start, start + count)
                        if (start + count < word.length) {
                            lines.add(chunk)
                        } else {
                            current.append(chunk)
                        }
                        start += count
                    }
                }
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }

    private fun ellipsizeToWidth(text: String, paint: Paint, maxW: Float): String {
        val ellipsis = "…"
        val ellW = paint.measureText(ellipsis)
        if (maxW <= ellW) return text.take(1)
        val count = paint.breakText(text, true, maxW - ellW, null).coerceAtLeast(0)
        return text.take(count).trimEnd() + ellipsis
    }

    fun drawCheck(nx: Float, ny: Float, sizePt: Float = 8.5f, active: Boolean) {
        if (!active) return
        val cx = px(nx)
        val cy = py(ny)
        checkPaint.strokeWidth = (sizePt * 0.16f).coerceAtLeast(1.2f)
        canvas.drawLine(cx - sizePt * 0.35f, cy, cx - sizePt * 0.08f, cy + sizePt * 0.30f, checkPaint)
        canvas.drawLine(cx - sizePt * 0.08f, cy + sizePt * 0.30f, cx + sizePt * 0.42f, cy - sizePt * 0.36f, checkPaint)
    }

    /** Draw individual characters spaced evenly across a row of boxes (e.g. DD MM YYYY or NIK). */
    fun drawSpacedChars(text: String, startNx: Float, ny: Float, stepNx: Float, sizePt: Float = 8.0f) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val boxW = pw(stepNx) * 0.85f
        var sz = sizePt * fontSizeMultiplier
        boldPaint.textSize = sz
        boldPaint.textAlign = Paint.Align.CENTER
        while (sz > 4.2f && boxW > 0f && boldPaint.measureText("W") > boxW) {
            sz -= 0.25f
            boldPaint.textSize = sz
        }
        clean.forEachIndexed { i, ch ->
            canvas.drawText(ch.toString(), px(startNx + i * stepNx), py(ny), boldPaint)
        }
    }

    fun drawSignatureBox(sigKey: String, leftN: Float, topN: Float, rightN: Float, bottomN: Float, strokePt: Float = 1.4f) {
        val encoded = get(sigKey)
        if (encoded.isBlank()) return
        val rect = RectF(px(leftN), py(topN), px(rightN), py(bottomN))
        SignatureCodec.drawSignature(canvas, encoded, rect, strokePt)
    }

    fun drawRoleSignatureBox(
        primaryKey: String,
        leftN: Float,
        topN: Float,
        rightN: Float,
        bottomN: Float,
        fallbackKey: String = FormKeys.SIG_PETUGAS,
        strokePt: Float = 1.4f
    ) {
        val encoded = get(primaryKey).ifBlank { if (fallbackKey.isNotBlank()) get(fallbackKey) else "" }
        if (encoded.isBlank()) return
        val rect = RectF(px(leftN), py(topN), px(rightN), py(bottomN))
        SignatureCodec.drawSignature(canvas, encoded, rect, strokePt)
    }

    fun eraseRect(leftN: Float, topN: Float, rightN: Float, bottomN: Float) {
        canvas.drawRect(px(leftN), py(topN), px(rightN), py(bottomN), erasePaint)
    }

    fun drawRupiahAmount(key: String, nx: Float, ny: Float, sizePt: Float = 8.2f, maxWidthN: Float = 0.25f, bold: Boolean = false) {
        val amt = IndoFormat.parseLongSafe(get(key))
        if (amt <= 0L) return
        drawText(IndoFormat.formatRupiah(amt), nx, ny, sizePt = sizePt, maxWidthN = maxWidthN, bold = bold)
    }
}
