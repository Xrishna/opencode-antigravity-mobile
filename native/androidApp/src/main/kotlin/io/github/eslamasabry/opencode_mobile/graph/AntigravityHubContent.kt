package io.github.eslamasabry.opencode_mobile.graph

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.eslamasabry.oc.core.common.AppDispatchers
import io.github.eslamasabry.oc.core.common.Outcome
import io.github.eslamasabry.oc.core.common.ids.ProfileId
import io.github.eslamasabry.oc.core.data.kv.PrefValue
import io.github.eslamasabry.oc.core.data.kv.bool
import io.github.eslamasabry.oc.engine.connection.ConnectionRegistry
import io.github.eslamasabry.oc.engine.integrations.usage.AntigravityQuotaSnapshot
import io.github.eslamasabry.oc.feature.agents.hub.PhoneAgents
import io.github.eslamasabry.oc.protocol.paseo.gateway.PaseoGateway
import io.github.eslamasabry.oc.ui.design.color.StatusTone
import io.github.eslamasabry.oc.ui.design.tokens.Space
import io.github.eslamasabry.oc.ui.design.type.TextTone
import io.github.eslamasabry.oc.ui.design.type.TypeRole
import io.github.eslamasabry.oc.ui.kit.KitAction
import io.github.eslamasabry.oc.ui.kit.KitButton
import io.github.eslamasabry.oc.ui.kit.KitButtonRole
import io.github.eslamasabry.oc.ui.kit.KitText
import io.github.eslamasabry.oc.ui.kit.content.storage.KitStorageBreakdownPanel
import io.github.eslamasabry.oc.ui.kit.content.storage.KitStorageSliceUi
import io.github.eslamasabry.oc.ui.kit.content.usage.KitAntigravityQuotaPanel
import io.github.eslamasabry.oc.ui.kit.content.usage.KitQuotaHeroUi
import io.github.eslamasabry.oc.ui.kit.content.usage.KitQuotaModelCardUi
import io.github.eslamasabry.oc.ui.kit.foundation.KitEnabled
import io.github.eslamasabry.oc.ui.kit.foundation.KitSurfacePanel
import io.github.eslamasabry.oc.ui.kit.icon.KitIcons
import io.github.eslamasabry.oc.ui.kit.modal.KitConfirm
import io.github.eslamasabry.oc.ui.kit.modal.KitConfirmKind
import io.github.eslamasabry.oc.ui.kit.modal.KitConfirmSpec
import io.github.eslamasabry.oc.ui.kit.modal.KitSheet
import io.github.eslamasabry.oc.ui.kit.modal.KitSheetHeight
import io.github.eslamasabry.oc.ui.kit.motion.KitRefresh
import io.github.eslamasabry.oc.ui.kit.row.KitIconSwitchRow
import io.github.eslamasabry.oc.ui.kit.row.KitRow
import io.github.eslamasabry.oc.ui.kit.row.KitRowGroup
import io.github.eslamasabry.oc.ui.kit.row.KitRowLeading
import io.github.eslamasabry.oc.ui.kit.row.KitRowTrailing
import io.github.eslamasabry.oc.ui.kit.row.KitSectionLabel
import io.github.eslamasabry.oc.ui.kit.state.KitNotice
import io.github.eslamasabry.oc.ui.kit.status.KitStatusLine
import io.github.eslamasabry.oc.ui.kit.theme.LocalKitTokens
import io.github.eslamasabry.oc.ui.routes.AgentsRoute
import io.github.eslamasabry.oc.ui.routes.AppNavigator
import io.github.eslamasabry.oc.ui.routes.LinuxRoute
import io.github.eslamasabry.oc.ui.words.res.Res
import io.github.eslamasabry.oc.ui.words.res.antigravityArtifactsClose
import io.github.eslamasabry.oc.ui.words.res.antigravityArtifactsEmpty
import io.github.eslamasabry.oc.ui.words.res.antigravityArtifactsRefresh
import io.github.eslamasabry.oc.ui.words.res.antigravityArtifactsSubtitle
import io.github.eslamasabry.oc.ui.words.res.antigravityArtifactsTitle
import io.github.eslamasabry.oc.ui.words.res.antigravityAutoContinueBody
import io.github.eslamasabry.oc.ui.words.res.antigravityAutoContinueTitle
import io.github.eslamasabry.oc.ui.words.res.antigravityCheckSignIn
import io.github.eslamasabry.oc.ui.words.res.antigravityClearLockRestart
import io.github.eslamasabry.oc.ui.words.res.antigravityCollapseDetails
import io.github.eslamasabry.oc.ui.words.res.antigravityControlsTitle
import io.github.eslamasabry.oc.ui.words.res.antigravityExpandDetails
import io.github.eslamasabry.oc.ui.words.res.antigravityFlowCredits
import io.github.eslamasabry.oc.ui.words.res.antigravityGroupsCount
import io.github.eslamasabry.oc.ui.words.res.antigravityHelperActionDone
import io.github.eslamasabry.oc.ui.words.res.antigravityHelperActionFailed
import io.github.eslamasabry.oc.ui.words.res.antigravityHelperStatusRunning
import io.github.eslamasabry.oc.ui.words.res.antigravityHelperStatusStopped
import io.github.eslamasabry.oc.ui.words.res.antigravityHelperStatusUnavailable
import io.github.eslamasabry.oc.ui.words.res.antigravityLowestLeft
import io.github.eslamasabry.oc.ui.words.res.antigravityModelsCount
import io.github.eslamasabry.oc.ui.words.res.antigravityOpenAgents
import io.github.eslamasabry.oc.ui.words.res.antigravityPromptCredits
import io.github.eslamasabry.oc.ui.words.res.antigravityQuickKillBody
import io.github.eslamasabry.oc.ui.words.res.antigravityQuickKillTitle
import io.github.eslamasabry.oc.ui.words.res.antigravityQuotaDisabled
import io.github.eslamasabry.oc.ui.words.res.antigravityQuotasEmptyBody
import io.github.eslamasabry.oc.ui.words.res.antigravityQuotasEmptyTitle
import io.github.eslamasabry.oc.ui.words.res.antigravityQuotasSubtitle
import io.github.eslamasabry.oc.ui.words.res.antigravityQuotasTitle
import io.github.eslamasabry.oc.ui.words.res.antigravityRefreshModels
import io.github.eslamasabry.oc.ui.words.res.antigravityRestartHelper
import io.github.eslamasabry.oc.ui.words.res.antigravitySharedPool
import io.github.eslamasabry.oc.ui.words.res.antigravityDedicatedPool
import io.github.eslamasabry.oc.ui.words.res.antigravityUpdatedJustNow
import io.github.eslamasabry.oc.ui.words.res.antigravityUpdatedMinutesAgo
import io.github.eslamasabry.oc.ui.words.res.antigravityWakeHelper
import io.github.eslamasabry.oc.ui.words.res.antigravityWeeklyWindow
import io.github.eslamasabry.oc.ui.words.res.appKillSwitchActionKill
import io.github.eslamasabry.oc.ui.words.res.appKillSwitchActionRestart
import io.github.eslamasabry.oc.ui.words.res.appKillSwitchConfirmBody
import io.github.eslamasabry.oc.ui.words.res.appKillSwitchConfirmTitle
import io.github.eslamasabry.oc.ui.words.res.appKillSwitchConsequenceKept
import io.github.eslamasabry.oc.ui.words.res.appKillSwitchConsequenceStops
import io.github.eslamasabry.oc.ui.words.res.s9LimitsNoReset
import io.github.eslamasabry.oc.ui.words.res.s9LimitsResetPassed
import io.github.eslamasabry.oc.ui.words.res.s9LimitsResetsAt
import io.github.eslamasabry.oc.ui.words.res.s9LimitsResetsIn
import io.github.eslamasabry.oc.ui.words.res.s9LimitsResetsUnderMinute
import io.github.eslamasabry.oc.ui.words.res.storageBreakdownCleanable
import io.github.eslamasabry.oc.ui.words.res.storageBreakdownProtected
import io.github.eslamasabry.oc.ui.words.res.storageBreakdownShare
import io.github.eslamasabry.oc.ui.words.res.storageOpenManager
import io.github.eslamasabry.oc.ui.words.res.storageQuickCardSubtitle
import io.github.eslamasabry.oc.ui.words.res.storageQuickCardTitle
import io.github.eslamasabry.oc.ui.words.res.storageQuickEmpty
import io.github.eslamasabry.oc.ui.words.res.storageQuickScan
import io.github.eslamasabry.opencode_mobile.BuiltinLinux
import kotlin.time.Instant
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource

