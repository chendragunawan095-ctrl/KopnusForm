package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.PdfFontOption
import com.example.model.PdfInkColor

/**
 * Local per-device printer margin calibration (in millimeters) plus preferred
 * PDF font style and ink color for filling all Kopnuspos A4 forms offline.
 */
class PrinterCalibrationStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("kopnus_printer_cal", Context.MODE_PRIVATE)

    fun getOffsetXMm(formCode: String): Float = prefs.getFloat("${formCode}_x", 0f)
    fun getOffsetYMm(formCode: String): Float = prefs.getFloat("${formCode}_y", 0f)

    fun setOffset(formCode: String, xMm: Float, yMm: Float) {
        prefs.edit()
            .putFloat("${formCode}_x", xMm.coerceIn(-12f, 12f))
            .putFloat("${formCode}_y", yMm.coerceIn(-12f, 12f))
            .apply()
    }

    fun reset(formCode: String) {
        prefs.edit().remove("${formCode}_x").remove("${formCode}_y").apply()
    }

    fun getSelectedFont(): PdfFontOption =
        PdfFontOption.fromId(prefs.getString(KEY_PDF_FONT, PdfFontOption.ARIMO.id))

    fun setSelectedFont(option: PdfFontOption) {
        prefs.edit().putString(KEY_PDF_FONT, option.id).apply()
    }

    fun getSelectedInk(): PdfInkColor =
        PdfInkColor.fromId(prefs.getString(KEY_PDF_INK, PdfInkColor.NAVY.id))

    fun setSelectedInk(ink: PdfInkColor) {
        prefs.edit().putString(KEY_PDF_INK, ink.id).apply()
    }

    private companion object {
        const val KEY_PDF_FONT = "pdf_font_id"
        const val KEY_PDF_INK = "pdf_ink_id"
    }
}
