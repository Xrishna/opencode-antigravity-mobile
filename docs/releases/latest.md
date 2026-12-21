## Added
- **Antigravity Desktop Control Center (Usage › Antigravity):**
  - Per-model usage & quota dashboard styled after Antigravity Desktop with Gemini, Claude/GPT, and other model groups, plan tier pill, account email, prompt/flow credits (when reported), remaining %, reset countdowns, shared-pool vs dedicated badges, and expandable 5-hour & weekly details.
  - **Agent Helper Controls & Diagnostics:** live helper running/stopped status, Start/Wake helper, Restart helper, Clear stale lock & restart, Check agents/sign-in, and Open Agents Hub button.
  - **Auto-continue background commands toggle** (persisted across launches and applied live to Paseo gateways).
  - **Workspace Artifacts browser:** read-only viewer for Antigravity plans, walkthroughs, reports, and diffs under `.gemini/antigravity-cli/brain`.
- **Whole-App Kill Switch & Cold Restart:**
  - Available in **Settings › This app › Kill & restart app** (searchable via `kill`, `restart`, `shutdown`, `force stop`, `cold start`) and inside **Usage › Antigravity**.
  - Stops the foreground background service, cancels notifications, closes live server/helper connections, stops all built-in Linux services & OpenCode, removes the task, and terminates the entire app process so the next launch starts completely from scratch — while keeping chats, profiles, and sign-ins intact.
  - Confirmation sheet offers both **Kill app** and **Kill & restart**.
- **Automated ARM64 Release Pipeline:**
  - GitHub Actions workflow (`build-arm64-release.yml`) builds signed `arm64-v8a` APKs with a unique package ID per build (`io.github.xrishna.opencode_antigravity.b<run_number>`), generates SHA-256 checksums, and publishes categorized GitHub Releases automatically.

## Fixed
- **Repeated "connecting" loops after restart/idle:**
  - Added monotonic ping/pong zombie-socket detection (`PONG_TIMEOUT_MS = 35s`) in `PaseoTransport` so dead half-open WebSockets are immediately recycled instead of hanging forever.
  - Wired `PaseoGateway.onHelperDisconnected` to automatically wake the local phone agent helper (15s cooldown) on disconnect instead of spinning forever on a stopped helper.
  - Fixed `HelperJoins` unbounded `work.join()` deadlock when a start attempt times out (now cancels and joins with a 5s bound).
  - Fixed stale `recovering` job retention and added `RECOVERY_LIST_TIMEOUT_MS = 30s` and clean backoff reset on successful recovery.
  - Added one-shot secret refresh retry on authentication failure when a rotated password source exists.
  - Fixed `FakeDaemon` in tests to respond `{"type":"pong"}` to `{"type":"ping"}`.
- **First prompt frequently failing / timing out:**
  - Raised cold-start `HELLO_TIMEOUT_MS` (8s -> 20s), `providerWarmupAttempts` (8 -> 20, ~30s budget), `GATE_BUDGET_MS` (30s -> 60s), and `ANNOUNCE_GRACE_MS` (3s -> 5s), plus transient retry with forced provider recheck.
- **Stop vs auto-continue race:**
  - Fixed `PaseoStream` clearing `stopAsked` before checking `continueLeftRunning`, so manually stopped runs stay stopped instead of auto-resuming.
  - Added guards in `PaseoAgentContinue` respecting `autoContinueBackgroundCommands`, `stopAsked`, `awaitingTurn`, and `turnActive`.
- **Antigravity quota probe coupling:**
  - Fixed `PhoneUsageReader.read()` returning early before probing the Antigravity CLI when the Paseo helper is stopped, missing a secret, or timed out.

## Enhanced
- **Material 3 Expressive UI, Motion & Shared Elements:**
  - Added M3 Expressive spatial spring tokens (`EXPRESSIVE_SPATIAL_ZETA = 0.78`, fast/default/slow stiffnesses) while keeping effect transitions strictly critically damped (`ζ = 1.0`).
  - Upgraded `KitGrow` container transforms and `kitMorph` card-to-sheet morphs to use expressive spatial springs (honoring `Calm` and `Off` reduced motion).
  - Refined `MaterialBridge` shape corner scale (`8 / 12 / 16 / 24 / 32 dp`).
  - Added animated RTL-safe wavy progress indicator mode and low-quota warning tinting to `KitLimitBar`, with ambient wave loops strictly gated on `KitMotion.state.ambientLoops`.
  - Created `KitAntigravityQuotaPanel` following `:ui:kit-content` and `KitOnly` architecture rules.
- **Antigravity CLI Quota Parsing:**
  - Upgraded `AntigravityQuotaClient` to try `agy -p /usage --output-format json` first and fall back to `agy usage --json`, parsing both legacy and newer JSON shapes, plan tier, account email, prompt/flow credits, and per-group model lists without inventing numbers.
  - Increased CLI probe timeout from 20s to 35s.
  - Raised `PASEO_CONTINUE_MAX` from 3 to 8 for longer multi-step background tasks.

## Upgraded
- Dynamic launcher shortcut XML generation (`GenerateDynamicShortcuts`) so home-screen shortcuts always target the build's dynamic `applicationId`.
- Dynamic `applicationId`, `versionCode`, `versionName`, `-PocArm64Only`, and `-PocForkRelease` build flags in Gradle convention plugin and `:androidApp`.

## Changed
- Usage Hub now opens directly on the **Antigravity** tab alongside **Limits**, **Cost**, and **Plans**, remaining usable even when no OpenCode server is connected.
- Repository links in Settings point to `Xrishna/opencode-antigravity-mobile`.

## Removed
- Removed hard-coded restriction preventing the Usage Hub from rendering Antigravity CLI controls when no remote/OpenCode server was live.
- Removed upstream-only signing lineage lock when building with `-PocForkRelease=true`.
