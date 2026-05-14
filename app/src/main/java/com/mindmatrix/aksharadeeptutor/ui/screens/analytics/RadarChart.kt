package com.mindmatrix.aksharadeeptutor.ui.screens.analytics

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.mindmatrix.aksharadeeptutor.domain.model.SubjectMastery
import com.mindmatrix.aksharadeeptutor.ui.theme.RadarFill
import com.mindmatrix.aksharadeeptutor.ui.theme.RadarGrid
import com.mindmatrix.aksharadeeptutor.ui.theme.RadarStroke
import com.mindmatrix.aksharadeeptutor.ui.theme.ScienceColor
import com.mindmatrix.aksharadeeptutor.ui.theme.MathColor
import com.mindmatrix.aksharadeeptutor.ui.theme.SocialColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom Compose Canvas Radar/Spider Chart.
 * Draws concentric polygon grids at 20%, 40%, 60%, 80%, 100%
 * with a filled data polygon showing mastery per subject.
 */
@Composable
fun RadarChart(
    masteries: List<SubjectMastery>,
    modifier: Modifier = Modifier
) {
    val animationProgress = remember { Animatable(0f) }

    LaunchedEffect(masteries) {
        animationProgress.snapTo(0f)
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000)
        )
    }

    val gridColor = RadarGrid
    val fillColor = RadarFill
    val strokeColor = RadarStroke

    val subjectColors = listOf(ScienceColor, MathColor, SocialColor)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        ) {
            val centerX = size.width / 2
            val centerY = size.height / 2
            val radius = (size.minDimension / 2) * 0.75f
            val sides = masteries.size.coerceAtLeast(3)
            val angleStep = (2 * PI / sides).toFloat()
            // Start from top (−π/2)
            val startAngle = (-PI / 2).toFloat()

            // Draw concentric grid polygons at 20%, 40%, 60%, 80%, 100%
            val levels = listOf(0.2f, 0.4f, 0.6f, 0.8f, 1.0f)
            for (level in levels) {
                drawPolygon(
                    center = Offset(centerX, centerY),
                    radius = radius * level,
                    sides = sides,
                    startAngle = startAngle,
                    angleStep = angleStep,
                    color = gridColor,
                    style = Stroke(width = 1f)
                )
            }

            // Draw axis lines from center to each vertex
            for (i in 0 until sides) {
                val angle = startAngle + i * angleStep
                val endX = centerX + radius * cos(angle)
                val endY = centerY + radius * sin(angle)
                drawLine(
                    color = gridColor,
                    start = Offset(centerX, centerY),
                    end = Offset(endX, endY),
                    strokeWidth = 1f
                )
            }

            // Draw data polygon
            if (masteries.isNotEmpty()) {
                val dataPath = Path()
                val progress = animationProgress.value

                masteries.forEachIndexed { index, mastery ->
                    val value = (mastery.masteryPercentage / 100f).coerceIn(0f, 1f) * progress
                    val angle = startAngle + index * angleStep
                    val x = centerX + radius * value * cos(angle)
                    val y = centerY + radius * value * sin(angle)

                    if (index == 0) dataPath.moveTo(x, y)
                    else dataPath.lineTo(x, y)
                }
                dataPath.close()

                // Fill
                drawPath(dataPath, color = fillColor, style = Fill)
                // Stroke
                drawPath(dataPath, color = strokeColor, style = Stroke(width = 3f))

                // Draw data points
                masteries.forEachIndexed { index, mastery ->
                    val value = (mastery.masteryPercentage / 100f).coerceIn(0f, 1f) * progress
                    val angle = startAngle + index * angleStep
                    val x = centerX + radius * value * cos(angle)
                    val y = centerY + radius * value * sin(angle)
                    val pointColor = subjectColors.getOrElse(index) { strokeColor }

                    drawCircle(
                        color = pointColor,
                        radius = 8f,
                        center = Offset(x, y)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 4f,
                        center = Offset(x, y)
                    )
                }

                // Draw labels at vertices
                masteries.forEachIndexed { index, mastery ->
                    val angle = startAngle + index * angleStep
                    val labelRadius = radius * 1.18f
                    val labelX = centerX + labelRadius * cos(angle)
                    val labelY = centerY + labelRadius * sin(angle)
                    val pointColor = subjectColors.getOrElse(index) { strokeColor }

                    drawContext.canvas.nativeCanvas.apply {
                        val paint = android.graphics.Paint().apply {
                            color = pointColor.hashCode()
                            textSize = 36f
                            textAlign = android.graphics.Paint.Align.CENTER
                            isAntiAlias = true
                            isFakeBoldText = true
                        }
                        drawText(
                            "${mastery.iconEmoji} ${mastery.masteryPercentage.toInt()}%",
                            labelX,
                            labelY + 12f,
                            paint
                        )

                        val namePaint = android.graphics.Paint().apply {
                            color = android.graphics.Color.parseColor("#8B949E")
                            textSize = 28f
                            textAlign = android.graphics.Paint.Align.CENTER
                            isAntiAlias = true
                        }
                        drawText(
                            mastery.subjectName,
                            labelX,
                            labelY + 46f,
                            namePaint
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawPolygon(
    center: Offset,
    radius: Float,
    sides: Int,
    startAngle: Float,
    angleStep: Float,
    color: Color,
    style: Stroke
) {
    val path = Path()
    for (i in 0 until sides) {
        val angle = startAngle + i * angleStep
        val x = center.x + radius * cos(angle)
        val y = center.y + radius * sin(angle)
        if (i == 0) path.moveTo(x, y)
        else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color, style = style)
}