internal const val ANTIGRAVITY_AUTO_CONTINUE_KEY: String = "oc.antigravity.autoContinue"
private val SAFE_ARTIFACT_PATH = Regex("^/home/oc/[A-Za-z0-9._/-]{1,220}$")

private data class ArtifactItem(
    val path: String,
    val name: String,
    val folder: String,
    val sizeBytes: Long,
)

private data class FolderUsageItem(
    val path: String,
    val label: String,
    val bytes: Long,
)

private enum class HelperStatus {
    Unavailable,
    Stopped,
    Running,
}

/**
 * Antigravity Desktop Control Center inside the Usage Hub:
 * 1. Expressive per-model quotas panel (Gemini, Claude/GPT, credits, plan tier, reset countdowns)
 * 2. Agent helper diagnostics & controls (wake, restart, clear stale lock, check agents, auto-continue)
 * 3. Read-only workspace Artifacts viewer (plans, walkthroughs, reports under Antigravity brain dir)
 * 4. Quick whole-app Kill Switch / Kill & Restart button
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AntigravityHubContent(
    app: Application,
    phoneUsage: PhoneUsageReader,
    phoneAgents: PhoneAgents,
    phoneHelper: AppLocalAgentHostStarter,
    stores: PreviewStores,
    registry: ConnectionRegistry,
    dispatchers: AppDispatchers,
    nav: AppNavigator,
    killSwitch: AppKillSwitch,
    timezone: String?,
    nowMs: Long,
) {
    val snapshot by phoneUsage.antigravitySnapshot.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val gutter = LocalKitTokens.current.gutter.dp

    var refreshing by remember { mutableStateOf(false) }
    var helperBusy by remember { mutableStateOf(false) }
    var helperStatus by remember { mutableStateOf(HelperStatus.Unavailable) }
    var helperNote by remember { mutableStateOf<Pair<String, StatusTone>?>(null) }
    var autoContinue by remember { mutableStateOf(true) }
    var artifacts by remember { mutableStateOf<List<ArtifactItem>>(emptyList()) }
    var scanningArtifacts by remember { mutableStateOf(false) }
    var topFolders by remember { mutableStateOf<List<FolderUsageItem>>(emptyList()) }
    var scanningStorage by remember { mutableStateOf(false) }
    var openedArtifact by remember { mutableStateOf<Pair<String, String>?>(null) }
    var killConfirmOpen by remember { mutableStateOf(false) }

    val doneMsg = stringResource(Res.string.antigravityHelperActionDone)
    val failMsg = stringResource(Res.string.antigravityHelperActionFailed)

    suspend fun loadHelperStatus() {
        val status =
            withContext(dispatchers.io) {
                runCatching {
                    val linux = BuiltinLinux.get(app)
                    if (!linux.installed) return@runCatching HelperStatus.Unavailable
                    val owner = (stores.prefs.get("oc.builtinServerOwner") as? PrefValue.Str)?.value
                    val running = owner != null && linux.agentHost.status(owner)["running"] == true
                    if (running) HelperStatus.Running else HelperStatus.Stopped
                }.getOrDefault(HelperStatus.Unavailable)
            }
        helperStatus = status
    }

    suspend fun loadArtifacts() {
        scanningArtifacts = true
        try {
            artifacts =
                withContext(dispatchers.io) {
                    runCatching {
                        val linux = BuiltinLinux.get(app)
                        if (!linux.installed) return@runCatching emptyList()
                        val script =
                            "find /home/oc/.oc-profiles /home/oc/.gemini -maxdepth 6 -type f " +
                                "\\( -name '*.md' -o -name '*.diff' \\) " +
                                "-path '*brain*' -printf '%s\\t%p\\n' 2>/dev/null | head -n 25"
                        val res = linux.run(script, timeoutSeconds = 10, logOutput = false)
                        if (res.exitCode != 0) return@runCatching emptyList()
                        res.output.lineSequence()
                            .mapNotNull { line ->
                                val parts = line.split('\t', limit = 2)
                                if (parts.size != 2) return@mapNotNull null
                                val size = parts[0].trim().toLongOrNull() ?: 0L
                                val path = parts[1].trim()
                                if (!SAFE_ARTIFACT_PATH.matches(path) || ".." in path) return@mapNotNull null
                                val name = path.substringAfterLast('/')
                                val folder = path.substringBeforeLast('/').substringAfterLast('/')
                                ArtifactItem(path, name, folder, size)
                            }
                            .toList()
                    }.getOrDefault(emptyList())
                }
        } finally {
            scanningArtifacts = false
        }
    }

    suspend fun loadTopFolders() {
        scanningStorage = true
        try {
            topFolders =
                withContext(dispatchers.io) {
                    runCatching {
                        val linux = BuiltinLinux.get(app)
                        if (!linux.installed) return@runCatching emptyList()
                        val script =
                            "du -sk -x /root/projects /root/.cache /root/.npm /home/oc/.cache " +
                                "/home/oc/.local /home/oc/.oc-profiles /opt /var/cache/apt /tmp " +
                                "2>/dev/null | sort -rn | head -n 8"
                        val res = linux.run(script, timeoutSeconds = 12, logOutput = false)
                        if (res.exitCode != 0 && res.output.isBlank()) return@runCatching emptyList()
                        res.output.lineSequence()
                            .mapNotNull { line ->
                                val parts = line.trim().split(Regex("\\s+"), limit = 2)
                                if (parts.size != 2) return@mapNotNull null
                                val kb = parts[0].toLongOrNull() ?: return@mapNotNull null
                                if (kb <= 0L) return@mapNotNull null
                                val path = parts[1].trim()
                                val label = path.substringAfterLast('/').ifBlank { path }
                                FolderUsageItem(path, label, kb * 1024L)
                            }
                            .toList()
                    }.getOrDefault(emptyList())
                }
        } finally {
            scanningStorage = false
        }
    }

    fun refreshAll() {
        if (refreshing) return
        refreshing = true
        scope.launch {
            try {
                loadHelperStatus()
                phoneUsage.refreshAntigravityQuotas()
                loadArtifacts()
                loadTopFolders()
            } finally {
                refreshing = false
            }
        }
    }

    fun findHelperProfileId(): ProfileId? {
        val rawOwner = (stores.prefs.get("oc.builtinServerOwner") as? PrefValue.Str)?.value
        val direct =
            stores.profiles.profiles.value.firstOrNull { profile ->
                val owned = (stores.prefs.get("oc.phoneAgentOwner.${profile.id.raw}") as? PrefValue.Str)?.value
                PhoneAgentRules.isHelperProfile(profile.id.raw, owned)
            }?.id
        return direct ?: rawOwner?.let(::ProfileId)
    }

    fun runHelperAction(block: suspend () -> Boolean) {
        if (helperBusy) return
        helperBusy = true
        helperNote = null
        scope.launch {
            try {
                val ok = block()
                loadHelperStatus()
                helperNote = (if (ok) doneMsg else failMsg) to (if (ok) StatusTone.Ok else StatusTone.Attention)
            } catch (_: Throwable) {
                helperNote = failMsg to StatusTone.Attention
            } finally {
                helperBusy = false
            }
        }
    }

    LaunchedEffect(Unit) {
        autoContinue = runCatching { stores.prefs.bool(ANTIGRAVITY_AUTO_CONTINUE_KEY) }.getOrNull() ?: true
        loadHelperStatus()
        if (snapshot == null) {
            refreshAll()
        } else {
            loadArtifacts()
            loadTopFolders()
        }
    }

    val hero = snapshot?.let { mapHero(it, nowMs) }
    val modelCards = snapshot?.let { mapModelCards(it, nowMs, timezone) }.orEmpty()

    KitRefresh(refreshing = refreshing, onRefresh = ::refreshAll, modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = Space.S3.dp, bottom = Space.S6.dp),
            verticalArrangement = Arrangement.spacedBy(Space.S3.dp),
        ) {
            item(key = "quotas") {
                KitAntigravityQuotaPanel(
                    hero = hero,
                    models = modelCards,
                    refreshing = refreshing,
                    title = stringResource(Res.string.antigravityQuotasTitle),
                    subtitle = stringResource(Res.string.antigravityQuotasSubtitle),
                    refreshLabel = stringResource(Res.string.antigravityRefreshModels),
                    emptyTitle = stringResource(Res.string.antigravityQuotasEmptyTitle),
                    emptyBody = stringResource(Res.string.antigravityQuotasEmptyBody),
                    sharedPoolLabel = stringResource(Res.string.antigravitySharedPool),
                    dedicatedPoolLabel = stringResource(Res.string.antigravityDedicatedPool),
                    disabledLabel = stringResource(Res.string.antigravityQuotaDisabled),
                    weeklyLabel = stringResource(Res.string.antigravityWeeklyWindow),
                    modelsCountLabel = stringResource(Res.string.antigravityModelsCount, hero?.modelCount ?: 0),
                    groupsCountLabel = stringResource(Res.string.antigravityGroupsCount, hero?.groupCount ?: 0),
                    lowestLeftLabel = stringResource(Res.string.antigravityLowestLeft, hero?.lowestRemainingPercent ?: 0),
                    expandLabel = stringResource(Res.string.antigravityExpandDetails),
                    collapseLabel = stringResource(Res.string.antigravityCollapseDetails),
                    onRefresh = ::refreshAll,
                    onOpenAgents = { nav.open(AgentsRoute.Home) },
                    openAgentsLabel = stringResource(Res.string.antigravityOpenAgents),
                )
            }

            item(key = "controls") {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = gutter),
                    verticalArrangement = Arrangement.spacedBy(Space.S2.dp),
                ) {
                    KitSectionLabel(text = stringResource(Res.string.antigravityControlsTitle), margin = 0.dp)
                    KitSurfacePanel(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(Space.S3.dp)) {
                            KitStatusLine(
                                message =
                                    stringResource(
                                        when (helperStatus) {
                                            HelperStatus.Running -> Res.string.antigravityHelperStatusRunning
                                            HelperStatus.Stopped -> Res.string.antigravityHelperStatusStopped
                                            HelperStatus.Unavailable -> Res.string.antigravityHelperStatusUnavailable
                                        }
                                    ),
                                tone =
                                    when (helperStatus) {
                                        HelperStatus.Running -> StatusTone.Ok
                                        HelperStatus.Stopped -> StatusTone.Attention
                                        HelperStatus.Unavailable -> StatusTone.Neutral
                                    },
                                quiet = true,
                            )
                            helperNote?.let { (text, tone) ->
                                KitNotice(text, tone = tone, liveRegion = false)
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(Space.S2.dp),
                                verticalArrangement = Arrangement.spacedBy(Space.S2.dp),
                            ) {
                                KitButton(
                                    label = stringResource(Res.string.antigravityWakeHelper),
                                    onClick = {
                                        runHelperAction {
                                            val id = findHelperProfileId() ?: return@runHelperAction false
                                            phoneHelper.ensureHelper(id) is Outcome.Ok
                                        }
                                    },
                                    role = KitButtonRole.Primary,
                                    icon = KitIcons.play,
                                    working = helperBusy,
                                    enabled = if (helperBusy) KitEnabled.Disabled(doneMsg) else KitEnabled.Enabled,
                                )
                                KitButton(
                                    label = stringResource(Res.string.antigravityRestartHelper),
                                    onClick = {
                                        runHelperAction {
                                            val id = findHelperProfileId() ?: return@runHelperAction false
                                            phoneHelper.restartHelper(id) is Outcome.Ok
                                        }
                                    },
                                    role = KitButtonRole.Secondary,
                                    icon = KitIcons.restart,
                                    enabled = if (helperBusy) KitEnabled.Disabled(doneMsg) else KitEnabled.Enabled,
                                )
                                KitButton(
                                    label = stringResource(Res.string.antigravityClearLockRestart),
                                    onClick = {
                                        runHelperAction {
                                            withContext(dispatchers.io) {
                                                val linux = BuiltinLinux.get(app)
                                                if (linux.installed) {
                                                    linux.run(
                                                        "rm -f /home/oc/.paseo/paseo.pid /home/oc/.paseo/daemon.lock " +
                                                            "/home/oc/.oc-profiles/*/.paseo/paseo.pid " +
                                                            "/home/oc/.oc-profiles/*/.paseo/daemon.lock 2>/dev/null || true",
                                                        timeoutSeconds = 8,
                                                        logOutput = false,
                                                    )
                                                }
                                            }
                                            val id = findHelperProfileId() ?: return@runHelperAction false
                                            phoneHelper.restartHelper(id) is Outcome.Ok
                                        }
                                    },
                                    role = KitButtonRole.Secondary,
                                    icon = KitIcons.shield,
                                    enabled = if (helperBusy) KitEnabled.Disabled(doneMsg) else KitEnabled.Enabled,
                                )
                                KitButton(
                                    label = stringResource(Res.string.antigravityCheckSignIn),
                                    onClick = {
                                        runHelperAction {
                                            phoneAgents.refresh() is Outcome.Ok
                                        }
                                    },
                                    role = KitButtonRole.Secondary,
                                    icon = KitIcons.agent,
                                    enabled = if (helperBusy) KitEnabled.Disabled(doneMsg) else KitEnabled.Enabled,
                                )
                            }
                        }
                    }
                    KitRowGroup {
                        KitIconSwitchRow(
                            title = stringResource(Res.string.antigravityAutoContinueTitle),
                            supporting = stringResource(Res.string.antigravityAutoContinueBody),
                            icon = KitIcons.lightning,
                            checked = autoContinue,
                            onCheckedChange = { enabled ->
                                autoContinue = enabled
                                registry.live.value.values.forEach { graph ->
                                    (graph.session.server as? PaseoGateway)?.autoContinueBackgroundCommands = enabled
                                }
                                scope.launch {
                                    stores.prefs.commit(stores.lanes.app) {
                                        putBool(ANTIGRAVITY_AUTO_CONTINUE_KEY, enabled)
                                    }
                                }
                            },
                        )
                        KitRow(
                            title = stringResource(Res.string.antigravityQuickKillTitle),
                            supporting = stringResource(Res.string.antigravityQuickKillBody),
                            leading = KitRowLeading.Glyph(KitIcons.stopCircle),
                            trailing = KitRowTrailing.Chevron,
                            onClick = { killConfirmOpen = true },
                        )
                    }
                }
            }

            item(key = "artifacts") {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = gutter),
                    verticalArrangement = Arrangement.spacedBy(Space.S2.dp),
                ) {
                    KitSectionLabel(text = stringResource(Res.string.antigravityArtifactsTitle), margin = 0.dp)
                    KitText(
                        stringResource(Res.string.antigravityArtifactsSubtitle),
                        role = TypeRole.Secondary,
                        tone = TextTone.Secondary,
                    )
                    if (artifacts.isEmpty()) {
                        KitSurfacePanel(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(Space.S2.dp)) {
                                KitText(
                                    stringResource(Res.string.antigravityArtifactsEmpty),
                                    role = TypeRole.Secondary,
                                    tone = TextTone.Secondary,
                                )
                                KitButton(
                                    label = stringResource(Res.string.antigravityArtifactsRefresh),
                                    onClick = { scope.launch { loadArtifacts() } },
                                    role = KitButtonRole.Secondary,
                                    icon = KitIcons.fileText,
                                    working = scanningArtifacts,
                                    enabled = if (scanningArtifacts) KitEnabled.Disabled(doneMsg) else KitEnabled.Enabled,
                                )
                            }
                        }
                    } else {
                        KitRowGroup {
                            for (item in artifacts) {
                                KitRow(
                                    title = item.name,
                                    supporting = "${item.folder} · ${formatBytes(item.sizeBytes)}",
                                    leading = KitRowLeading.Glyph(KitIcons.fileText),
                                    trailing = KitRowTrailing.Chevron,
                                    onClick = {
                                        scope.launch {
                                            val text =
                                                withContext(dispatchers.io) {
                                                    runCatching {
                                                        if (!SAFE_ARTIFACT_PATH.matches(item.path) || ".." in item.path) {
                                                            return@runCatching ""
                                                        }
                                                        val res =
                                                            BuiltinLinux.get(app).run(
                                                                "head -c 65536 '${item.path}'",
                                                                timeoutSeconds = 10,
                                                                logOutput = false,
                                                            )
                                                        if (res.exitCode == 0) res.output else ""
                                                    }.getOrDefault("")
                                                }
                                            openedArtifact = item.name to text
                                        }
                                    },
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(Space.S2.dp))
                }
            }

            item(key = "storage") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(Space.S2.dp),
                ) {
                    if (topFolders.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = gutter),
                            verticalArrangement = Arrangement.spacedBy(Space.S2.dp),
                        ) {
                            KitSectionLabel(text = stringResource(Res.string.storageQuickCardTitle), margin = 0.dp)
                            KitSurfacePanel(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(Space.S2.dp)) {
                                    KitText(
                                        text = stringResource(Res.string.storageQuickEmpty),
                                        role = TypeRole.Secondary,
                                        tone = TextTone.Secondary,
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(Space.S2.dp),
                                        verticalArrangement = Arrangement.spacedBy(Space.S2.dp),
                                    ) {
                                        KitButton(
                                            label = stringResource(Res.string.storageQuickScan),
                                            onClick = { scope.launch { loadTopFolders() } },
                                            role = KitButtonRole.Primary,
                                            icon = KitIcons.storage,
                                            working = scanningStorage,
                                            enabled = if (scanningStorage) KitEnabled.Disabled(doneMsg) else KitEnabled.Enabled,
                                        )
                                        KitButton(
                                            label = stringResource(Res.string.storageOpenManager),
                                            onClick = { nav.open(LinuxRoute.Storage) },
                                            role = KitButtonRole.Secondary,
                                            icon = KitIcons.folders,
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        val totalBytes = topFolders.sumOf { it.bytes }.coerceAtLeast(1L)
                        val shareTemplate = stringResource(Res.string.storageBreakdownShare)
                        val slices =
                            topFolders.mapIndexed { idx, folder ->
                                val isProtected =
                                    folder.path.startsWith("/root/projects") ||
                                        folder.path.startsWith("/home/oc/.oc-profiles") ||
                                        folder.path.startsWith("/home/oc/.local") ||
                                        folder.path.startsWith("/opt")
                                KitStorageSliceUi(
                                    id = folder.path,
                                    label = folder.label,
                                    sizeLabel = formatBytes(folder.bytes),
                                    bytes = folder.bytes,
                                    fraction = (folder.bytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f),
                                    detail = folder.path,
                                    protected = isProtected,
                                    colorIndex = idx,
                                )
                            }
                        KitStorageBreakdownPanel(
                            title = stringResource(Res.string.storageQuickCardTitle),
                            subtitle = stringResource(Res.string.storageQuickCardSubtitle),
                            totalLabel = formatBytes(totalBytes),
                            slices = slices,
                            protectedLabel = stringResource(Res.string.storageBreakdownProtected),
                            cleanableLabel = stringResource(Res.string.storageBreakdownCleanable),
                            shareFormatter = { pct -> shareTemplate.replace("%1\$d", pct.toString()) },
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = gutter),
                            horizontalArrangement = Arrangement.spacedBy(Space.S2.dp),
                            verticalArrangement = Arrangement.spacedBy(Space.S2.dp),
                        ) {
                            KitButton(
                                label = stringResource(Res.string.storageQuickScan),
                                onClick = { scope.launch { loadTopFolders() } },
                                role = KitButtonRole.Secondary,
                                icon = KitIcons.retry,
                                working = scanningStorage,
                                enabled = if (scanningStorage) KitEnabled.Disabled(doneMsg) else KitEnabled.Enabled,
                            )
                            KitButton(
                                label = stringResource(Res.string.storageOpenManager),
                                onClick = { nav.open(LinuxRoute.Storage) },
                                role = KitButtonRole.Primary,
                                icon = KitIcons.storage,
                            )
                        }
                    }
                    Spacer(Modifier.height(Space.S2.dp))
                }
            }
        }
    }

    KitSheet(
        visible = openedArtifact != null,
        onDismissRequest = { openedArtifact = null },
        title = openedArtifact?.first ?: stringResource(Res.string.antigravityArtifactsTitle),
        height = KitSheetHeight.Full,
        primary =
            KitAction(
                label = stringResource(Res.string.antigravityArtifactsClose),
                onClick = { openedArtifact = null },
            ),
    ) {
        KitText(
            text = openedArtifact?.second.orEmpty().ifBlank { stringResource(Res.string.antigravityArtifactsEmpty) },
            role = TypeRole.Secondary,
            tone = TextTone.Primary,
        )
    }

    KitConfirm(
        spec =
            if (killConfirmOpen)
                KitConfirmSpec(
                    title = stringResource(Res.string.appKillSwitchConfirmTitle),
                    confirmLabel = stringResource(Res.string.appKillSwitchActionKill),
                    kind = KitConfirmKind.Stop,
                    body = stringResource(Res.string.appKillSwitchConfirmBody),
                    consequences =
                        listOf(
                            stringResource(Res.string.appKillSwitchConsequenceStops),
                            stringResource(Res.string.appKillSwitchConsequenceKept),
                        ),
                    alternative =
                        KitAction(
                            label = stringResource(Res.string.appKillSwitchActionRestart),
                            onClick = { killSwitch.kill(restart = true) },
                        ),
                    icon = KitIcons.stopCircle,
                )
            else null,
        onConfirm = {
            killConfirmOpen = false
            killSwitch.kill(restart = false)
        },
        onCancel = { killConfirmOpen = false },
    )
}

