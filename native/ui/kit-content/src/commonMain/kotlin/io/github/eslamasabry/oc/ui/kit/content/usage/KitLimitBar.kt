package io.github.eslamasabry.oc.ui.kit.content.usage

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.eslamasabry.oc.ui.kit.motion.KitMotion
import io.github.eslamasabry.oc.ui.kit.theme.LocalKitColors
import io.github.eslamasabry.oc.ui.kit.theme.LocalKitTokens
import kotlin.math.PI
import kotlin.math.sin

/**
 * A quota window's bar with a pace marker (Usage › Limits, B-159). The fill is what is LEFT, as every quota bar in
 * the app (KitWindowRow). [evenLeft] is where the fill would end if the window had been spent evenly so far
 * (1 − elapsed/length); a small upright tick marks it. A fill that stops short of the tick means the person is using
 * the window faster than an even pace, and the fill takes the attention colour so it reads without the tick too.
 *
 * States: on pace or behind (accent fill), ahead of pace (attention fill), no pace known (no tick)
 * Text: none; the host passes one sentence for [semantics] (value, reset and pace in words)
 * Cap: Fill
 * Motion: the fill eases STANDARD (about 200 ms) when a new reading moves it; Off = instant (animateKitValue)
 * Hidden: none (the host states the same numbers in words)
 */
@Composable
public fun KitLimitBar(
    left: Float,
    evenLeft: Float?,
    semantics: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    wavy: Boolean = false,
    wavePhase: Float = 0f,
    lowThreshold: Float = 0.15f,
) {
    val colors = LocalKitColors.current
    val tokens = LocalKitTokens.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val target = if (left.isFinite()) left.coerceIn(0f, 1f) else 0f
    val fraction by animateFloatAsState(
        targetValue = target,
        animationSpec = KitMotion.specs.expressiveSpatial(),
        label = "kit.limit.bar",
    )
    val pace = evenLeft?.takeIf { it.isFinite() }?.coerceIn(0f, 1f)
    val ahead = (pace != null && LimitBarRules.ahead(target, pace)) || (wavy && target <= lowThreshold)
    val track = if (compact) (tokens.progressBar - 1).coerceAtLeast(2) else tokens.progressBar + if (wavy) 4 else 2
    val overhang = if (compact) 2 else if (wavy) 4 else 3
    val fillColor =
        when {
            ahead -> colors.attention
            wavy && target >= 0.5f -> colors.success
            else -> colors.accent
        }
    Canvas(
        modifier.fillMaxWidth().height((track + overhang * 2).dp).clearAndSetSemantics {
            contentDescription = semantics
            progressBarRangeInfo = ProgressBarRangeInfo(target, 0f..1f)
        }
    ) {
        val barTop = overhang.dp.toPx()
        val barHeight = track.dp.toPx()
        val radius = CornerRadius(barHeight / 2)
        drawRoundRect(colors.surface3, Offset(0f, barTop), Size(size.width, barHeight), radius)
        val clamped = fraction.coerceIn(0f, 1f)
        if (clamped > 0f) {
            val width = size.width * clamped
            if (wavy && width > barHeight) {
                val strokeWidth = (barHeight * 0.72f).coerceAtLeast(3.dp.toPx())
                val centerY = barTop + barHeight / 2f
                val amp = (barHeight * 0.32f).coerceAtMost(overhang.dp.toPx() * 0.85f)
                val wavelength = 26.dp.toPx()
                val startX = if (rtl) size.width - width + strokeWidth / 2f else strokeWidth / 2f
                val endX = if (rtl) size.width - strokeWidth / 2f else width - strokeWidth / 2f
                val path = Path()
                val step = 3.dp.toPx()
                var x = startX
                var first = true
                while (x <= endX) {
                    val phase = ((x - startX) / wavelength + wavePhase) * (2f * PI.toFloat())
                    val y = centerY + sin(phase) * amp
                    if (first) {
                        path.moveTo(x, y)
                        first = false
                    } else {
                        path.lineTo(x, y)
                    }
                    x += step
                }
                if (!first) {
                    val endPhase = ((endX - startX) / wavelength + wavePhase) * (2f * PI.toFloat())
                    path.lineTo(endX, centerY + sin(endPhase) * amp)
                    drawPath(
                        path = path,
                        color = fillColor,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                }
            } else {
                drawRoundRect(
                    fillColor,
                    topLeft = Offset(if (rtl) size.width - width else 0f, barTop),
                    size = Size(width, barHeight),
                    cornerRadius = radius,
                )
            }
        }
        if (pace != null && size.width > 4.dp.toPx()) {
            val tick = 2.dp.toPx()
            val x = (if (rtl) size.width * (1f - pace) else size.width * pace)
                .coerceIn(tick / 2, size.width - tick / 2)
            drawRect(colors.text1, Offset(x - tick / 2, 0f), Size(tick, size.height))
        }
    }
}

/** Pure rules of [KitLimitBar], testable without Compose. */
public object LimitBarRules {
    /** Half a percent of slack, so a reading exactly on pace never flickers between colours. */
    public const val SLACK: Float = 0.005f

    /** True when less is left than an even pace would leave: the window is being spent faster than its length. */
    public fun ahead(left: Float, evenLeft: Float): Boolean = left < evenLeft - SLACK
}
