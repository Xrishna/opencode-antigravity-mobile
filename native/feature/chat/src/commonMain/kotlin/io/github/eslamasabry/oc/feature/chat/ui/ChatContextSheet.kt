package io.github.eslamasabry.oc.feature.chat.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import io.github.eslamasabry.oc.core.common.text.Numbers
import io.github.eslamasabry.oc.engine.transcript.turnfacts.ContextLevel
import io.github.eslamasabry.oc.engine.transcript.turnfacts.ReplyTiming
import io.github.eslamasabry.oc.feature.chat.presentation.ContextUi
import io.github.eslamasabry.oc.feature.chat.presentation.TurnFactsUi
import io.github.eslamasabry.oc.ui.design.tokens.Space
import io.github.eslamasabry.oc.ui.design.type.TextTone
import io.github.eslamasabry.oc.ui.design.type.TypeRole
import io.github.eslamasabry.oc.ui.kit.KitText
import io.github.eslamasabry.oc.ui.kit.content.chat.KitChatTelemetryStrip
import io.github.eslamasabry.oc.ui.kit.content.chat.KitChatTelemetryUi
import io.github.eslamasabry.oc.ui.kit.content.chat.KitSessionTelemetryPanel
import io.github.eslamasabry.oc.ui.kit.content.chat.KitTelemetryLevel
import io.github.eslamasabry.oc.ui.kit.content.chat.KitTelemetryMetricUi
import io.github.eslamasabry.oc.ui.kit.modal.KitSheet
import io.github.eslamasabry.oc.ui.kit.row.KitRow
import io.github.eslamasabry.oc.ui.kit.row.KitRowTrailing
import io.github.eslamasabry.oc.ui.kit.row.KitSectionLabel
import io.github.eslamasabry.oc.ui.kitchat.turn.KitContextLevel
import io.github.eslamasabry.oc.ui.words.res.Res
import io.github.eslamasabry.oc.ui.words.res.antigravityTabTitle
import io.github.eslamasabry.oc.ui.words.res.e7SharedAccumulatedCostReportedByServer
import io.github.eslamasabry.oc.ui.words.res.e7SharedSessionTokensReportedByServer
import io.github.eslamasabry.oc.ui.words.res.e7SharedSessionTotals
import io.github.eslamasabry.oc.ui.words.res.historyLoadedCost
import io.github.eslamasabry.oc.ui.words.res.historyServerTotalsNote
import io.github.eslamasabry.oc.ui.words.res.kitContextSheetTitle
import io.github.eslamasabry.oc.ui.words.res.sessionContextTokens
import io.github.eslamasabry.oc.ui.words.res.telemetrySheetCacheHit
import io.github.eslamasabry.oc.ui.words.res.telemetrySheetCacheRead
import io.github.eslamasabry.oc.ui.words.res.telemetrySheetCacheWrite
import io.github.eslamasabry.oc.ui.words.res.telemetrySheetCompactAction
import io.github.eslamasabry.oc.ui.words.res.telemetrySheetCompactHint
import io.github.eslamasabry.oc.ui.words.res.telemetrySheetInput
import io.github.eslamasabry.oc.ui.words.res.telemetrySheetLastTotal
import io.github.eslamasabry.oc.ui.words.res.telemetrySheetOutput
import io.github.eslamasabry.oc.ui.words.res.telemetrySheetReasoning
import io.github.eslamasabry.oc.ui.words.res.telemetrySheetSpeed
import io.github.eslamasabry.oc.ui.words.res.telemetrySheetSpeedValue
import io.github.eslamasabry.oc.ui.words.res.telemetrySheetTitle
import io.github.eslamasabry.oc.ui.words.res.telemetrySheetTtft
import io.github.eslamasabry.oc.ui.words.res.telemetrySheetTurns
import io.github.eslamasabry.oc.ui.words.res.telemetrySheetTurnsValue
import io.github.eslamasabry.oc.ui.words.res.telemetryStripCompact
import io.github.eslamasabry.oc.ui.words.res.telemetryStripContext
import io.github.eslamasabry.oc.ui.words.res.telemetryStripContextDetailed
import io.github.eslamasabry.oc.ui.words.res.telemetryStripElapsed
import io.github.eslamasabry.oc.ui.words.res.telemetryStripLive
import io.github.eslamasabry.oc.ui.words.res.telemetryStripSpeed
import io.github.eslamasabry.oc.ui.words.res.telemetryStripTokens
import io.github.eslamasabry.oc.ui.words.res.telemetryStripTtft
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource

