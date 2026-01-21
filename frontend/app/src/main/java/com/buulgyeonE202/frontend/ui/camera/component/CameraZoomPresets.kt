package com.buulgyeonE202.frontend.ui.camera.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun CameraZoomPresets(
    selectedZoom: Float,
    minZoom: Float,
    maxZoom: Float,
    onSelect: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val steps = remember(minZoom, maxZoom) { buildZoomSteps(minZoom, maxZoom) }
    val selected = nearestStep(selectedZoom, steps)

    Row(
        modifier = modifier
            .wrapContentWidth()
            .background(Color(0x55000000), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        steps.forEach { step ->
            val isSelected = abs(step - selected) < 0.001f

            Box(
                modifier = Modifier
                    .background(
                        color = if (isSelected) Color.White else Color.Transparent,
                        shape = RoundedCornerShape(999.dp)
                    )
                    .clickable { onSelect(step) }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = formatZoom(step),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isSelected) Color.Black else Color.White
                )
            }
        }
    }
}

private fun buildZoomSteps(minZoom: Float, maxZoom: Float): List<Float> {
    if (maxZoom <= 1.001f) return listOf(1f)

    val base = listOf(1f, 2f, 3f, 5f, 10f)

    val filtered = base
        .filter { it >= minZoom - 1e-3f && it <= maxZoom + 1e-3f }
        .map { it.coerceIn(minZoom, maxZoom) }
        .distinct()
        .sorted()

    val hasNearMax = filtered.any { abs(it - maxZoom) < 0.15f }
    val withMax = if (!hasNearMax) filtered + maxZoom else filtered

    return withMax
        .map { roundForUi(it) }
        .distinct()
        .sorted()
}

private fun roundForUi(v: Float): Float = (v * 10f).roundToInt() / 10f

private fun formatZoom(v: Float): String {
    val r = roundForUi(v)
    return if (abs(r - r.toInt()) < 0.001f) "${r.toInt()}x" else "${r}x"
}

private fun nearestStep(value: Float, steps: List<Float>): Float {
    var best = steps.first()
    var bestDist = Float.MAX_VALUE
    for (s in steps) {
        val d = abs(value - s)
        if (d < bestDist) {
            bestDist = d
            best = s
        }
    }
    return best
}
