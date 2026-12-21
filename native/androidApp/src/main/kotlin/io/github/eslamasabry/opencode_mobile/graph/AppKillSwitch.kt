package io.github.eslamasabry.opencode_mobile.graph

import android.app.AlarmManager
import android.app.Application
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Process
import android.os.SystemClock
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.github.eslamasabry.oc.engine.connection.ConnectionRegistry
import io.github.eslamasabry.opencode_mobile.BackgroundConnectionService
import io.github.eslamasabry.opencode_mobile.BuiltinLinux
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.system.exitProcess

/**
 * Whole-app kill switch: stops the background foreground service, cancels notifications,
 * closes all live server/helper connections, stops every built-in Linux service (OpenCode,
 * agent helper, proot children), removes the task, and terminates the entire app process so
 * the next launch starts completely from scratch. Profiles, chats, and sign-ins are kept.
 */
@SingleIn(AppScope::class)
@Inject
class AppKillSwitch(
    private val app: Application,
    private val registry: ConnectionRegistry,
    private val activities: ResumedActivities,
) {
    private val killing = AtomicBoolean(false)

    fun kill(restart: Boolean) {
        if (!killing.compareAndSet(false, true)) return

        val thread =
            Thread(
                {
                    // 1. Schedule a clean cold relaunch if requested.
                    if (restart) {
                        scheduleRestart()
                    }

                    // 2. Stop foreground background service & clear notifications.
                    runCatching {
                        app.stopService(Intent(app, BackgroundConnectionService::class.java))
                    }
                    runCatching {
                        app.getSystemService(NotificationManager::class.java)?.cancelAll()
                    }

                    // 3. Close live gateways (bounded so shutdown never hangs).
                    runCatching {
                        val graphs = registry.live.value.values.toList()
                        runBlocking {
                            withTimeoutOrNull(GATEWAY_CLOSE_TIMEOUT_MS) {
                                graphs.forEach { graph ->
                                    runCatching { graph.session.server.close() }
                                }
                            }
                        }
                    }

                    // 4. Stop all built-in Linux services (OpenCode, Paseo helper, proot jobs).
                    runCatching {
                        val linux = BuiltinLinux.get(app)
                        if (linux.installed) {
                            linux.stopAllServices()
                            linux.stopServer()
                        }
                    }

                    // 5. Remove the current activity task so Recents doesn't leave a stale screen.
                    runCatching {
                        activities.current?.let { activity ->
                            activity.finishAndRemoveTask()
                        }
                    }

                    // 6. Terminate the entire process so next open is a true cold start.
                    Process.killProcess(Process.myPid())
                    exitProcess(0)
                },
                "oc-kill-switch",
            )
        thread.isDaemon = false
        thread.start()

        // Hard fallback watchdog in case a native proot stop stalls beyond our deadline.
        Thread(
            {
                runCatching { Thread.sleep(HARD_EXIT_TIMEOUT_MS) }
                if (restart) scheduleRestart()
                runCatching { activities.current?.finishAndRemoveTask() }
                Process.killProcess(Process.myPid())
                exitProcess(0)
            },
            "oc-kill-watchdog",
        ).apply {
            isDaemon = true
            start()
        }
    }

    private fun scheduleRestart() {
        runCatching {
            val launch =
                app.packageManager.getLaunchIntentForPackage(app.packageName)?.apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP
                    )
                } ?: return@runCatching
            val pending =
                PendingIntent.getActivity(
                    app,
                    RESTART_REQUEST_CODE,
                    launch,
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_CANCEL_CURRENT,
                )
            val alarm = app.getSystemService(AlarmManager::class.java) ?: return@runCatching
            alarm.set(
                AlarmManager.ELAPSED_REALTIME_WAKEUP,
                SystemClock.elapsedRealtime() + RESTART_DELAY_MS,
                pending,
            )
        }
    }

    companion object {
        private const val GATEWAY_CLOSE_TIMEOUT_MS: Long = 1_500L
        private const val HARD_EXIT_TIMEOUT_MS: Long = 4_500L
        private const val RESTART_DELAY_MS: Long = 900L
        private const val RESTART_REQUEST_CODE: Int = 9481
    }
}
