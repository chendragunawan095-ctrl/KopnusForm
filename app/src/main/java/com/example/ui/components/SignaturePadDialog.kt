package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.util.SignatureCodec

@Composable
fun SignaturePadDialog(
    title: String,
    initialEncoded: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val strokes = remember {
        mutableStateListOf<List<Pair<Float, Float>>>().apply {
            addAll(SignatureCodec.decode(initialEncoded))
        }
    }
    var activeStroke by remember { mutableStateOf<List<Pair<Float, Float>>>(emptyList()) }
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = title, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Tanda tangan dengan jari di kotak di bawah. Akan otomatis ditempel di semua formulir A4 yang relevan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                    color = Color.White
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .onSizeChanged { canvasSize = it }
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragStart = { offset ->
                                            val nx = (offset.x / canvasSize.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                            val ny = (offset.y / canvasSize.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                            activeStroke = listOf(nx to ny)
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            val nx = (change.position.x / canvasSize.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                            val ny = (change.position.y / canvasSize.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                            activeStroke = activeStroke + (nx to ny)
                                        },
                                        onDragEnd = {
                                            if (activeStroke.size >= 2) {
                                                strokes.add(activeStroke)
                                            }
                                            activeStroke = emptyList()
                                        }
                                    )
                                }
                        ) {
                            // Subtle baseline guide
                            val baselineY = size.height * 0.78f
                            drawLine(
                                color = Color(0xFFDDE3EC),
                                start = Offset(24f, baselineY),
                                end = Offset(size.width - 24f, baselineY),
                                strokeWidth = 2f
                            )

                            val ink = Color(0xFF0C2244)
                            val strokeStyle = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            fun drawNormStroke(pts: List<Pair<Float, Float>>) {
                                if (pts.size < 2) return
                                val p = Path().apply {
                                    moveTo(pts.first().first * size.width, pts.first().second * size.height)
                                    for (i in 1 until pts.size) {
                                        lineTo(pts[i].first * size.width, pts[i].second * size.height)
                                    }
                                }
                                drawPath(p, color = ink, style = strokeStyle)
                            }
                            strokes.forEach { drawNormStroke(it) }
                            drawNormStroke(activeStroke)
                        }
                        if (strokes.isEmpty() && activeStroke.isEmpty()) {
                            Text(
                                text = "Goreskan tanda tangan di sini",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF94A3B8),
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = {
                        strokes.clear()
                        activeStroke = emptyList()
                    }) {
                        Text("Hapus")
                    }
                    Row {
                        OutlinedButton(onClick = onDismiss) {
                            Text("Batal")
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { onSave(SignatureCodec.encode(strokes.toList())) },
                            modifier = Modifier.testTag("save_signature_button")
                        ) {
                            Text("Simpan")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SignaturePreviewBox(
    label: String,
    encoded: String,
    onTapEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onTapEdit,
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            1.dp,
            if (encoded.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        ),
        color = Color.White
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(8.dp)
        ) {
            if (encoded.isNotBlank()) {
                val strokes = remember(encoded) { SignatureCodec.decode(encoded) }
                Canvas(modifier = Modifier.fillMaxSize().padding(top = 14.dp)) {
                    val strokeStyle = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    strokes.forEach { pts ->
                        if (pts.size >= 2) {
                            val p = Path().apply {
                                moveTo(pts.first().first * size.width, pts.first().second * size.height)
                                for (i in 1 until pts.size) {
                                    lineTo(pts[i].first * size.width, pts[i].second * size.height)
                                }
                            }
                            drawPath(p, color = Color(0xFF0C2244), style = strokeStyle)
                        }
                    }
                }
                Text(
                    text = "$label • Ketuk ubah",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.TopStart)
                )
            } else {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Ketuk untuk tanda tangan",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
