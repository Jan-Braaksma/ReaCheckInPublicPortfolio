package net.reacollege.reacheckin.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.reacollege.reacheckin.domain.model.User
import net.reacollege.reacheckin.ui.theme.ColorAbsent
import net.reacollege.reacheckin.ui.theme.ColorPresent

/**
 * A shape that morphs between a rounded rectangle and a circle based on a progress value.
 *
 * @property progress Animation progress from 0f (rounded rectangle) to 1f (circle)
 */
private class MorphShape(private val progress: Float) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val cornerRadius = with(density) {
            val startRadius = 12.dp.toPx()
            val endRadius = size.minDimension / 2f
            startRadius + (endRadius - startRadius) * progress
        }

        return if (progress >= 0.99f) {
            CircleShape.createOutline(size, layoutDirection, density)
        } else {
            RoundedCornerShape(cornerRadius).createOutline(size, layoutDirection, density)
        }
    }
}

/**
 * Creates a drawable path from a shape outline.
 *
 * @param shape The morphing shape to convert to a path
 * @param size The size of the shape
 * @param layoutDirection The layout direction for the shape
 * @param density The density to use for dp to px conversions
 * @return A [Path] representing the shape outline
 */
private fun createPathFromOutline(
    shape: MorphShape,
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density
): Path = when (val outline = shape.createOutline(size, layoutDirection, density)) {
    is Outline.Generic -> outline.path
    is Outline.Rectangle -> Path().apply { addRect(outline.rect) }
    is Outline.Rounded -> Path().apply { addRoundRect(outline.roundRect) }
}

/**
 * Draws a morphing gradient fill that transitions between square and circle gradients.
 *
 * The gradient blends from edge-based (square) gradients to a radial (circle) gradient
 * based on the shape morph progress. Square gradients fade out while circle gradient fades in.
 *
 * @param path The path defining the shape to fill
 * @param shapeProgress Animation progress from 0f (square gradients) to 1f (circle gradient)
 * @param borderColor The primary color used in the gradient
 * @param size The size of the drawing area
 */
private fun DrawScope.drawMorphingGradient(
    path: Path,
    shapeProgress: Float,
    borderColor: Color,
    size: Size
) {
    // Draw black background base
    drawPath(path = path, color = Color.Black)

    // Blend between square gradients and radial gradient based on progress
    val squareAlpha = (1f - shapeProgress).coerceIn(0f, 1f)
    val circleAlpha = shapeProgress.coerceIn(0f, 1f)

    // Square gradients (fade out as shape morphs to circle)
    if (squareAlpha > 0f) {
        drawPath(
            path = path,
            brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                colorStops = arrayOf(
                    0.0f to borderColor,
                    0.05f to borderColor.copy(alpha = 0.4f),
                    0.10f to Color.Transparent,
                    0.90f to Color.Transparent,
                    0.95f to borderColor.copy(alpha = 0.4f),
                    1.0f to borderColor
                )
            ),
            alpha = squareAlpha
        )

        drawPath(
            path = path,
            brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to borderColor,
                    0.05f to borderColor.copy(alpha = 0.4f),
                    0.10f to Color.Transparent,
                    0.90f to Color.Transparent,
                    0.95f to borderColor.copy(alpha = 0.4f),
                    1.0f to borderColor
                )
            ),
            alpha = squareAlpha
        )
    }

    // Circle gradient (fade in as shape morphs to circle)
    if (circleAlpha > 0f) {
        drawPath(
            path = path,
            brush = androidx.compose.ui.graphics.Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to Color.Black,
                    0.7f to Color.Black,
                    0.85f to borderColor.copy(alpha = 0.4f),
                    1.0f to borderColor
                ),
                center = Offset(size.width / 2f, size.height / 2f),
                radius = size.minDimension / 2f
            ),
            alpha = circleAlpha
        )
    }
}

/**
 * Draws a gradient border stroke that transitions with the shape morph.
 *
 * The border gradient style changes based on shape progress:
 * - Square shapes use a horizontal gradient
 * - Circle shapes use a radial gradient
 *
 * @param path The path defining the shape outline
 * @param shapeProgress Animation progress from 0f (square) to 1f (circle)
 * @param borderColor The primary color for the border gradient
 * @param borderWidth The width of the border stroke in pixels
 * @param size The size of the drawing area
 */