internal fun ContextLevel.toKit(): KitContextLevel =
    when (this) {
        ContextLevel.Calm -> KitContextLevel.Calm
        ContextLevel.Warning -> KitContextLevel.Warning
        ContextLevel.Full -> KitContextLevel.Full
    }

/**
 * C4: what the sheet says about the conversation's totals. The server's figures cover the whole conversation; the
 * loaded cost covers the messages on the phone (Flutter `historyLoadedCost`, `historyServerTotalsNote`).
 */
internal class ContextTotals(val serverCost: Double?, val serverTokens: Long?, val loadedCost: Double) {
    val reportedByServer: Boolean
        get() = serverCost != null || serverTokens != null

    /** The one cost to show: the server's, else the loaded sum; null when there is nothing worth saying. */
    val cost: Double?
        get() = (serverCost ?: loadedCost).takeIf { it > 0.0 }
}

/**
 * Live telemetry strip shown directly above the composer in active chats.
 * Collects [facts.clock.nowMs] strictly inside this small composable so 1 Hz ticking while running
 * never triggers recomposition of the transcript list above.
 */
@Composable
internal fun ChatLiveTelemetryStrip(
    facts: TurnFactsUi,
    totals: ContextTotals?,
    running: Boolean,
    branch: String?,
    onOpenDetails: () -> Unit,
    onCompact: (() -> Unit)?,
    onOpenQuotas: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val nowMs by facts.clock.nowMs.collectAsState()
    val ctx = facts.context
    val lastTiming = latestTiming(facts)
    val speed = computeTokPerSec(ctx, lastTiming)
    val elapsedMs =
        if (running) facts.runStartedAtMs?.let { started -> (nowMs - started).coerceAtLeast(0L) }
        else null
    val contextLabel =
        if (ctx != null) {
            val limit = ctx.sheet.contextLimit
            if (limit != null && limit > 0L) {
                stringResource(
                    Res.string.telemetryStripContextDetailed,
                    ctx.percent,
                    compactTokens(ctx.sheet.contextTokens),
                    compactTokens(limit),
                )
            } else {
                stringResource(Res.string.telemetryStripContext, ctx.percent)
            }
        } else null
    val tokensLabel =
        ctx?.sheet?.tokens?.takeIf { it.total > 0L }?.let { t ->
            stringResource(
                Res.string.telemetryStripTokens,
                compactTokens(t.input + t.cacheRead + t.cacheWrite),
                compactTokens(t.output + t.reasoning),
            )
        }
    val speedLabel = speed?.let { stringResource(Res.string.telemetryStripSpeed, Numbers.decimal(it, 1)) }
    val timingLabel =
        when {
            elapsedMs != null -> stringResource(Res.string.telemetryStripElapsed, formatDuration(elapsedMs))
            lastTiming?.firstTokenMs != null ->
                stringResource(Res.string.telemetryStripTtft, formatDuration(lastTiming.firstTokenMs))
            lastTiming?.serverFirstTokenMs != null ->
                stringResource(Res.string.telemetryStripTtft, formatDuration(lastTiming.serverFirstTokenMs))
            lastTiming != null && lastTiming.totalMs > 0L ->
                stringResource(Res.string.telemetryStripElapsed, formatDuration(lastTiming.totalMs))
            else -> null
        }
    val costLabel =
        totals?.cost?.let { cost ->
            "$" + Numbers.decimal(cost, if (cost >= 1.0) 2 else 3)
        }
    val level =
        when (ctx?.level) {
            ContextLevel.Full -> KitTelemetryLevel.Critical
            ContextLevel.Warning -> KitTelemetryLevel.Warning
            else -> KitTelemetryLevel.Calm
        }
    val showCompact = !running && onCompact != null && (ctx?.percent ?: 0) >= 80

    KitChatTelemetryStrip(
        data =
            KitChatTelemetryUi(
                running = running,
                liveLabel = stringResource(Res.string.telemetryStripLive),
                contextPercent = ctx?.percent,
                contextLabel = contextLabel,
                contextLevel = level,
                speedLabel = speedLabel,
                tokensLabel = tokensLabel,
                timingLabel = timingLabel,
                costLabel = costLabel,
                branchLabel = branch?.takeIf { it.isNotBlank() },
                showCompact = showCompact,
                compactLabel = stringResource(Res.string.telemetryStripCompact),
            ),
        onOpenDetails = onOpenDetails,
        onCompact = onCompact,
        onOpenQuotas = onOpenQuotas,
        quotasLabel = stringResource(Res.string.antigravityTabTitle),
        modifier = modifier.testTag("chat-telemetry-strip"),
    )
}

