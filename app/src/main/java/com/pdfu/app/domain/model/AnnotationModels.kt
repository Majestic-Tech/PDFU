package com.pdfu.app.domain.model

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path

enum class DrawMode {
    NONE, PEN, HIGHLIGHT, TEXT
}

sealed class AnnotationItem {
    data class PathItem(
        val color: Color,
        val strokeWidth: Float,
        val path: Path,
        val isHighlight: Boolean = false
    ) : AnnotationItem()

    data class TextItem(
        val text: String,
        val color: Color,
        val offset: Offset,
        val fontSize: Float = 48f
    ) : AnnotationItem()
}
