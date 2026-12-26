package com.example.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Local per-device printer margin calibration (in millimeters) so users can nudge
 * printed text slightly if their office printer feeds A4 paper slightly off-center.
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
}
