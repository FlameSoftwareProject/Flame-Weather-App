package app.flameproject.weather.ui.theme

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.flameproject.weather.ui.motion.AppMotion
import app.flameproject.weather.ui.motion.reducedMotionEnabled
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Consistent corner radiuses across application surfaces.
 */
object AppShapes {
    val None = RoundedCornerShape(0.dp)
    val ExtraSmall = RoundedCornerShape(8.dp)
    val Small = RoundedCornerShape(12.dp)
    val Medium = RoundedCornerShape(16.dp)
    val Large = RoundedCornerShape(24.dp)
    val ExtraLarge = RoundedCornerShape(28.dp)
    val Pill = RoundedCornerShape(percent = 50)
    val Card = RoundedCornerShape(32.dp)
    val Input = RoundedCornerShape(24.dp)
    val Dialog = RoundedCornerShape(28.dp)
    val Hero = RoundedCornerShape(topStart = 44.dp, topEnd = 44.dp, bottomEnd = 44.dp, bottomStart = 12.dp)
    val CardAlt = RoundedCornerShape(topStart = 12.dp, topEnd = 44.dp, bottomEnd = 44.dp, bottomStart = 44.dp)
}

// Stock components inherit this scale so dialogs, fields, and menus match custom surfaces.
val AppMaterialShapes = Shapes(
    extraSmall = AppShapes.ExtraSmall,
    small = AppShapes.Small,
    medium = AppShapes.Medium,
    large = AppShapes.Large,
    extraLarge = AppShapes.ExtraLarge
)

// Corner radii morph on state changes instead of snapping, matching the expressive shape language.
@Composable
fun animatedRoundedShape(topStart: Dp, topEnd: Dp, bottomEnd: Dp, bottomStart: Dp, label: String = "ShapeMorph"): Shape {
    val reduced = reducedMotionEnabled()
    val spec = if (reduced) snap<Dp>() else AppMotion.spatialSpec<Dp>()
    val ts by animateDpAsState(topStart, spec, label = "$label-TS")
    val te by animateDpAsState(topEnd, spec, label = "$label-TE")
    val be by animateDpAsState(bottomEnd, spec, label = "$label-BE")
    val bs by animateDpAsState(bottomStart, spec, label = "$label-BS")
    return RoundedCornerShape(ts, te, be, bs)
}

@Composable
fun animatedUniformShape(radius: Dp, label: String = "ShapeMorph"): Shape =
    animatedRoundedShape(radius, radius, radius, radius, label)

/**
 * Soft flower-like outline used for decorative accents.
 */
class BlobShape(
    private val lobes: Int = 6,
    private val amplitude: Float = 0.1f,
    private val phase: Float = 0f
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Generic(
            blobPath(
                centerX = size.width / 2f,
                centerY = size.height / 2f,
                radius = minOf(size.width, size.height) / 2f,
                lobes = lobes,
                amplitude = amplitude,
                phase = phase
            )
        )
}

fun blobPath(
    centerX: Float,
    centerY: Float,
    radius: Float,
    lobes: Int,
    amplitude: Float,
    phase: Float = 0f
): Path {
    val path = Path()
    val steps = 120
    for (step in 0..steps) {
        val theta = step.toFloat() / steps * 2f * PI.toFloat()
        val localRadius = radius * (1f + amplitude * cos(lobes * theta + phase)) / (1f + amplitude)
        val x = centerX + localRadius * cos(theta)
        val y = centerY + localRadius * sin(theta)
        if (step == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
