package io.github.eslamasabry.oc.ui.kit.content.chat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.eslamasabry.oc.ui.design.tokens.Space
import io.github.eslamasabry.oc.ui.design.type.TextTone
import io.github.eslamasabry.oc.ui.design.type.TypeRole
import io.github.eslamasabry.oc.ui.kit.KitButton
import io.github.eslamasabry.oc.ui.kit.KitButtonRole
import io.github.eslamasabry.oc.ui.kit.KitText
import io.github.eslamasabry.oc.ui.kit.foundation.KitSurfacePanel
import io.github.eslamasabry.oc.ui.kit.icon.KitIcon
import io.github.eslamasabry.oc.ui.kit.icon.KitIconSize
import io.github.eslamasabry.oc.ui.kit.icon.KitIcons
import io.github.eslamasabry.oc.ui.kit.motion.KitMotion
import io.github.eslamasabry.oc.ui.kit.motion.lap
import io.github.eslamasabry.oc.ui.kit.theme.LocalKitColors
import io.github.eslamasabry.oc.ui.kit.theme.LocalKitTokens

/** Tone level for the live context window bar and pills. */
public enum class KitTelemetryLevel {
    Calm,
    Warning,
    Critical,
}

/** Snapshot displayed in [KitChatTelemetryStrip] above the chat composer. */
@Immutable
public data class KitChatTelemetryUi(
    val running: Boolean,
    val liveLabel: String,
    val contextPercent: Int? = null,
    val contextLabel: String? = null,
    val contextLevel: KitTelemetryLevel = KitTelemetryLevel.Calm,
    val speedLabel: String? = null,
    val tokensLabel: String? = null,
    val timingLabel: String? = null,
    val costLabel: String? = null,
    val branchLabel: String? = null,
    val showCompact: Boolean = false,
    val compactLabel: String = "",
)

/** One label/value row inside [KitSessionTelemetryPanel]. */
@Immutable
public data class KitTelemetryMetricUi(
    val label: String,
    val value: String,
    val emphasize: Boolean = false,
    val attention: Boolean = false,
)

/**
 * Compact Material 3 Expressive live telemetry strip placed right above the composer.
 * Shows live context usage gauge, output speed (`tok/s`), token counts (`in/out`), TTFT/elapsed,
 * cost, git branch, and a one-tap Compact shortcut when context gets high.
 */
@Composable
public fun KitChatTelemetryStrip(
    data: KitChatTelemetryUi,
    onOpenDetails: () -> Unit,
    modifier: Modifier = Modifier,
    onCompact: (() -> Unit)? = null,
    onOpenQuotas: (() -> Unit)? = null,
    quotasLabel: String? = null,
) {
    val hasAny =
        data.running ||
            data.contextLabel != null ||
            data.speedLabel != null ||
            data.tokensLabel != null ||
            data.timingLabel != null ||
            data.costLabel != null ||
            data.branchLabel != null ||
            (data.showCompact && onCompact != null)
    if (!hasAny) return

    val colors = LocalKitColors.current
    val gutter = LocalKitTokens.current.gutter.dp
    val pulseAlpha = rememberTelemetryPulseAlpha(data.running)
    val contextColor by animateColorAsState(
        targetValue =
            when (data.contextLevel) {
                KitTelemetryLevel.Critical -> colors.attention
                KitTelemetryLevel.Warning -> colors.attention
                KitTelemetryLevel.Calm -> if (data.running) colors.accent else colors.success
            },
        animationSpec = KitMotion.specs.effectsFast(),
        label = "telemetry.ctx.color",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = gutter, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(Space.S2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (data.running) {
            TelemetryPill(
                label = data.liveLabel,
                onClick = onOpenDetails,
                accent = true,
                leading = {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .alpha(pulseAlpha)
                            .clip(CircleShape)
                            .background(colors.accent),
                    )
                },
            )
        }

        if (data.contextLabel != null) {
            val frac = ((data.contextPercent ?: 0) / 100f).coerceIn(0f, 1f)
            val animFrac by animateFloatAsState(
                targetValue = frac,
                animationSpec = KitMotion.specs.expressiveSpatial(),
                label = "telemetry.ctx.fill",
            )
            TelemetryPill(
                label = data.contextLabel,
                onClick = onOpenDetails,
                attention = data.contextLevel == KitTelemetryLevel.Critical,
                warning = data.contextLevel == KitTelemetryLevel.Warning,
                leading = {
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(colors.surface3),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animFrac)
                                .height(5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(contextColor),
                        )
                    }
                },
            )
        }

        data.speedLabel?.let { speed ->
            TelemetryPill(
                label = speed,
                icon = KitIcons.speed,
                accent = data.running,
                onClick = onOpenDetails,
            )
        }

        data.tokensLabel?.let { tokens ->
            TelemetryPill(
                label = tokens,
                icon = KitIcons.layers,
                onClick = onOpenDetails,
            )
        }

        data.timingLabel?.let { timing ->
            TelemetryPill(
                label = timing,
                icon = KitIcons.clock,
                onClick = onOpenDetails,
            )
        }

        data.costLabel?.let { cost ->
            TelemetryPill(
                label = cost,
                onClick = onOpenDetails,
            )
        }

        data.branchLabel?.let { branch ->
            TelemetryPill(
                label = branch,
                icon = KitIcons.branch,
                subtle = true,
                onClick = onOpenDetails,
            )
        }

        AnimatedVisibility(
            visible = data.showCompact && onCompact != null && data.compactLabel.isNotEmpty(),
            enter = fadeIn(KitMotion.specs.effectsFast()) + scaleIn(KitMotion.specs.expressiveSpatialFast(), initialScale = 0.86f),
            exit = fadeOut(KitMotion.specs.effectsFast()) + scaleOut(KitMotion.specs.expressiveSpatialFast(), targetScale = 0.86f),
        ) {
            TelemetryPill(
                label = data.compactLabel,
                icon = KitIcons.layers,
                attention = data.contextLevel == KitTelemetryLevel.Critical,
                accent = data.contextLevel != KitTelemetryLevel.Critical,
                onClick = onCompact ?: onOpenDetails,
            )
        }

        if (onOpenQuotas != null && !quotasLabel.isNullOrBlank()) {
            TelemetryPill(
                label = quotasLabel,
                icon = KitIcons.sparkle,
                subtle = true,
                onClick = onOpenQuotas,
            )
        }
    }
}

