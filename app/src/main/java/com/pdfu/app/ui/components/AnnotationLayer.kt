package com.pdfu.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pdfu.app.domain.model.AnnotationItem
import com.pdfu.app.domain.model.DrawMode

@Composable
fun AnnotationLayer(
    modifier: Modifier = Modifier,
    annotations: List<AnnotationItem>,
    drawMode: DrawMode,
    drawingColor: Color,
    strokeWidth: Float,
    onAnnotationAdded: (AnnotationItem) -> Unit
) {
    var currentPath by remember { mutableStateOf<Path?>(null) }
    var currentPathItem by remember { mutableStateOf<AnnotationItem.PathItem?>(null) }
    
    // State for placing text
    var textEntryPosition by remember { mutableStateOf<Offset?>(null) }
    var currentText by remember { mutableStateOf("") }
    val textMeasurer = rememberTextMeasurer()

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
                .pointerInput(drawMode, drawingColor, strokeWidth) {
                    if (drawMode == DrawMode.NONE) return@pointerInput

                    if (drawMode == DrawMode.TEXT) {
                        detectTapGestures(
                            onTap = { offset ->
                                textEntryPosition = offset
                                currentText = ""
                            }
                        )
                    } else {
                        // PEN or HIGHLIGHT
                        detectDragGestures(
                            onDragStart = { offset ->
                                val path = Path().apply { moveTo(offset.x, offset.y) }
                                currentPath = path
                                val isHighlight = drawMode == DrawMode.HIGHLIGHT
                                currentPathItem = AnnotationItem.PathItem(
                                    color = drawingColor,
                                    strokeWidth = if (isHighlight) strokeWidth * 3 else strokeWidth,
                                    path = path,
                                    isHighlight = isHighlight
                                )
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                currentPath?.lineTo(change.position.x, change.position.y)
                                currentPathItem = currentPathItem?.copy(path = currentPath!!)
                            },
                            onDragEnd = {
                                currentPathItem?.let {
                                    onAnnotationAdded(it)
                                }
                                currentPath = null
                                currentPathItem = null
                            }
                        )
                    }
                }
        ) {
            // Helper function to draw annotations
            fun drawIt(item: AnnotationItem) {
                when (item) {
                    is AnnotationItem.PathItem -> {
                        drawPath(
                            path = item.path,
                            brush = SolidColor(item.color.copy(alpha = if (item.isHighlight) 0.4f else 1.0f)),
                            style = Stroke(
                                width = item.strokeWidth,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            ),
                            blendMode = if (item.isHighlight) BlendMode.Multiply else BlendMode.SrcOver
                        )
                    }
                    is AnnotationItem.TextItem -> {
                        drawText(
                            textMeasurer = textMeasurer,
                            text = item.text,
                            topLeft = item.offset,
                            style = TextStyle(
                                color = item.color,
                                fontSize = item.fontSize.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            // Draw saved annotations
            annotations.forEach { item ->
                drawIt(item)
            }
            
            // Draw current path in progress
            currentPathItem?.let { drawIt(it) }
        }

        // Overlay Text Input field if user tapped in TEXT mode
        if (textEntryPosition != null) {
            val focusRequester = remember { FocusRequester() }

            LaunchedEffect(textEntryPosition) {
                focusRequester.requestFocus()
            }

            Box(
                modifier = Modifier
                    .offset { IntOffset(textEntryPosition!!.x.toInt(), textEntryPosition!!.y.toInt()) }
                    .background(Color.DarkGray.copy(alpha = 0.8f))
                    .padding(8.dp)
            ) {
                Column {
                    BasicTextField(
                        value = currentText,
                        onValueChange = { currentText = it },
                        textStyle = TextStyle(color = drawingColor, fontSize = 24.sp, fontWeight = FontWeight.Bold),
                        cursorBrush = SolidColor(drawingColor),
                        modifier = Modifier
                            .width(200.dp)
                            .focusRequester(focusRequester)
                    )
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { textEntryPosition = null }) {
                            Text("Cancel", color = Color.LightGray)
                        }
                        TextButton(onClick = {
                            if (currentText.isNotBlank()) {
                                onAnnotationAdded(
                                    AnnotationItem.TextItem(
                                        text = currentText,
                                        color = drawingColor,
                                        offset = textEntryPosition!!,
                                        fontSize = 24f
                                    )
                                )
                            }
                            textEntryPosition = null
                        }) {
                            Text("Done", color = drawingColor)
                        }
                    }
                }
            }
        }
    }
}
