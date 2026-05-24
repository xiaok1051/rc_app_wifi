package com.smartcar.remote.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.smartcar.remote.data.model.CarCommand
import com.smartcar.remote.ui.theme.ButtonBackground
import com.smartcar.remote.ui.theme.ButtonBorder
import com.smartcar.remote.ui.theme.DarkCard
import com.smartcar.remote.ui.theme.NeonCyan
import com.smartcar.remote.ui.theme.NeonGreen
import com.smartcar.remote.ui.theme.NeonMagenta
import com.smartcar.remote.ui.theme.NeonOrange
import com.smartcar.remote.ui.theme.NeonRed

@Composable
fun CarIndicator(
    currentCommand: CarCommand?,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = when (currentCommand) {
            CarCommand.TURN_LEFT -> -25f
            CarCommand.TURN_RIGHT -> 25f
            else -> 0f
        },
        animationSpec = tween(200, easing = FastOutSlowInEasing),
        label = "rotation"
    )

    val offsetY by animateFloatAsState(
        targetValue = when (currentCommand) {
            CarCommand.FORWARD -> -8f
            CarCommand.BACKWARD -> 8f
            else -> 0f
        },
        animationSpec = tween(200, easing = FastOutSlowInEasing),
        label = "offsetY"
    )

    val glowColor by animateColorAsState(
        targetValue = when (currentCommand) {
            CarCommand.FORWARD -> NeonGreen
            CarCommand.BACKWARD -> NeonOrange
            CarCommand.TURN_LEFT, CarCommand.TURN_RIGHT -> NeonCyan
            CarCommand.STOP, null -> NeonMagenta
        },
        animationSpec = tween(200),
        label = "glowColor"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(DarkCard)
            .border(1.dp, ButtonBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "STATUS",
            style = MaterialTheme.typography.labelMedium,
            color = NeonCyan.copy(alpha = 0.5f)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier.size(80.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier.size(60.dp)
            ) {
                val centerX = size.width / 2
                val centerY = size.height / 2

                // Glow effect
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glowColor.copy(alpha = 0.2f),
                            Color.Transparent
                        )
                    ),
                    radius = size.width * 0.6f
                )

                rotate(rotation, pivot = Offset(centerX, centerY)) {
                    // Car body dimensions
                    val bodyWidth = size.width * 0.5f
                    val bodyHeight = size.height * 0.3f
                    val bodyLeft = centerX - bodyWidth / 2
                    val bodyTop = centerY - bodyHeight / 2

                    // Car body
                    val carPath = Path().apply {
                        // Draw car shape
                        moveTo(bodyLeft + 5, bodyTop)
                        lineTo(bodyLeft + bodyWidth - 5, bodyTop)
                        quadraticBezierTo(bodyLeft + bodyWidth, bodyTop, bodyLeft + bodyWidth, bodyTop + 5)
                        lineTo(bodyLeft + bodyWidth, bodyTop + bodyHeight - 5)
                        quadraticBezierTo(bodyLeft + bodyWidth, bodyTop + bodyHeight, bodyLeft + bodyWidth - 5, bodyTop + bodyHeight)
                        lineTo(bodyLeft + 5, bodyTop + bodyHeight)
                        quadraticBezierTo(bodyLeft, bodyTop + bodyHeight, bodyLeft, bodyTop + bodyHeight - 5)
                        lineTo(bodyLeft, bodyTop + 5)
                        quadraticBezierTo(bodyLeft, bodyTop, bodyLeft + 5, bodyTop)
                        close()
                    }

                    drawPath(
                        path = carPath,
                        color = glowColor.copy(alpha = 0.3f),
                        style = Fill
                    )
                    drawPath(
                        path = carPath,
                        color = glowColor,
                        style = Stroke(width = 2f)
                    )

                    // Direction indicator (front of car - top)
                    val indicatorPath = Path().apply {
                        moveTo(centerX - 8, centerY - bodyHeight / 2 - 4)
                        lineTo(centerX, centerY - bodyHeight / 2 - 12)
                        lineTo(centerX + 8, centerY - bodyHeight / 2 - 4)
                        close()
                    }
                    drawPath(
                        path = indicatorPath,
                        color = if (currentCommand == CarCommand.FORWARD) NeonGreen else glowColor.copy(alpha = 0.5f),
                        style = Fill
                    )

                    // Wheels
                    val wheelWidth = 4f
                    val wheelHeight = 10f
                    val wheelY = centerY

                    // Left wheels
                    drawRoundRect(
                        color = glowColor,
                        topLeft = Offset(bodyLeft - wheelWidth - 2, wheelY - wheelHeight / 2),
                        size = androidx.compose.ui.geometry.Size(wheelWidth, wheelHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f)
                    )
                    drawRoundRect(
                        color = glowColor,
                        topLeft = Offset(bodyLeft - wheelWidth - 2, wheelY - bodyHeight + wheelHeight / 2),
                        size = androidx.compose.ui.geometry.Size(wheelWidth, wheelHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f)
                    )

                    // Right wheels
                    drawRoundRect(
                        color = glowColor,
                        topLeft = Offset(bodyLeft + bodyWidth + 2, wheelY - wheelHeight / 2),
                        size = androidx.compose.ui.geometry.Size(wheelWidth, wheelHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f)
                    )
                    drawRoundRect(
                        color = glowColor,
                        topLeft = Offset(bodyLeft + bodyWidth + 2, wheelY - bodyHeight + wheelHeight / 2),
                        size = androidx.compose.ui.geometry.Size(wheelWidth, wheelHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = when (currentCommand) {
                CarCommand.FORWARD -> "FORWARD"
                CarCommand.BACKWARD -> "REVERSE"
                CarCommand.TURN_LEFT -> "LEFT"
                CarCommand.TURN_RIGHT -> "RIGHT"
                CarCommand.STOP, null -> "IDLE"
            },
            style = MaterialTheme.typography.labelLarge,
            color = glowColor
        )
    }
}

@Composable
fun StatusBar(
    connectionStateText: String,
    ipText: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(8.dp))
            .background(ButtonBackground)
            .border(1.dp, ButtonBorder, RoundedCornerShape(8.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "SMARTCAR",
                style = MaterialTheme.typography.titleMedium,
                color = NeonCyan
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "STATUS",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan.copy(alpha = 0.5f)
                )
                Text(
                    text = connectionStateText,
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonCyan
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "ADDRESS",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan.copy(alpha = 0.5f)
                )
                Text(
                    text = ipText.ifEmpty { "--.-.-.-" },
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonCyan
                )
            }
        }
    }
}