@Composable
private fun mapHero(snapshot: AntigravityQuotaSnapshot, nowMs: Long): KitQuotaHeroUi {
    val ageMinutes = ((nowMs - snapshot.fetchedAt.toEpochMilliseconds()) / 60_000L).coerceAtLeast(0L)
    val updated =
        if (ageMinutes == 0L) stringResource(Res.string.antigravityUpdatedJustNow)
        else stringResource(Res.string.antigravityUpdatedMinutesAgo, ageMinutes)
    return KitQuotaHeroUi(
        planLabel = snapshot.planLabel,
        accountDisplay = snapshot.accountEmail,
        promptCreditsText =
            snapshot.promptCredits?.let { stringResource(Res.string.antigravityPromptCredits, formatCredit(it)) },
        flowCreditsText =
            snapshot.flowCredits?.let { stringResource(Res.string.antigravityFlowCredits, formatCredit(it)) },
        updatedText = updated,
        modelCount = snapshot.modelQuotas.size,
        groupCount = snapshot.groups.size,
        lowestRemainingPercent = snapshot.modelQuotas.minOfOrNull { it.remainingPercent },
    )
}

@Composable
private fun mapModelCards(
    snapshot: AntigravityQuotaSnapshot,
    nowMs: Long,
    timezone: String?,
): List<KitQuotaModelCardUi> {
    val zone = timezone?.takeIf { it.isNotBlank() }
    val descriptions = snapshot.groups.associate { it.name to it.description }
    return snapshot.modelQuotas.map { m ->
        val resetText = formatResetText(m.resetsAt, nowMs)
        val exactReset =
            m.resetsAt?.toEpochMilliseconds()?.let { at ->
                formatLocalTimestamp(at, zone)
            }?.let { stamp ->
                stringResource(Res.string.s9LimitsResetsAt, m.windowLabel, stamp)
            }
        val weeklyReset = m.weeklyResetsAt?.let { formatResetText(it, nowMs) }
        KitQuotaModelCardUi(
            id = "${m.groupName}:${m.modelId}",
            displayName = m.displayName,
            groupName = m.groupName,
            remainingPercent = m.remainingPercent,
            windowLabel = m.windowLabel,
            resetText = resetText,
            exactResetText = exactReset,
            disabled = m.disabled,
            sharedPool = m.sharedPool,
            weeklyRemainingPercent = m.weeklyRemainingPercent,
            weeklyResetText = weeklyReset,
            description = descriptions[m.groupName],
        )
    }
}

