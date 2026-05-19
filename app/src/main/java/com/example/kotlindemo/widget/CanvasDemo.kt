package com.example.kotlindemo.widget


import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect

@Composable
fun CanvasDemo() {
    val graphData = listOf(0f, 10f, 11f, 15f, 20f, 25f, 40f, 20f, 46f, 50f)
    val animationProgress = remember { Animatable(0f) }
    LaunchedEffect(key1 = graphData, block = { animationProgress.animateTo(1f, tween(3000)) })

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Gray)
    ) {
        Spacer(
            modifier = Modifier

                .fillMaxSize()
                .drawWithCache {

                    val path = generatePath(graphData, size)
                    val filledPath = Path()
                    filledPath.addPath(path = path)
                    filledPath.lineTo(size.width, size.height)
                    filledPath.lineTo(0f, size.height)
                    filledPath.close()

                    val brush = Brush.verticalGradient(
                        listOf(
                            Color.Green.copy(alpha = 0.4f),
                            Color.Transparent
                        )
                    )

                    onDrawBehind {

                        val barWidth = 1.dp.toPx()
                        drawRect(Color.LightGray, style = Stroke(barWidth))

                        val verticalLines = 4
                        val verticalSize = size.width / (verticalLines + 1)
                        repeat(verticalLines) { i ->
                            val startX = verticalSize * (i + 1)
                            drawLine(
                                Color.LightGray,
                                start = Offset(startX, 0f),
                                end = Offset(startX, size.height),
                                strokeWidth = barWidth
                            )
                        }

                        val horizontalLines = 3
                        val sectionSize = size.height / (horizontalLines + 1)
                        repeat(horizontalLines) { i ->
                            val startY = sectionSize * (i + 1)
                            drawLine(
                                Color.LightGray,
                                start = Offset(0f, startY),
                                end = Offset(size.width, startY),
                                strokeWidth = barWidth
                            )
                        }

                        clipRect(right = size.width * animationProgress.value) {
                            drawPath(path, Color.Green, style = Stroke(2.dp.toPx()))
                            drawPath(filledPath, brush = brush, style = Fill)
                        }
                    }
                }

        )
    }

}

private fun CacheDrawScope.generatePath(graphData: List<Float>, size: Size): Path {
    val path = Path()
    if (graphData.size < 2) return path

    val maxValue = graphData.maxOrNull() ?: 1f
    val pointGap = size.width / (graphData.size - 1)

    val points = graphData.mapIndexed { index, value ->
        val x = index * pointGap
        val y = size.height - (value / maxValue) * size.height
        x to y
    }

    path.moveTo(points[0].first, points[0].second)

    for (i in 1 until points.size) {
        val (x0, y0) = points[i - 1]
        val (x1, y1) = points[i]

        // Calculate control points
        val controlPoint1X = x0 + (x1 - x0) / 3
        val controlPoint1Y = y0

        val controlPoint2X = x0 + 2 * (x1 - x0) / 3
        val controlPoint2Y = y1

        path.cubicTo(
            controlPoint1X, controlPoint1Y,
            controlPoint2X, controlPoint2Y,
            x1, y1
        )
    }

    return path
}

