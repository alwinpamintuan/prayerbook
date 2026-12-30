package app.prayerbook.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/** Keep Material's gesture handling, touch bounds and adjustable accessibility action. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FineSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    label: String,
    onValueChangeFinished: () -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    enabled: Boolean = true,
    wavy: Boolean = false,
) {
    val slider = remember(valueRange) { SliderState(value, trackRange = valueRange) }
    slider.value = value
    val colors = MaterialTheme.colorScheme
    val accent = if (enabled) colors.primary else colors.outline
    val remainder = if (LocalContrast.current) colors.outline else colors.outlineVariant
    Slider(
        state = slider, onValueChange = onValueChange,
        modifier = Modifier.heightIn(min = Space.touch).semantics { contentDescription = label },
        enabled = enabled, onValueChangeFinished = onValueChangeFinished,
        thumb = {
            Box(Modifier.size(width = 5.dp, height = 32.dp).background(accent, CircleShape))
        },
        track = { state ->
            Spacer(Modifier.fillMaxWidth().height(16.dp).drawWithCache {
                // Cache the whole path. Moving the thumb only changes how much is revealed.
                val y = size.height / 2
                val halfWave = 13.dp.toPx()
                val track = Path().apply {
                    moveTo(0f, y)
                    if (wavy) {
                        var x = 0f
                        var height = 8.dp.toPx()
                        while (x < size.width) {
                            quadraticTo(x + halfWave / 2, y + height, x + halfWave, y)
                            x += halfWave
                            height = -height
                        }
                    } else lineTo(size.width, y)
                }
                val stroke = Stroke(width = if (wavy) 4.dp.toPx() else 6.dp.toPx(), cap = StrokeCap.Round)
                val gap = 9.dp.toPx()
                onDrawBehind {
                    val fraction = (state.value - valueRange.start) / (valueRange.endInclusive - valueRange.start)
                    val x = size.width * fraction.coerceIn(0f, 1f)
                    scale(if (layoutDirection == LayoutDirection.Rtl) -1f else 1f, 1f) {
                        if (x > gap) clipRect(right = x - gap) { drawPath(track, accent, style = stroke) }
                        if (x + gap < size.width) {
                            drawLine(remainder, Offset(x + gap, y), Offset(size.width, y),
                                6.dp.toPx(), StrokeCap.Round)
                        }
                    }
                }
            })
        }
    )
}