@Composable
private fun formatResetText(resetsAt: Instant?, nowMs: Long): String {
    if (resetsAt == null) return stringResource(Res.string.s9LimitsNoReset)
    val remainingMs = resetsAt.toEpochMilliseconds() - nowMs
    if (remainingMs <= 0L) return stringResource(Res.string.s9LimitsResetPassed)
    val minutes = remainingMs / 60_000L
    if (minutes == 0L) return stringResource(Res.string.s9LimitsResetsUnderMinute)
    val days = minutes / 1_440L
    val hours = (minutes % 1_440L) / 60L
    val mins = minutes % 60L
    val span =
        when {
            days > 0 && hours > 0 -> "${days}d ${hours}h"
            days > 0 -> "${days}d"
            hours > 0 && mins > 0 -> "${hours}h ${mins}m"
            hours > 0 -> "${hours}h"
            else -> "${mins}m"
        }
    return stringResource(Res.string.s9LimitsResetsIn, span)
}

private fun formatCredit(value: Double): String =
    if (value == value.toLong().toDouble()) value.toLong().toString() else "%.1f".format(value)

private fun formatLocalTimestamp(epochMs: Long, timezoneId: String?): String? =
    runCatching {
        val formatter = java.text.SimpleDateFormat("MMM d HH:mm", java.util.Locale.getDefault())
        if (!timezoneId.isNullOrBlank()) {
            formatter.timeZone = java.util.TimeZone.getTimeZone(timezoneId)
        }
        formatter.format(java.util.Date(epochMs))
    }.getOrNull()

private fun formatBytes(bytes: Long): String =
    when {
        bytes >= 1_048_576L -> "${bytes / 1_048_576L} MB"
        bytes >= 1_024L -> "${bytes / 1_024L} KB"
        else -> "$bytes B"
    }