private fun DrawScope.drawGradientBorder(
    path: Path,
    shapeProgress: Float,
    borderColor: Color,
    borderWidth: Float,
    size: Size
) {
    val squareAlpha = (1f - shapeProgress).coerceIn(0f, 1f)
    val circleAlpha = shapeProgress.coerceIn(0f, 1f)

    val borderBrush = if (circleAlpha > squareAlpha) {
        // Circle border: radial gradient on the edge
        androidx.compose.ui.graphics.Brush.radialGradient(
            colorStops = arrayOf(
                0.85f to borderColor.copy(alpha = 0.4f),
                1.0f to borderColor
            ),
            center = Offset(size.width / 2f, size.height / 2f),
            radius = size.minDimension / 2f
        )
    } else {
        // Square border: horizontal gradient
        androidx.compose.ui.graphics.Brush.horizontalGradient(
            colorStops = arrayOf(
                0.0f to borderColor,
                0.10f to borderColor.copy(alpha = 0.4f),
                0.90f to borderColor.copy(alpha = 0.4f),
                1.0f to borderColor
            )
        )
    }

    drawPath(
        path = path,
        brush = borderBrush,
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = borderWidth)
    )
}

/**
 * Displays a user card with animated shape morphing and gradient effects based on check-in status.
 *
 * The card animates between two states:
 * - **Checked out**: Rounded square with red gradient ([ColorAbsent])
 * - **Checked in**: Circle with green gradient ([ColorPresent])
 *
 * The transition includes:
 * - Shape morphing from rounded rectangle to circle
 * - 90° clockwise rotation during check-in
 * - Gradient color change and style transition
 * - Blurred background glow effect
 *
 * @param user The user data containing name and check-in status
 * @param modifier Modifier to be applied to the card container
 */
@Composable
fun UserCard(user: User, modifier: Modifier) {
    val shapeAnimationSpec = remember {
        tween<Float>(durationMillis = 500, easing = LinearEasing)
    }

    val rotationCheckInSpec = remember {
        tween<Float>(durationMillis = 1000, easing = LinearOutSlowInEasing)
    }

    val rotationCheckOutSpec = remember {
        tween<Float>(durationMillis = 0)
    }

    val colorAnimationSpec = remember {
        tween<Color>(durationMillis = 500, easing = LinearEasing)
    }

    // Animate shape progress: 0f = square, 1f = circle
    val shapeProgress by animateFloatAsState(
        targetValue = if (user.checked) 1f else 0f,
        animationSpec = shapeAnimationSpec,
        label = "shapeProgress"
    )

    // Animate rotation: 0° -> 90° (clockwise) when checking in
    val rotation by animateFloatAsState(
        targetValue = if (user.checked) 90f else 0f,
        animationSpec = if (user.checked) rotationCheckInSpec else rotationCheckOutSpec,
        label = "rotation"
    )

    // Animate border color
    val borderColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (user.checked) ColorPresent else ColorAbsent,
        animationSpec = colorAnimationSpec,
        label = "borderColor"
    )

    val shape = remember(shapeProgress) {
        MorphShape(shapeProgress)
    }

    val textStyle = remember {
        TextStyle(fontSize = 20.sp)
    }

    val blurAmount = remember { 20.dp }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Rotating blurred background glow layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { rotationZ = rotation }
                .drawBehind {
                    val path = createPathFromOutline(shape, size, layoutDirection, this)
                    drawMorphingGradient(path, shapeProgress, borderColor, size)
                }
                .clip(shape)
                .blur(blurAmount)
        )

        // Foreground layer with crisp gradient and border
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { rotationZ = rotation }
                .clip(shape)
                .drawBehind {
                    val path = createPathFromOutline(shape, size, layoutDirection, this)
                    drawMorphingGradient(path, shapeProgress, borderColor, size)
                    drawGradientBorder(path, shapeProgress, borderColor, 6.dp.toPx(), size)
                }
        )

        // Static text content
        Column(
            modifier = modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                user.full_name,
                style = textStyle,
                textAlign = TextAlign.Center
            )
        }
    }
}
