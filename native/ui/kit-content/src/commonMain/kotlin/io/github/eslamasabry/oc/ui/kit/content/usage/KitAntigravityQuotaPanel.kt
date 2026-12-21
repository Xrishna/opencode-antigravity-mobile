package io.github.eslamasabry.oc.ui.kit.content.usage

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import io.github.eslamasabry.oc.ui.design.tokens.Space
import io.github.eslamasabry.oc.ui.design.type.TextTone
import io.github.eslamasabry.oc.ui.design.type.TypeRole
import io.github.eslamasabry.oc.ui.kit.KitButton
import io.github.eslamasabry.oc.ui.kit.KitButtonRole
import io.github.eslamasabry.oc.ui.kit.KitText
import io.github.eslamasabry.oc.ui.kit.action.KitIconButton
import io.github.eslamasabry.oc.ui.kit.foundation.KitEnabled
import io.github.eslamasabry.oc.ui.kit.foundation.KitSurfacePanel
import io.github.eslamasabry.oc.ui.kit.icon.KitIcon
import io.github.eslamasabry.oc.ui.kit.icon.KitIconSize
import io.github.eslamasabry.oc.ui.kit.icon.KitIcons
import io.github.eslamasabry.oc.ui.kit.motion.KitMotion
import io.github.eslamasabry.oc.ui.kit.motion.lap
import io.github.eslamasabry.oc.ui.kit.row.KitSectionLabel
import io.github.eslamasabry.oc.ui.kit.status.KitStatusTag
import io.github.eslamasabry.oc.ui.kit.status.KitStatusTagTone
import io.github.eslamasabry.oc.ui.kit.theme.LocalKitColors
import io.github.eslamasabry.oc.ui.kit.theme.LocalKitTokens

/** Summary hero metadata for the Antigravity Desktop-style usage panel. */
@Immutable
public data class KitQuotaHeroUi(
    val planLabel: String,
    val accountDisplay: String? = null,
    val promptCreditsText: String? = null,
    val flowCreditsText: String? = null,
    val updatedText: String? = null,
    val modelCount: Int = 0,
    val groupCount: Int = 0,
    val lowestRemainingPercent: Int? = null,
)

/** One per-model quota card inside [KitAntigravityQuotaPanel]. */
@Immutable
public data class KitQuotaModelCardUi(
    val id: String,
    val displayName: String,
    val groupName: String,
    val remainingPercent: Int,
    val windowLabel: String,
    val resetText: String,
    val exactResetText: String? = null,
    val disabled: Boolean = false,
    val sharedPool: Boolean = false,
    val weeklyRemainingPercent: Int? = null,
    val weeklyResetText: String? = null,
    val description: String? = null,
)

