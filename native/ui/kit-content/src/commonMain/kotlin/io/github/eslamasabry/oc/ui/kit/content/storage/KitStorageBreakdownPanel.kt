package io.github.eslamasabry.oc.ui.kit.content.storage

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.eslamasabry.oc.ui.design.tokens.Space
import io.github.eslamasabry.oc.ui.design.type.TextTone
import io.github.eslamasabry.oc.ui.design.type.TypeRole
import io.github.eslamasabry.oc.ui.kit.KitText
import io.github.eslamasabry.oc.ui.kit.foundation.KitSurfacePanel
import io.github.eslamasabry.oc.ui.kit.icon.KitIcon
import io.github.eslamasabry.oc.ui.kit.icon.KitIconSize
import io.github.eslamasabry.oc.ui.kit.icon.KitIcons
import io.github.eslamasabry.oc.ui.kit.motion.KitMotion
import io.github.eslamasabry.oc.ui.kit.row.KitSectionLabel
import io.github.eslamasabry.oc.ui.kit.status.KitStatusTag
import io.github.eslamasabry.oc.ui.kit.status.KitStatusTagTone
import io.github.eslamasabry.oc.ui.kit.theme.KitColors
import io.github.eslamasabry.oc.ui.kit.theme.LocalKitColors
import io.github.eslamasabry.oc.ui.kit.theme.LocalKitTokens
import kotlin.math.roundToInt

/** One proportional slice inside [KitStorageBreakdownPanel]. */
@Immutable
public data class KitStorageSliceUi(
    val id: String,
    val label: String,
    val sizeLabel: String,
    val bytes: Long,
    val fraction: Float,
    val detail: String,
    val protected: Boolean,
    val colorIndex: Int,
)

/** One largest-folder entry for detailed "what's consuming how much" inspection. */
@Immutable
public data class KitStoragePathUi(
    val label: String,
    val path: String,
    val sizeLabel: String,
    val fraction: Float,
)

