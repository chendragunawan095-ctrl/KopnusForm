package com.example.util

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.roundToInt

/**
 * Compact normalized stroke serializer so handwritten digital signatures
 * fit easily inside Firestore documents (~1–4 KB) and render vector-sharp on A4 PDFs.
 * Format: "x1,y1;x2,y2|x3,y3;x4,y4" where x,y are integers 0..1000.
 */
object SignatureCodec {
    fun encode(strokes: List<List<Pair<Float, Float>>>): String {
        if (strokes.isEmpty()) return ""
        return strokes.filter { it.size >= 2 }.joinToString("|") { stroke ->
            stroke.joinToString(";") { (x, y) ->
                "${(x.coerceIn(0f, 1f) * 1000f).roundToInt()},${(y.coerceIn(0f, 1f) * 1000f).roundToInt()}"
            }
        }.take(6000)
    }

    fun decode(encoded: String): List<List<Pair<Float, Float>>> {
        if (encoded.isBlank()) return emptyList()
        return encoded.split("|").mapNotNull { strokeStr ->
            val pts = strokeStr.split(";").mapNotNull { ptStr ->
                val xy = ptStr.split(",")
                if (xy.size != 2) return@mapNotNull null
                val x = xy[0].toFloatOrNull() ?: return@mapNotNull null
                val y = xy[1].toFloatOrNull() ?: return@mapNotNull null
                (x / 1000f) to (y / 1000f)
            }
            pts.takeIf { it.size >= 2 }
        }
    }

    fun drawSignature(canvas: Canvas, encoded: String, target: RectF, strokeWidth: Float = 1.6f) {
        val strokes = decode(encoded)
        if (strokes.isEmpty()) return
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(12, 34, 68) // Dark fountain-pen navy ink
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val path = Path()
        for (stroke in strokes) {
            path.reset()
            val first = stroke.first()
            path.moveTo(target.left + first.first * target.width(), target.top + first.second * target.height())
            for (i in 1 until stroke.size) {
                val p = stroke[i]
                path.lineTo(target.left + p.first * target.width(), target.top + p.second * target.height())
            }
            canvas.drawPath(path, paint)
        }
    }
}
