package io.github.eslamasabry.opencode_mobile.graph

import android.app.Application
import android.os.Build
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.github.eslamasabry.oc.core.common.AppDispatchers
import io.github.eslamasabry.oc.core.common.Failure
import io.github.eslamasabry.oc.core.common.Outcome
import io.github.eslamasabry.oc.core.common.RefusalReason
import io.github.eslamasabry.oc.core.common.attempt
import io.github.eslamasabry.oc.core.common.dart.DartJson
import io.github.eslamasabry.oc.core.common.failed
import io.github.eslamasabry.oc.core.common.getOrNull
import io.github.eslamasabry.oc.core.common.ids.ProfileId
import io.github.eslamasabry.oc.core.common.ok
import io.github.eslamasabry.oc.core.data.kv.PrefValue
import io.github.eslamasabry.oc.core.security.Redactor
import io.github.eslamasabry.oc.engine.integrations.usage.AntigravityAgentState
import io.github.eslamasabry.oc.engine.integrations.usage.AntigravityLinuxRunner
import io.github.eslamasabry.oc.engine.integrations.usage.AntigravityQuotaClient
import io.github.eslamasabry.oc.engine.integrations.usage.AntigravityQuotaSnapshot
import io.github.eslamasabry.oc.engine.integrations.usage.LinuxRunResult
import io.github.eslamasabry.oc.engine.integrations.usage.ProviderUsageReading
import io.github.eslamasabry.oc.engine.integrations.usage.parseProviderUsageList
import io.github.eslamasabry.oc.engine.integrations.usage.withAntigravityUsage
import io.github.eslamasabry.oc.feature.agents.hub.PhoneAgentStatus
import io.github.eslamasabry.oc.feature.agents.hub.PhoneAgents
import io.github.eslamasabry.oc.feature.agents.hub.PhoneAgentsState
import io.github.eslamasabry.oc.feature.agents.hub.phoneAgentSignedOut
import io.github.eslamasabry.oc.protocol.paseo.jsonOf
import io.github.eslamasabry.oc.protocol.paseo.transport.PaseoTransport
import io.github.eslamasabry.opencode_mobile.BuiltinLinux
import kotlin.time.Clock
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Reads only an already running, owned phone helper. There is no start, restart or credential
 * creation path. Antigravity's plan usage comes from its own CLI inside the built-in Linux
 * (Flutter `_paReadUsage`, PR #125).
 */
@SingleIn(AppScope::class)
@Inject
class PhoneUsageReader(
    private val app: Application,
    private val stores: PreviewStores,
    private val dispatchers: AppDispatchers,
    private val redactor: Redactor,
    private val clock: Clock,
    private val phoneAgents: PhoneAgents,
) {
    private val antigravity =
        AntigravityQuotaClient(
            runner =
                if (supported)
                    AntigravityLinuxRunner { script, timeoutMs ->
                        withContext(dispatchers.io) {
                            val res =
                                BuiltinLinux.get(app)
                                    .run(script, timeoutSeconds = timeoutMs / 1000, logOutput = false)
                            LinuxRunResult(res.exitCode, res.output)
                        }
                    }
                else null,
            clock = { clock.now() },
        )

    private fun antigravityAgent(): AntigravityAgentState =
        phoneAgents.state.value.agents.firstOrNull { it.id == "antigravity" }.let { row ->
            when {
                row == null -> AntigravityAgentState.Absent
                row.status == PhoneAgentStatus.Ready -> AntigravityAgentState.Ready
                // Only a check that ran and found no sign-in; one that could not run says nothing about it.
                phoneAgentSignedOut(row) -> AntigravityAgentState.SignedOut
                else -> AntigravityAgentState.Other
            }
        }

    private val retired = java.util.concurrent.ConcurrentHashMap.newKeySet<ProfileId>()

    val supported: Boolean
        get() = Build.SUPPORTED_ABIS.any { it == "arm64-v8a" || it == "x86_64" }

    val agentRows: kotlinx.coroutines.flow.StateFlow<PhoneAgentsState>
        get() = phoneAgents.state

    suspend fun refreshAgents() {
        phoneAgents.refresh()
    }

    fun signInOwner(): ProfileId? = if (supported) owner() else null

    fun retire(profile: ProfileId): Boolean {
        val owned = owner() == profile
        retired += profile
        return owned
    }

    private fun owner(): ProfileId? {
        val raw =
            (stores.prefs.get("oc.builtinServerOwner") as? PrefValue.Str)?.value ?: return null
        return ProfileId(raw).takeIf { it !in retired && stores.profiles.profile(it) != null }
    }

    private suspend fun running(id: ProfileId): Boolean =
        withContext(dispatchers.io) {
            val linux = BuiltinLinux.get(app)
            linux.installed && linux.agentHost.status(id.raw)["running"] == true
        }

    private val mutableAntigravitySnapshot = MutableStateFlow<AntigravityQuotaSnapshot?>(null)

    /** Latest rich Antigravity per-model quota snapshot (independent of Paseo helper uptime). */
    val antigravitySnapshot: StateFlow<AntigravityQuotaSnapshot?> = mutableAntigravitySnapshot.asStateFlow()

    /** Reads Antigravity model quotas directly through the built-in Linux CLI even if the Paseo helper is stopped. */
    suspend fun refreshAntigravityQuotas(profileId: String? = null): AntigravityQuotaSnapshot? {
        if (!supported) return null
        val linuxInstalled =
            attempt({ Failure.Device() }) {
                withContext(dispatchers.io) { BuiltinLinux.get(app).installed }
            }.getOrNull() == true
        if (!linuxInstalled) return null
        val snap = antigravity.fetchSnapshot(profileId = profileId ?: owner()?.raw)
        if (snap != null) mutableAntigravitySnapshot.value = snap
        return snap
    }

    suspend fun read(): Outcome<List<ProviderUsageReading>?> {
        if (!supported) return null.ok()
        when (val ready = stores.warm()) {
            is Outcome.Failed -> return ready
            is Outcome.Ok -> Unit
        }
        val captured = owner()
        val helperRunning =
            if (captured != null) {
                attempt({ Failure.Device() }) { running(captured) }.getOrNull() == true
            } else {
                false
            }
        var helperFailure: Outcome.Failed? = null
        val helperList: List<ProviderUsageReading> =
            if (captured != null && helperRunning) {
                val password = stores.secrets.read("oc.agentHostSecret.${captured.raw}").getOrNull()
                if (password != null && Regex("^[a-f0-9]{64}$").matches(password)) {
                    redactor.registerSecret(password)
                    if (owner() == captured) {
                        when (val base = readHelper(captured, password)) {
                            is Outcome.Ok -> base.value.orEmpty()
                            is Outcome.Failed -> {
                                helperFailure = base
                                emptyList()
                            }
                        }
                    } else emptyList()
                } else emptyList()
            } else emptyList()

        // Always read Antigravity CLI quotas even when the Paseo helper is stopped or timed out.
        val readings =
            withAntigravityUsage(helperList, antigravityAgent(), clock.now()) {
                val snap = refreshAntigravityQuotas(profileId = captured?.raw)
                snap?.readings.orEmpty()
            }
        if (readings.isEmpty() && helperFailure != null) return helperFailure
        if (readings.isEmpty() && captured == null) return null.ok()
        if (readings.isEmpty() && !helperRunning) return null.ok()
        return (if (captured == null || owner() == captured) readings else helperList).ok()
    }

    private suspend fun readHelper(
        captured: ProfileId,
        password: String,
    ): Outcome<List<ProviderUsageReading>?> {
        return coroutineScope {
            val transport =
                PaseoTransport(
                    endpoint = "http://127.0.0.1:4099",
                    password = password,
                    socketFactory = OkHttpPaseoSockets(),
                    scope = this,
                    lane = dispatchers.serial("phone-provider-usage"),
                    decodeDispatcher = dispatchers.default,
                    requestTimeoutMs = 10_000,
                )
            try {
                withTimeoutOrNull(15_000) {
                    val result =
                        attempt({ Failure.Network() }) {
                            if (owner() != captured || !running(captured)) return@attempt null
                            transport.connect()
                            val payload =
                                transport.request(
                                    "provider.usage.list.request",
                                    jsonOf(),
                                    timeoutMs = 10_000,
                                )
                            val readings =
                                parseProviderUsageList(
                                    DartJson.decodeOrNull(payload.toString()),
                                    clock.now(),
                                )
                            if (owner() != captured || !running(captured)) return@attempt null
                            val currentSecret =
                                stores.secrets
                                    .read("oc.agentHostSecret.${captured.raw}")
                                    .getOrNull()
                            if (currentSecret != password) return@attempt null
                            readings
                        }
                    result
                } ?: Failure.TimedOut().failed()
            } finally {
                withContext(NonCancellable) { transport.close() }
            }
        }
    }
}
