package com.kms0701.mypetworld.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path

@Composable
fun RoomBackgroundCanvas(
    roomId: String,
    isSleeping: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val floorY = h * 0.72f

        when (roomId) {
            "cloud_room" -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFBDE0FE), Color(0xFFE0F2FE), Color(0xFFF3E8FF))
                    )
                )
                // Fluffy clouds
                drawCloud(Offset(w * 0.2f, h * 0.2f), w * 0.14f)
                drawCloud(Offset(w * 0.78f, h * 0.16f), w * 0.16f)
                drawCloud(Offset(w * 0.5f, h * 0.34f), w * 0.11f)
                // Pastel floor
                drawRect(
                    color = Color(0xFFFDE2FF),
                    topLeft = Offset(0f, floorY),
                    size = Size(w, h - floorY)
                )
                drawOval(
                    color = Color(0xFFE2CFEA),
                    topLeft = Offset(w * 0.16f, floorY + h * 0.06f),
                    size = Size(w * 0.68f, h * 0.16f)
                )
            }

            "forest_room" -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFD8F3DC), Color(0xFFB7E4C7))
                    )
                )
                // Trees in background
                drawPineTree(Offset(w * 0.16f, floorY), w * 0.22f, h * 0.38f, Color(0xFF52B788))
                drawPineTree(Offset(w * 0.84f, floorY), w * 0.24f, h * 0.42f, Color(0xFF40916C))
                // Grass floor
                drawRect(
                    color = Color(0xFF95D5B2),
                    topLeft = Offset(0f, floorY),
                    size = Size(w, h - floorY)
                )
                // Wooden rug
                drawOval(
                    color = Color(0xFFDDB892),
                    topLeft = Offset(w * 0.2f, floorY + h * 0.06f),
                    size = Size(w * 0.6f, h * 0.15f)
                )
            }

            "sakura_room" -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFE5EC), Color(0xFFFFC2D1), Color(0xFFFFF0F3))
                    )
                )
                // Blossom canopy top corners
                drawCircle(Color(0xFFFFB3C6), radius = w * 0.22f, center = Offset(w * 0.06f, h * 0.08f))
                drawCircle(Color(0xFFFF8FAB), radius = w * 0.16f, center = Offset(w * 0.22f, h * 0.04f))
                drawCircle(Color(0xFFFFB3C6), radius = w * 0.24f, center = Offset(w * 0.94f, h * 0.1f))
                // Petals
                listOf(
                    Offset(w * 0.25f, h * 0.26f),
                    Offset(w * 0.68f, h * 0.22f),
                    Offset(w * 0.42f, h * 0.18f),
                    Offset(w * 0.80f, h * 0.36f),
                    Offset(w * 0.15f, h * 0.42f)
                ).forEach { pos ->
                    drawOval(Color(0xFFFF8FAB), topLeft = pos, size = Size(14f, 9f))
                }
                // Lawn
                drawRect(
                    color = Color(0xFFC7EFCF),
                    topLeft = Offset(0f, floorY),
                    size = Size(w, h - floorY)
                )
                drawOval(
                    color = Color(0xFFFFD6E0),
                    topLeft = Offset(w * 0.18f, floorY + h * 0.06f),
                    size = Size(w * 0.64f, h * 0.16f)
                )
            }

            "beach_room" -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF90E0EF), Color(0xFFCAF0F8))
                    )
                )
                // Sun
                drawCircle(Color(0xFFFFD166), radius = w * 0.1f, center = Offset(w * 0.82f, h * 0.16f))
                // Ocean band
                drawRect(
                    color = Color(0xFF48CAE4),
                    topLeft = Offset(0f, floorY - h * 0.14f),
                    size = Size(w, h * 0.15f)
                )
                // Sand beach
                drawRect(
                    color = Color(0xFFFFE5B4),
                    topLeft = Offset(0f, floorY),
                    size = Size(w, h - floorY)
                )
                // Beach towel
                drawRoundRect(
                    color = Color(0xFFFF8FA3),
                    topLeft = Offset(w * 0.22f, floorY + h * 0.06f),
                    size = Size(w * 0.56f, h * 0.14f),
                    cornerRadius = CornerRadius(24f, 24f)
                )
            }

            "space_room" -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF1A1B41), Color(0xFF2D2E6F), Color(0xFF4A3F7A))
                    )
                )
                // Stars
                val stars = listOf(
                    Offset(0.12f, 0.14f), Offset(0.28f, 0.09f), Offset(0.45f, 0.18f),
                    Offset(0.67f, 0.11f), Offset(0.86f, 0.20f), Offset(0.18f, 0.36f),
                    Offset(0.75f, 0.38f), Offset(0.55f, 0.28f), Offset(0.90f, 0.45f)
                )
                stars.forEach { p ->
                    drawCircle(Color(0xFFFFF3B0), radius = 4.5f, center = Offset(w * p.x, h * p.y))
                }
                // Ringed planet
                drawCircle(Color(0xFFFFB703), radius = w * 0.08f, center = Offset(w * 0.2f, h * 0.22f))
                // Moon surface floor
                drawRect(
                    color = Color(0xFF6C63A6),
                    topLeft = Offset(0f, floorY),
                    size = Size(w, h - floorY)
                )
                drawOval(
                    color = Color(0xFF8E85C9),
                    topLeft = Offset(w * 0.18f, floorY + h * 0.06f),
                    size = Size(w * 0.64f, h * 0.15f)
                )
            }

            else -> {
                // sunny_room (default warm cozy room)
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFF4E6), Color(0xFFFFE5CC))
                    )
                )
                // Window on wall
                val winW = w * 0.34f
                val winH = h * 0.24f
                val winX = w * 0.33f
                val winY = h * 0.12f
                drawRoundRect(
                    color = Color(0xFFBDE0FE),
                    topLeft = Offset(winX, winY),
                    size = Size(winW, winH),
                    cornerRadius = CornerRadius(18f, 18f)
                )
                // Sun through window
                drawCircle(
                    color = Color(0xFFFFD166),
                    radius = winW * 0.18f,
                    center = Offset(winX + winW * 0.72f, winY + winH * 0.32f)
                )
                // Window frame lines
                drawLine(
                    color = Color.White,
                    start = Offset(winX + winW / 2f, winY),
                    end = Offset(winX + winW / 2f, winY + winH),
                    strokeWidth = 6f
                )
                drawLine(
                    color = Color.White,
                    start = Offset(winX, winY + winH / 2f),
                    end = Offset(winX + winW, winY + winH / 2f),
                    strokeWidth = 6f
                )
                // Warm wooden floor
                drawRect(
                    color = Color(0xFFF3D5B5),
                    topLeft = Offset(0f, floorY),
                    size = Size(w, h - floorY)
                )
                // Cozy round rug
                drawOval(
                    color = Color(0xFFFFCFD2),
                    topLeft = Offset(w * 0.17f, floorY + h * 0.06f),
                    size = Size(w * 0.66f, h * 0.16f)
                )
            }
        }

        // Dim cozy night overlay when sleeping
        if (isSleeping) {
            drawRect(color = Color(0x6612132E))
            // Crescent moon
            drawCircle(
                color = Color(0xFFFFF3B0),
                radius = w * 0.065f,
                center = Offset(w * 0.85f, h * 0.14f)
            )
            drawCircle(
                color = Color(0xFF2B2C54),
                radius = w * 0.055f,
                center = Offset(w * 0.875f, h * 0.125f)
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCloud(center: Offset, radius: Float) {
    val color = Color.White.copy(alpha = 0.88f)
    drawCircle(color, radius = radius * 0.55f, center = center)
    drawCircle(color, radius = radius * 0.44f, center = Offset(center.x - radius * 0.48f, center.y + radius * 0.12f))
    drawCircle(color, radius = radius * 0.44f, center = Offset(center.x + radius * 0.48f, center.y + radius * 0.12f))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPineTree(
    baseCenter: Offset,
    width: Float,
    height: Float,
    color: Color
) {
    val trunkW = width * 0.22f
    val trunkH = height * 0.22f
    drawRect(
        color = Color(0xFF8D5524),
        topLeft = Offset(baseCenter.x - trunkW / 2f, baseCenter.y - trunkH),
        size = Size(trunkW, trunkH)
    )
    val path = Path().apply {
        moveTo(baseCenter.x, baseCenter.y - height)
        lineTo(baseCenter.x - width / 2f, baseCenter.y - trunkH * 0.8f)
        lineTo(baseCenter.x + width / 2f, baseCenter.y - trunkH * 0.8f)
        close()
    }
    drawPath(path, color = color)
}