/**
 * Material 3 Expressive visual storage breakdown dashboard:
 * - Total hero card with an animated multi-segment proportional stacked bar
 * - Color-coded percentage legend pills
 * - Largest-first category cards with animated bars and Protected / Cleanable status tags
 * - Optional largest folders list
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
public fun KitStorageBreakdownPanel(
    title: String,
    subtitle: String,
    totalLabel: String,
    slices: List<KitStorageSliceUi>,
    protectedLabel: String,
    cleanableLabel: String,
    shareFormatter: (Int) -> String,
    modifier: Modifier = Modifier,
    topPathsTitle: String? = null,
    topPaths: List<KitStoragePathUi> = emptyList(),
) {
    val colors = LocalKitColors.current
    val gutter = LocalKitTokens.current.gutter.dp
    val sorted = slices.sortedByDescending { it.bytes }
    val nonZero = sorted.filter { it.bytes > 0L && it.fraction > 0f }

    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = gutter),
        verticalArrangement = Arrangement.spacedBy(Space.S3.dp),
    ) {
        KitSurfacePanel(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(Space.S3.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(Space.S2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            KitIcon(KitIcons.storage, size = KitIconSize.Medium, tone = TextTone.Accent)
                        }
                        Column(Modifier.weight(1f)) {
                            KitText(title, role = TypeRole.Headline, tone = TextTone.Primary, maxLines = 1)
                            KitText(subtitle, role = TypeRole.Caption, tone = TextTone.Secondary, maxLines = 2)
                        }
                    }
                    KitText(totalLabel, role = TypeRole.Title, tone = TextTone.Primary, tabular = true)
                }

                // Multi-segment expressive stacked bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.surface3),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    nonZero.forEach { slice ->
                        val weight by animateFloatAsState(
                            targetValue = slice.fraction.coerceIn(0.01f, 1f),
                            animationSpec = KitMotion.specs.expressiveSpatial(),
                            label = "storage.seg.${slice.id}",
                        )
                        Box(
                            modifier = Modifier
                                .weight(weight)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(3.dp))
                                .background(sliceColor(colors, slice.colorIndex)),
                        )
                    }
                }

                // Color-coded legend pills with exact shares
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(Space.S2.dp),
                    verticalArrangement = Arrangement.spacedBy(Space.S1.dp),
                ) {
                    sorted.forEach { slice ->
                        val pct = (slice.fraction.coerceIn(0f, 1f) * 100f).roundToInt()
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(colors.surface2)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(sliceColor(colors, slice.colorIndex)),
                            )
                            KitText(
                                text = "${slice.label} ${shareFormatter(pct)}",
                                role = TypeRole.Caption,
                                tone = TextTone.Secondary,
                                tabular = true,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Largest-first category cards
        Column(verticalArrangement = Arrangement.spacedBy(Space.S2.dp)) {
            sorted.forEach { slice ->
                val pct = (slice.fraction.coerceIn(0f, 1f) * 100f).roundToInt()
                val animFrac by animateFloatAsState(
                    targetValue = slice.fraction.coerceIn(0f, 1f),
                    animationSpec = KitMotion.specs.expressiveSpatial(),
                    label = "storage.bar.${slice.id}",
                )
                val barColor = sliceColor(colors, slice.colorIndex)
                KitSurfacePanel(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(Space.S2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(Space.S2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(barColor),
                                )
                                KitText(slice.label, role = TypeRole.RowTitle, tone = TextTone.Primary, maxLines = 1)
                                KitStatusTag(
                                    label = if (slice.protected) protectedLabel else cleanableLabel,
                                    tone = if (slice.protected) KitStatusTagTone.Done else KitStatusTagTone.Running,
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(Space.S2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                KitText(
                                    text = shareFormatter(pct),
                                    role = TypeRole.Caption,
                                    tone = TextTone.Tertiary,
                                    tabular = true,
                                )
                                KitText(
                                    text = slice.sizeLabel,
                                    role = TypeRole.Secondary,
                                    tone = TextTone.Primary,
                                    tabular = true,
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(colors.surface3),
                        ) {
                            if (animFrac > 0f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animFrac)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(50))
                                        .background(barColor),
                                )
                            }
                        }

                        KitText(
                            text = slice.detail,
                            role = TypeRole.Caption,
                            tone = TextTone.Secondary,
                            maxLines = 2,
                        )
                    }
                }
            }
        }

        if (topPaths.isNotEmpty() && !topPathsTitle.isNullOrBlank()) {
            KitSectionLabel(text = topPathsTitle, margin = 0.dp)
            KitSurfacePanel(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(Space.S2.dp)) {
                    topPaths.forEach { entry ->
                        val frac by animateFloatAsState(
                            targetValue = entry.fraction.coerceIn(0f, 1f),
                            animationSpec = KitMotion.specs.expressiveSpatial(),
                            label = "storage.path.${entry.label}",
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                KitText(
                                    text = entry.label,
                                    role = TypeRole.Secondary,
                                    tone = TextTone.Primary,
                                    maxLines = 1,
                                    modifier = Modifier.weight(1f),
                                )
                                KitText(
                                    text = entry.sizeLabel,
                                    role = TypeRole.Caption,
                                    tone = TextTone.Secondary,
                                    tabular = true,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(colors.surface3),
                            ) {
                                if (frac > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(frac)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(50))
                                            .background(colors.accent.copy(alpha = 0.78f)),
                                    )
                                }
                            }
                            KitText(
                                text = entry.path,
                                role = TypeRole.Caption,
                                tone = TextTone.Tertiary,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun sliceColor(colors: KitColors, index: Int): Color =
    when (index.mod(6)) {
        0 -> colors.accent
        1 -> colors.partner
        2 -> colors.success
        3 -> colors.attention
        4 -> colors.codeType
        else -> colors.codeString
    }
