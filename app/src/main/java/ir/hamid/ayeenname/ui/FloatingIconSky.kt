package ir.hamid.ayeenname.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.hamid.ayeenname.ui.icons.AppIcon
import ir.hamid.ayeenname.ui.icons.UiIcons
import kotlin.math.cos
import kotlin.math.sin

private data class FloatingGlyph(
    val icon: Int,
    val x: Float,
    val y: Float,
    val size: Dp,
    val alpha: Float,
    val seed: Float,
)

private val PremiumGlyphs = listOf(
    FloatingGlyph(UiIcons.StarFilled, .08f, .22f, 18.dp, .20f, .4f),
    FloatingGlyph(UiIcons.DarkFilled, .91f, .19f, 21.dp, .17f, 2.1f),
    FloatingGlyph(UiIcons.SparklesFilled, .18f, .68f, 17.dp, .19f, 3.4f),
    FloatingGlyph(UiIcons.StarFilled, .82f, .73f, 12.dp, .22f, 5.1f),
    FloatingGlyph(UiIcons.MusicNoteFilled, .94f, .48f, 15.dp, .15f, 6.7f),
    FloatingGlyph(UiIcons.ChalkboardFilled, .05f, .84f, 18.dp, .14f, 8.2f),
    FloatingGlyph(UiIcons.HeartFilled, .64f, .15f, 11.dp, .14f, 9.9f),
    FloatingGlyph(UiIcons.SparklesFilled, .47f, .87f, 12.dp, .17f, 11.4f),
    FloatingGlyph(UiIcons.CrownFilled, .32f, .28f, 12.dp, .12f, 13.2f),
    FloatingGlyph(UiIcons.StarFilled, .72f, .92f, 9.dp, .18f, 14.6f),
)

/** Low-opacity, independently drifting filled pack icons for premium surfaces. */
@Composable
internal fun FloatingIconSky(modifier: Modifier, opacity: Float = 1f) {
    val clock = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) {
            withFrameNanos { frame -> clock.floatValue = (frame - start) / 1_000_000_000f }
        }
    }
    BoxWithConstraints(modifier.clipToBounds()) {
        val width = maxWidth
        val height = maxHeight
        PremiumGlyphs.forEach { glyph ->
            AppIcon(
                glyph.icon,
                contentDescription = null,
                modifier = Modifier.offset(
                    x = width * glyph.x - glyph.size / 2,
                    y = height * glyph.y - glyph.size / 2,
                ).size(glyph.size).graphicsLayer {
                    val t = clock.floatValue
                    val seed = glyph.seed
                    translationX = (sin(t * .81f + seed) * .62f + sin(t * 1.71f + seed * 2.2f) * .38f) * 9.dp.toPx()
                    translationY = (cos(t * .73f + seed * 1.4f) * .58f + sin(t * 2.17f + seed * .8f) * .42f) * 7.dp.toPx()
                    rotationZ = sin(t * .47f + seed) * 21f + cos(t * 1.31f + seed * 1.8f) * 9f
                    val pulse = 1f + sin(t * 1.1f + seed * 1.7f) * .07f
                    scaleX = pulse
                    scaleY = pulse
                    alpha = (opacity * glyph.alpha * (.78f + .22f * sin(t * 1.9f + seed * 2.8f))).coerceIn(0f, .3f)
                },
                tint = Color.White,
            )
        }
    }
}
