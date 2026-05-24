package com.smartcar.remote.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.smartcar.remote.data.model.Direction
import com.smartcar.remote.ui.theme.ButtonBackground
import com.smartcar.remote.ui.theme.ButtonBorder
import com.smartcar.remote.ui.theme.ButtonPressed
import com.smartcar.remote.ui.theme.NeonCyan
import com.smartcar.remote.ui.theme.NeonGreen
import com.smartcar.remote.ui.theme.NeonMagenta
import com.smartcar.remote.ui.theme.NeonOrange
import kotlin.math.roundToInt

@Composable
fun DirectionalPad(
    onDirectionPressed: (Direction) -> Unit,
    onDirectionReleased: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Center emergency stop button placeholder (invisible, just for spacing)
        Box(modifier = Modifier.size(90.dp))

        // Up button
        DirectionButton(
            direction = Direction.UP,
            icon = Icons.Default.KeyboardArrowUp,
            label = "FWD",
            color = NeonGreen,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-100).dp),
            onPressed = { onDirectionPressed(Direction.UP) },
            onReleased = onDirectionReleased
        )

        // Left button
        DirectionButton(
            direction = Direction.LEFT,
            icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            label = "L",
            color = NeonCyan,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = (-100).dp),
            onPressed = { onDirectionPressed(Direction.LEFT) },
            onReleased = onDirectionReleased
        )

        // Right button
        DirectionButton(
            direction = Direction.RIGHT,
            icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            label = "R",
            color = NeonCyan,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 100.dp),
            onPressed = { onDirectionPressed(Direction.RIGHT) },
            onReleased = onDirectionReleased
        )

        // Down button
        DirectionButton(
            direction = Direction.DOWN,
            icon = Icons.Default.KeyboardArrowDown,
            label = "REV",
            color = NeonOrange,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = 100.dp),
            onPressed = { onDirectionPressed(Direction.DOWN) },
            onReleased = onDirectionReleased
        )
    }
}

@Composable
private fun DirectionButton(
    direction: Direction,
    icon: ImageVector,
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    onPressed: () -> Unit,
    onReleased: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }

    val backgroundColor by animateColorAsState(
        targetValue = if (isPressed) ButtonPressed else ButtonBackground,
        animationSpec = tween(100),
        label = "bgColor"
    )

    val glowAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.8f else 0.3f,
        animationSpec = tween(100),
        label = "glowAlpha"
    )

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = tween(100),
        label = "scale"
    )

    Box(
        modifier = modifier
            .size(80.dp)
            .shadow(
                elevation = if (isPressed) 4.dp else 12.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = color.copy(alpha = glowAlpha),
                spotColor = color.copy(alpha = glowAlpha)
            )
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        backgroundColor,
                        ButtonBackground.copy(alpha = 0.8f)
                    )
                )
            )
            .border(
                width = 2.dp,
                color = if (isPressed) color else ButtonBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        onPressed()
                        tryAwaitRelease()
                        isPressed = false
                        onReleased()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = direction.name,
                tint = if (isPressed) color else color.copy(alpha = 0.7f),
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (isPressed) color else color.copy(alpha = 0.7f)
            )
        }
    }
}
