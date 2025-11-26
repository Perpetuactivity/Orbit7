package com.perpetuactivity.orbit7.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.perpetuactivity.orbit7.data.model.Routine
import com.perpetuactivity.orbit7.data.model.UserSettings
import java.time.LocalTime
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun DailyCircleChart(
    routines: List<Routine>,
    userSettings: UserSettings?,
    modifier: Modifier = Modifier
) {
    // High contrast colors
    val sleepColor = Color(0xFF1A237E) // Indigo 900
    val routineColor = Color(0xFF4CAF50) // Green 500
    val freeTimeColor = Color(0xFFEEEEEE) // Grey 200
    val nowColor = Color.Red
    val clockHandColor = Color.Black
    val textColor = Color.Black

    Box(modifier = modifier.aspectRatio(1f)) {
        Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            val center = Offset(size.width / 2, size.height / 2)
            val radius = size.minDimension / 2
            val strokeWidth = 40f
            val textRadius = radius - strokeWidth - 20f

            // Draw background (Free Time)
            drawCircle(
                color = freeTimeColor,
                radius = radius,
                style = Stroke(width = strokeWidth)
            )

            // Draw Sleep Time
            userSettings?.let { settings ->
                val startAngle = timeToAngle(settings.bedTime)
                val endAngle = timeToAngle(settings.wakeUpTime)
                var sweepAngle = endAngle - startAngle
                if (sweepAngle < 0) sweepAngle += 360f

                // Draw light background
                drawArc(
                    color = sleepColor.copy(alpha = 0.2f),
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = true,
                    topLeft = Offset(center.x - (radius - strokeWidth / 2), center.y - (radius - strokeWidth / 2)),
                    size = Size((radius - strokeWidth / 2) * 2, (radius - strokeWidth / 2) * 2)
                )

                drawArc(
                    color = sleepColor,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )
            }

            // Draw Routines
            routines.forEach { routine ->
                val startAngle = timeToAngle(routine.startTime)
                val endAngle = timeToAngle(routine.endTime)
                var sweepAngle = endAngle - startAngle
                if (sweepAngle < 0) sweepAngle += 360f

                // Draw light background
                drawArc(
                    color = routineColor.copy(alpha = 0.2f),
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = true,
                    topLeft = Offset(center.x - (radius - strokeWidth / 2), center.y - (radius - strokeWidth / 2)),
                    size = Size((radius - strokeWidth / 2) * 2, (radius - strokeWidth / 2) * 2)
                )

                drawArc(
                    color = routineColor,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )
            }

            // Draw Clock Face (Ticks and Numbers)
            for (i in 0 until 24) {
                val angle = (i * 15f) - 90f
                val angleRad = Math.toRadians(angle.toDouble())
                
                // Ticks
                val markerStart = radius - strokeWidth / 2 - 10f
                val markerEnd = radius - strokeWidth / 2 + 10f
                
                val start = Offset(
                    (center.x + markerStart * cos(angleRad)).toFloat(),
                    (center.y + markerStart * sin(angleRad)).toFloat()
                )
                val end = Offset(
                    (center.x + markerEnd * cos(angleRad)).toFloat(),
                    (center.y + markerEnd * sin(angleRad)).toFloat()
                )
                
                // Draw ticks every hour
                val tickColor = if (i % 3 == 0) clockHandColor else clockHandColor.copy(alpha = 0.5f)
                val tickWidth = if (i % 3 == 0) 4f else 2f
                
                drawLine(
                    color = tickColor,
                    start = start,
                    end = end,
                    strokeWidth = tickWidth
                )

                // Numbers every 3 hours
                if (i % 3 == 0) {
                    val textX = (center.x + textRadius * cos(angleRad)).toFloat()
                    val textY = (center.y + textRadius * sin(angleRad)).toFloat()

                    drawIntoCanvas { canvas ->
                        val paint = Paint().apply {
                            color = textColor.toArgb()
                            textSize = 32f
                            textAlign = Paint.Align.CENTER
                            typeface = Typeface.DEFAULT_BOLD
                        }
                        // Adjust text Y to center vertically
                        val textHeight = paint.descent() - paint.ascent()
                        val textOffset = (textHeight / 2) - paint.descent()
                        
                        canvas.nativeCanvas.drawText(
                            i.toString(),
                            textX,
                            textY + textOffset,
                            paint
                        )
                    }
                }
            }
            
            // Draw Current Time Indicator
            val now = LocalTime.now()
            val nowAngle = timeToAngle(now)
            val nowRad = Math.toRadians(nowAngle.toDouble())
            
            val handEnd = Offset(
                (center.x + (radius + 20f) * cos(nowRad)).toFloat(),
                (center.y + (radius + 20f) * sin(nowRad)).toFloat()
            )
            
            drawLine(
                color = nowColor,
                start = center,
                end = handEnd,
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
            
            drawCircle(
                color = nowColor,
                radius = 8f,
                center = center
            )
        }
    }
}

// 00:00 is -90 degrees (top)
// 24 hours = 360 degrees
// 1 hour = 15 degrees
// 1 minute = 0.25 degrees
fun timeToAngle(time: LocalTime): Float {
    val totalMinutes = time.hour * 60 + time.minute
    return (totalMinutes * 0.25f) - 90f
}