/** The bar or `/telemetry` opens the context-window summary plus live token, speed, cache, and cost telemetry. */
@Composable
internal fun ChatContextSheet(
    context: ContextUi?,
    visible: Boolean,
    totals: ContextTotals? = null,
    facts: TurnFactsUi? = null,
    running: Boolean = false,
    onCompact: (() -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    val lastTiming = facts?.let(::latestTiming)
    val hasTelemetry =
        context != null ||
            totals?.cost != null ||
            totals?.serverTokens != null ||
            lastTiming != null
    KitSheet(
        visible = visible && hasTelemetry,
        onDismissRequest = onDismiss,
        title =
            stringResource(
                if (context?.sheet?.contextLimit != null) Res.string.kitContextSheetTitle
                else Res.string.telemetrySheetTitle
            ),
    ) {
        if (context != null) {
            val limit = context.sheet.contextLimit
            if (limit != null) {
                io.github.eslamasabry.oc.ui.kitchat.turn.KitContextSheet(
                    tokens = context.sheet.contextTokens,
                    limit = limit,
                    modelName = context.sheet.modelId.orEmpty(),
                    percent = context.percent,
                    level = context.level.toKit(),
                )
            }
        }
        val metrics = buildTelemetryMetrics(context, lastTiming)
        val highContext = (context?.percent ?: 0) >= 75
        KitSessionTelemetryPanel(
            metrics = metrics,
            compactHint = if (highContext && onCompact != null && !running) stringResource(Res.string.telemetrySheetCompactHint) else null,
            compactActionLabel = if (onCompact != null && !running) stringResource(Res.string.telemetrySheetCompactAction) else null,
            onCompact = if (onCompact != null && !running) {
                {
                    onDismiss()
                    onCompact()
                }
            } else null,
        )
        ContextTotalsRows(totals)
    }
}

@Composable
private fun buildTelemetryMetrics(
    context: ContextUi?,
    lastTiming: ReplyTiming?,
): List<KitTelemetryMetricUi> {
    val out = mutableListOf<KitTelemetryMetricUi>()
    val tokens = context?.sheet?.tokens
    val speed = computeTokPerSec(context, lastTiming)
    if (speed != null) {
        out +=
            KitTelemetryMetricUi(
                label = stringResource(Res.string.telemetrySheetSpeed),
                value = stringResource(Res.string.telemetrySheetSpeedValue, Numbers.decimal(speed, 1)),
                emphasize = true,
            )
    }
    val ttftMs = lastTiming?.firstTokenMs ?: lastTiming?.serverFirstTokenMs
    if (ttftMs != null) {
        out +=
            KitTelemetryMetricUi(
                label = stringResource(Res.string.telemetrySheetTtft),
                value = formatDuration(ttftMs),
            )
    }
    if (lastTiming != null && lastTiming.totalMs > 0L) {
        out +=
            KitTelemetryMetricUi(
                label = stringResource(Res.string.telemetrySheetLastTotal),
                value = formatDuration(lastTiming.totalMs),
            )
    }
    if (tokens != null && tokens.total > 0L) {
        out +=
            KitTelemetryMetricUi(
                label = stringResource(Res.string.telemetrySheetInput),
                value = Numbers.format(tokens.input),
            )
        out +=
            KitTelemetryMetricUi(
                label = stringResource(Res.string.telemetrySheetOutput),
                value = Numbers.format(tokens.output),
            )
        if (tokens.reasoning > 0L) {
            out +=
                KitTelemetryMetricUi(
                    label = stringResource(Res.string.telemetrySheetReasoning),
                    value = Numbers.format(tokens.reasoning),
                )
        }
        if (tokens.cacheRead > 0L) {
            out +=
                KitTelemetryMetricUi(
                    label = stringResource(Res.string.telemetrySheetCacheRead),
                    value = Numbers.format(tokens.cacheRead),
                )
        }
        if (tokens.cacheWrite > 0L) {
            out +=
                KitTelemetryMetricUi(
                    label = stringResource(Res.string.telemetrySheetCacheWrite),
                    value = Numbers.format(tokens.cacheWrite),
                )
        }
        val promptDenominator = tokens.input + tokens.cacheRead + tokens.cacheWrite
        if (promptDenominator > 0L && (tokens.cacheRead > 0L || tokens.cacheWrite > 0L)) {
            val hitPct = ((tokens.cacheRead.toDouble() / promptDenominator.toDouble()) * 100.0).roundToInt()
            out +=
                KitTelemetryMetricUi(
                    label = stringResource(Res.string.telemetrySheetCacheHit),
                    value = "$hitPct%",
                    emphasize = hitPct >= 50,
                )
        }
    }
    if (context != null && (context.sheet.userMessages > 0 || context.sheet.assistantMessages > 0)) {
        out +=
            KitTelemetryMetricUi(
                label = stringResource(Res.string.telemetrySheetTurns),
                value = stringResource(
                    Res.string.telemetrySheetTurnsValue,
                    context.sheet.userMessages,
                    context.sheet.assistantMessages,
                ),
            )
    }
    return out
}

@Composable
private fun ContextTotalsRows(totals: ContextTotals?) {
    if (totals == null) return
    val cost = totals.cost
    if (cost == null && totals.serverTokens == null) return
    KitSectionLabel(stringResource(Res.string.e7SharedSessionTotals), Modifier.testTag("chat-context-totals"))
    if (cost != null)
        KitRow(
            title =
                stringResource(
                    if (totals.serverCost != null) Res.string.e7SharedAccumulatedCostReportedByServer
                    else Res.string.historyLoadedCost
                ),
            trailing = KitRowTrailing.Value("$" + Numbers.decimal(cost, 4), chevron = false),
            modifier = Modifier.testTag("chat-context-cost"),
        )
    totals.serverTokens?.let {
        KitRow(
            title = stringResource(Res.string.e7SharedSessionTokensReportedByServer),
            trailing = KitRowTrailing.Value(stringResource(Res.string.sessionContextTokens, Numbers.format(it)), chevron = false),
            modifier = Modifier.testTag("chat-context-server-tokens"),
        )
    }
    if (totals.reportedByServer)
        KitText(
            stringResource(Res.string.historyServerTotalsNote),
            role = TypeRole.Caption,
            tone = TextTone.Secondary,
            modifier = Modifier.padding(horizontal = Space.S4.dp),
        )
}

private fun latestTiming(facts: TurnFactsUi): ReplyTiming? =
    facts.results.values.mapNotNull { it.timing }.maxByOrNull { it.finishedAtMs }

private fun computeTokPerSec(context: ContextUi?, timing: ReplyTiming?): Double? {
    val tokens = context?.sheet?.tokens ?: return null
    val generated = tokens.output + tokens.reasoning
    if (generated <= 0L || timing == null) return null
    val ttft = timing.firstTokenMs ?: timing.serverFirstTokenMs ?: 0L
    val genMs = (timing.totalMs - ttft).takeIf { it >= 250L } ?: timing.totalMs
    if (genMs < 250L) return null
    val rate = generated.toDouble() / (genMs.toDouble() / 1000.0)
    return rate.takeIf { it.isFinite() && it in 0.1..5000.0 }
}

private fun compactTokens(count: Long): String =
    when {
        count >= 1_000_000L -> Numbers.decimal(count / 1_000_000.0, 1) + "M"
        count >= 1_000L -> Numbers.decimal(count / 1_000.0, 1) + "k"
        else -> count.toString()
    }

private fun formatDuration(ms: Long): String {
    val totalSec = (ms / 1000.0).coerceAtLeast(0.0)
    return when {
        totalSec < 10.0 -> Numbers.decimal(totalSec, 1) + "s"
        totalSec < 60.0 -> "${totalSec.roundToInt()}s"
        else -> {
            val mins = (totalSec / 60.0).toInt()
            val secs = (totalSec % 60.0).toInt()
            "${mins}m ${secs}s"
        }
    }
}