/**
 * Detailed breakdown card rendered inside the chat Context / Live Telemetry bottom sheet.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
public fun KitSessionTelemetryPanel(
    metrics: List<KitTelemetryMetricUi>,
    modifier: Modifier = Modifier,
    compactHint: String? = null,
    compactActionLabel: String? = null,
    onCompact: (() -> Unit)? = null,
) {
    if (metrics.isEmpty() && (onCompact == null || compactActionLabel.isNullOrBlank())) return
    val colors = LocalKitColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = LocalKitTokens.current.gutter.dp, vertical = Space.S2.dp),
        verticalArrangement = Arrangement.spacedBy(Space.S2.dp),
    ) {
        if (metrics.isNotEmpty()) {
            KitSurfacePanel(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(Space.S2.dp),
                ) {
                    metrics.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Space.S2.dp),
                        ) {
                            pair.forEach { metric ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            when {
                                                metric.attention -> colors.attentionSurface
                                                metric.emphasize -> colors.accent.copy(alpha = 0.1f)
                                                else -> colors.surface2
                                            }
                                        )
                                        .padding(horizontal = Space.S3.dp, vertical = Space.S2.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    KitText(
                                        text = metric.label,
                                        role = TypeRole.Caption,
                                        tone = TextTone.Tertiary,
                                        maxLines = 1,
                                    )
                                    KitText(
                                        text = metric.value,
                                        role = TypeRole.Secondary,
                                        tone =
                                            when {
                                                metric.attention -> TextTone.Attention
                                                metric.emphasize -> TextTone.Accent
                                                else -> TextTone.Primary
                                            },
                                        tabular = true,
                                        maxLines = 1,
                                    )
                                }
                            }
                            if (pair.size == 1) {
                                Box(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
        if (onCompact != null && !compactActionLabel.isNullOrBlank()) {
            if (!compactHint.isNullOrBlank()) {
                KitText(compactHint, role = TypeRole.Caption, tone = TextTone.Secondary)
            }
            KitButton(
                label = compactActionLabel,
                onClick = onCompact,
                role = KitButtonRole.Secondary,
                icon = KitIcons.layers,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun rememberTelemetryPulseAlpha(running: Boolean): Float {
    val ambient = KitMotion.state.ambientLoops
    if (!running || !ambient) return 1f
    val transition = rememberInfiniteTransition(label = "telemetry.live.pulse")
    val value by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = KitMotion.specs.lap(PULSE_MS),
        label = "telemetry.live.pulse.alpha",
    )
    return value
}

@Composable
private fun TelemetryPill(
    label: String,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    accent: Boolean = false,
    warning: Boolean = false,
    attention: Boolean = false,
    subtle: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
) {
    val colors = LocalKitColors.current
    val bg =
        when {
            attention -> colors.attentionSurface
            warning -> colors.attentionSurface.copy(alpha = 0.72f)
            accent -> colors.accent.copy(alpha = 0.14f)
            subtle -> colors.surface1
            else -> colors.surface2
        }
    val tone =
        when {
            attention || warning -> TextTone.Attention
            accent -> TextTone.Accent
            subtle -> TextTone.Tertiary
            else -> TextTone.Secondary
        }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .clickable(onClick = onClick)
            .semantics {
                role = Role.Button
                contentDescription = label
            }
            .padding(horizontal = 9.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
        } else if (icon != null) {
            KitIcon(icon = icon, size = KitIconSize.Tiny, tone = tone)
        }
        KitText(
            text = label,
            role = TypeRole.Caption,
            tone = tone,
            maxLines = 1,
            tabular = true,
        )
    }
}

private const val PULSE_MS: Int = 1100