/**
 * Material 3 Expressive per-model usage & quota dashboard styled after Antigravity Desktop.
 * Uses expressive spatial springs, wavy progress bars (ambient loop strictly gated on
 * [KitMotion.state.ambientLoops]), expandable 5h/weekly detail panels, and zero raw animation specs.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
public fun KitAntigravityQuotaPanel(
    hero: KitQuotaHeroUi?,
    models: List<KitQuotaModelCardUi>,
    refreshing: Boolean,
    title: String,
    subtitle: String,
    refreshLabel: String,
    emptyTitle: String,
    emptyBody: String,
    sharedPoolLabel: String,
    dedicatedPoolLabel: String,
    disabledLabel: String,
    weeklyLabel: String,
    modelsCountLabel: String,
    groupsCountLabel: String,
    lowestLeftLabel: String,
    expandLabel: String,
    collapseLabel: String,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenAgents: (() -> Unit)? = null,
    openAgentsLabel: String? = null,
) {
    val gutter = LocalKitTokens.current.gutter.dp
    val wavePhase = rememberQuotaWavePhase()

    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = gutter),
        verticalArrangement = Arrangement.spacedBy(Space.S3.dp),
    ) {
        HeroCard(
            hero = hero,
            refreshing = refreshing,
            title = title,
            subtitle = subtitle,
            refreshLabel = refreshLabel,
            modelsCountLabel = modelsCountLabel,
            groupsCountLabel = groupsCountLabel,
            lowestLeftLabel = lowestLeftLabel,
            onRefresh = onRefresh,
        )

        if (models.isEmpty()) {
            KitSurfacePanel(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(Space.S2.dp)) {
                    KitText(emptyTitle, role = TypeRole.Headline, tone = TextTone.Primary)
                    KitText(emptyBody, role = TypeRole.Secondary, tone = TextTone.Secondary)
                    Spacer(Modifier.height(Space.S1.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(Space.S2.dp),
                        verticalArrangement = Arrangement.spacedBy(Space.S2.dp),
                    ) {
                        KitButton(
                            label = refreshLabel,
                            onClick = onRefresh,
                            role = KitButtonRole.Primary,
                            icon = KitIcons.retry,
                            working = refreshing,
                            enabled = if (refreshing) KitEnabled.Disabled(refreshLabel) else KitEnabled.Enabled,
                        )
                        if (onOpenAgents != null && !openAgentsLabel.isNullOrBlank()) {
                            KitButton(
                                label = openAgentsLabel,
                                onClick = onOpenAgents,
                                role = KitButtonRole.Secondary,
                                icon = KitIcons.agent,
                            )
                        }
                    }
                }
            }
        } else {
            val grouped = remember(models) { models.groupBy { it.groupName.ifBlank { "Antigravity" } } }
            for ((groupName, groupModels) in grouped) {
                KitSectionLabel(text = groupName, margin = 0.dp)
                Column(verticalArrangement = Arrangement.spacedBy(Space.S2.dp)) {
                    for (model in groupModels) {
                        ModelQuotaCard(
                            model = model,
                            wavePhase = wavePhase,
                            sharedPoolLabel = sharedPoolLabel,
                            dedicatedPoolLabel = dedicatedPoolLabel,
                            disabledLabel = disabledLabel,
                            weeklyLabel = weeklyLabel,
                            expandLabel = expandLabel,
                            collapseLabel = collapseLabel,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun rememberQuotaWavePhase(): Float {
    val ambient = KitMotion.state.ambientLoops
    if (!ambient) return 0f
    val transition = rememberInfiniteTransition(label = "antigravity.quota.wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = KitMotion.specs.lap(WAVE_LAP_MS),
        label = "antigravity.quota.wave.phase",
    )
    return phase
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroCard(
    hero: KitQuotaHeroUi?,
    refreshing: Boolean,
    title: String,
    subtitle: String,
    refreshLabel: String,
    modelsCountLabel: String,
    groupsCountLabel: String,
    lowestLeftLabel: String,
    onRefresh: () -> Unit,
) {
    val colors = LocalKitColors.current
    KitSurfacePanel(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(Space.S3.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Space.S2.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        KitIcon(
                            icon = KitIcons.sparkle,
                            size = KitIconSize.Medium,
                            tone = TextTone.Accent,
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        KitText(title, role = TypeRole.Headline, tone = TextTone.Primary, maxLines = 1)
                        KitText(
                            hero?.accountDisplay ?: subtitle,
                            role = TypeRole.Secondary,
                            tone = TextTone.Secondary,
                            maxLines = 1,
                        )
                    }
                }
                KitIconButton(
                    icon = KitIcons.retry,
                    label = refreshLabel,
                    onClick = onRefresh,
                    working = refreshing,
                    enabled = if (refreshing) KitEnabled.Disabled(refreshLabel) else KitEnabled.Enabled,
                )
            }

            if (hero != null) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(Space.S2.dp),
                    verticalArrangement = Arrangement.spacedBy(Space.S2.dp),
                ) {
                    ExpressivePill(
                        label = hero.planLabel,
                        accent = true,
                    )
                    ExpressivePill(label = modelsCountLabel)
                    if (hero.groupCount > 0) ExpressivePill(label = groupsCountLabel)
                    hero.lowestRemainingPercent?.let {
                        ExpressivePill(label = lowestLeftLabel, attention = it <= 20)
                    }
                    hero.promptCreditsText?.let { ExpressivePill(label = it) }
                    hero.flowCreditsText?.let { ExpressivePill(label = it) }
                }
                hero.updatedText?.let {
                    KitText(it, role = TypeRole.Caption, tone = TextTone.Tertiary)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModelQuotaCard(
    model: KitQuotaModelCardUi,
    wavePhase: Float,
    sharedPoolLabel: String,
    dedicatedPoolLabel: String,
    disabledLabel: String,
    weeklyLabel: String,
    expandLabel: String,
    collapseLabel: String,
) {
    val colors = LocalKitColors.current
    var expanded by remember(model.id) { mutableStateOf(false) }
    val hasDetails =
        model.weeklyRemainingPercent != null ||
            !model.exactResetText.isNullOrBlank() ||
            !model.description.isNullOrBlank()
    val statusTone =
        when {
            model.disabled || model.remainingPercent <= 0 -> KitStatusTagTone.Failed
            model.remainingPercent <= 15 -> KitStatusTagTone.NeedsYou
            else -> KitStatusTagTone.Running
        }

    KitSurfacePanel(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(Space.S2.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Space.S1.dp)) {
                    KitText(model.displayName, role = TypeRole.RowTitle, tone = TextTone.Primary, maxLines = 2)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(Space.S2.dp),
                        verticalArrangement = Arrangement.spacedBy(Space.S1.dp),
                    ) {
                        KitStatusTag(
                            label = if (model.disabled) disabledLabel else model.windowLabel,
                            tone = statusTone,
                        )
                        ExpressivePill(
                            label = if (model.sharedPool) sharedPoolLabel else dedicatedPoolLabel,
                            subtle = true,
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Space.S1.dp),
                ) {
                    KitText(
                        text = "${model.remainingPercent.coerceIn(0, 100)}%",
                        role = TypeRole.Title,
                        tone = if (model.remainingPercent <= 15 || model.disabled) TextTone.Attention else TextTone.Primary,
                        tabular = true,
                    )
                    if (hasDetails) {
                        KitIconButton(
                            icon = if (expanded) KitIcons.chevronUp else KitIcons.chevronDown,
                            label = if (expanded) collapseLabel else expandLabel,
                            onClick = { expanded = !expanded },
                            size = 20,
                        )
                    }
                }
            }

            KitLimitBar(
                left = (model.remainingPercent / 100f).coerceIn(0f, 1f),
                evenLeft = null,
                semantics = "${model.displayName}, ${model.remainingPercent}% left, ${model.resetText}",
                wavy = !model.disabled && model.remainingPercent > 0,
                wavePhase = wavePhase,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KitText(model.resetText, role = TypeRole.Caption, tone = TextTone.Secondary, tabular = true)
                model.weeklyRemainingPercent?.let { weekly ->
                    KitText(
                        "$weeklyLabel: ${weekly.coerceIn(0, 100)}%",
                        role = TypeRole.Caption,
                        tone = if (weekly <= 15) TextTone.Attention else TextTone.Secondary,
                        tabular = true,
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded && hasDetails,
                enter = expandVertically(KitMotion.specs.expressiveSpatial()) + fadeIn(KitMotion.specs.effectsFast()),
                exit = shrinkVertically(KitMotion.specs.expressiveSpatial()) + fadeOut(KitMotion.specs.effectsFast()),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = Space.S2.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surface2)
                        .padding(Space.S3.dp),
                    verticalArrangement = Arrangement.spacedBy(Space.S2.dp),
                ) {
                    model.weeklyRemainingPercent?.let { weekly ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            KitText(weeklyLabel, role = TypeRole.Label, tone = TextTone.Secondary)
                            KitText(
                                "${weekly.coerceIn(0, 100)}%",
                                role = TypeRole.Secondary,
                                tone = if (weekly <= 15) TextTone.Attention else TextTone.Primary,
                                tabular = true,
                            )
                        }
                        KitLimitBar(
                            left = (weekly / 100f).coerceIn(0f, 1f),
                            evenLeft = null,
                            semantics = "$weeklyLabel ${weekly}% left",
                            compact = true,
                        )
                        model.weeklyResetText?.let {
                            KitText(it, role = TypeRole.Caption, tone = TextTone.Tertiary, tabular = true)
                        }
                    }
                    model.exactResetText?.let {
                        KitText(it, role = TypeRole.Caption, tone = TextTone.Secondary, tabular = true)
                    }
                    model.description?.let {
                        KitText(it, role = TypeRole.Caption, tone = TextTone.Tertiary)
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpressivePill(
    label: String,
    accent: Boolean = false,
    attention: Boolean = false,
    subtle: Boolean = false,
) {
    val colors = LocalKitColors.current
    val bg =
        when {
            attention -> colors.attentionSurface
            accent -> colors.accent.copy(alpha = 0.14f)
            subtle -> colors.surface2
            else -> colors.surface3
        }
    val tone =
        when {
            attention -> TextTone.Attention
            accent -> TextTone.Accent
            subtle -> TextTone.Tertiary
            else -> TextTone.Secondary
        }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        KitText(label, role = TypeRole.Caption, tone = tone, maxLines = 1, tabular = true)
    }
}

private const val WAVE_LAP_MS: Int = 2800
