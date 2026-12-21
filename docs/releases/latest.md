## Added
- **Live Chat Telemetry Strip (`KitChatTelemetryStrip`):**
  - Compact Material 3 Expressive strip placed directly above the chat composer, showing live pulsing status, **context window gauge** (with animated fill bar and warning/critical tones), **live generation speed (`tok/s`)**, **token counts (`↑in ↓out`)**, **TTFT / elapsed turn duration**, **estimated cost**, **git branch pill**, a quick **Antigravity quotas pill**, and a one-tap **Compact** chip when context reaches `>= 80%` while idle.
  - Collects `FactsClock.nowMs` strictly inside the strip so 1 Hz ticking never recomposes the transcript list.
- **Expanded Live Telemetry Detail Sheet (`KitSessionTelemetryPanel`):**
  - Tapping the strip or running `/telemetry` opens the full breakdown of input, output, reasoning, cache read/write tokens, **cache hit ratio %**, generation speed (`tok/s`), TTFT, last turn duration, user/reply message count, server totals/cost, and a one-tap **Compact context now** button.
- **Visual Storage Breakdown & Top Folders (`KitStorageBreakdownPanel`):**
  - Upgraded **Linux Storage Manager** with a total hero card, **animated multi-segment proportional stacked bar**, color-coded percentage legend pills, and **largest-first** category cards with animated bars and `Protected` vs `Cleanable` badges.
  - Added a **Linux storage quick card** inside **Usage › Antigravity** that scans the top space-consuming folders (`/root/projects`, `/root/.cache`, `/root/.npm`, `/home/oc/.cache`, `/home/oc/.local`, `/home/oc/.oc-profiles`, `/opt`, `/var/cache/apt`, `/tmp`) and links directly to the Storage Manager.
- **Claude Code / Codex / Antigravity Slash Commands:**
  - `/quotas` (aliases: `antigravity`, `limits`, `usage-hub`) — jump straight to Antigravity per-model quotas & Hub.
  - `/telemetry` (aliases: `stats`, `speed`, `tokens`, `cost`) — open live token, speed, cache, and latency telemetry sheet.
  - `/storage` (aliases: `disk`, `cleanup`, `cache`) — open the Linux Storage Breakdown & safe cleanup manager.
  - Added `effort` / `reasoning` aliases to `/variants` and `permissions` / `mode` aliases to `/approvals`.
- **Antigravity Desktop Control Center (Usage › Antigravity):**
  - Per-model usage & quota dashboard, Agent Helper diagnostics & controls (wake, restart, clear stale lock, check agents, auto-continue toggle), read-only Workspace Artifacts viewer, and quick Kill Switch.
- **Whole-App Kill Switch & Cold Restart:**
  - Stops background service, cancels notifications, closes live connections, stops built-in Linux services & OpenCode, removes the task, and terminates the entire app process while keeping chats, profiles, and sign-ins intact.
- **Automated ARM64 Release Pipeline:**
  - Publishes signed `arm64-v8a` APKs with dynamic `applicationId` (`io.github.xrishna.opencode_antigravity.b<run_number>`), SHA-256 checksums, and categorized release notes on every CI build.

## Fixed
- **CI compile fix (`KitAntigravityQuotaPanel`):** Replaced `internal` `KitGlyph(...)` calls with public `KitIcon(icon = KitIcons.sparkle, size = KitIconSize.Medium, tone = TextTone.Accent)`.
- **Paseo idle reconnect regression fix (`PaseoTransport`):** Gated JSON `"ping"` zombie-socket timeout drops on confirmed daemon JSON `"pong"` support (`daemonSupportsJsonPong`), preventing healthy idle sockets guarded by RFC-6455 WebSocket pings from being disconnected every 35 seconds.
- **Codex reconnect backoff & cleanup fixes (`CodexGateway`):**
  - Reset `retryAttempt = 0` upon reaching `StreamStatus.Connected` so reconnect delays do not stay stuck at 16s permanently after earlier drops.
  - Cancelled any active `recovering` coroutine cleanly in `stopListening()` and `close()`.
- **Core Round 1 reliability fixes:**
  - Auto-wake local phone agent helper on disconnect (`onHelperDisconnected`, 15s cooldown).
  - Bounded `HelperJoins` `work.join()` cancellation (5s), raised cold-start handshake/warmup/gate/announce budgets, added auth refresh retry, preserved manual Stop against auto-continue, and decoupled Antigravity CLI quota probing from helper status.

## Enhanced
- **Expanded Safe Developer Cache Cleanups (`LinuxStorage`):**
  - Added safe cleanup coverage for Go build caches, Yarn, pnpm, node-gyp, and Playwright caches under `/root/.cache` and `/home/oc/.cache`, keeping all protected paths (`projects`, sign-ins, settings, `.claude`, `.codex`, `.oc-profiles`, `.paseo`, `.config`, `.ssh`, `/opt`, `/usr`, `/etc`) strictly untouched.
  - Updated `safe_path()` whitelist inside `CLEANUP_GUARD` to match every added tool cache path.
- **Material 3 Expressive UI & Motion:**
  - Added M3 Expressive spatial spring tokens (`EXPRESSIVE_SPATIAL_ZETA = 0.78`), upgraded `KitGrow`/`kitMorph` shared element transitions, refined `MaterialBridge` shape corners (`8 / 12 / 16 / 24 / 32 dp`), and added animated RTL-safe wavy quota bars with ambient loop gating.
- **Antigravity CLI Quota Parsing:**
  - Dual CLI fallback (`agy -p /usage --output-format json` -> `agy usage --json`) with 35s probe timeout and richer plan/credit/group metadata parsing.

## Upgraded
- Dynamic launcher shortcut XML generation (`GenerateDynamicShortcuts`) for per-build `applicationId`.
- Dynamic `applicationId`, `versionCode`, `versionName`, `-PocArm64Only`, and `-PocForkRelease` build flags.
- `ChatContextSheet` now opens whenever **any** telemetry exists (context, timing, tokens, or cost), not only when a model context limit is reported.

## Changed
- **Usage Hub** opens directly on **Antigravity** and stays usable even with zero connected OpenCode servers.
- **Linux Storage Manager** categories are sorted largest-first with exact `%` shares and visual stacked bars.
- Repository links in Settings point to `Xrishna/opencode-antigravity-mobile`.

## Removed
- Removed restriction hiding the Antigravity Usage Hub when no server is connected.
- Removed upstream-only signing lineage lock when building with `-PocForkRelease=true`.
- Removed old flat un-sorted category list in `LinuxStorageScreen` in favor of `KitStorageBreakdownPanel`.
