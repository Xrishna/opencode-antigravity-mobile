# OpenCode Antigravity Mobile

An enhanced, reliability-focused fork of [opencode-mobile-next](https://github.com/Eslamasabry/opencode-mobile-next) built with **Kotlin Multiplatform**, **Jetpack Compose**, and **Material 3 Expressive** — engineered for rock-solid **Google Antigravity** reliability, desktop-style per-model quota monitoring, better agent helper controls, and a true whole-app Kill Switch.

> **Downloads:** Grab the latest signed **arm64-v8a APK** from the [GitHub Releases](https://github.com/Xrishna/opencode-antigravity-mobile/releases) tab.
> Every CI build automatically publishes with a unique Android `applicationId` (`io.github.xrishna.opencode_antigravity.b<run_number>`) so you can install new builds side-by-side without signature conflicts.

---

## Key Improvements & Features

### 1. Fixed Antigravity Reconnection & First-Prompt Reliability
- **Zombie-socket detection:** Monotonic ping/pong watchdog (`35s` timeout) immediately closes dead half-open WebSockets after sleep/restart instead of spinning on "connecting" forever.
- **Auto-wake agent helper:** Disconnected phone helpers are automatically woken (with a `15s` cooldown) via `PaseoGateway.onHelperDisconnected`.
- **Deadlock fix in `HelperJoins`:** Timed-out start jobs now cancel cleanly with a bounded join (`5s`) instead of deadlocking forever.
- **Cold-start readiness budgets:** Raised handshake (`8s → 20s`), provider warmup (`8 → 20` attempts / `~30s`), helper gate (`30s → 60s`), and announce grace (`3s → 5s`), plus transient retry with forced provider recheck.
- **Auth rotation retry:** One-shot secret refresh on authentication failures when a rotated credential exists.
- **Clean manual Stop:** Fixed the race where `stopAsked` was cleared before checking `continueLeftRunning`, keeping stopped runs stopped.

### 2. Antigravity Desktop Features on Mobile
Open **Usage › Antigravity** (now the default tab, available even without an active OpenCode server):
- **Per-Model Quotas Dashboard:**
  - Plan tier badge (e.g. `Google AI Pro`), signed-in account email, prompt & flow credits (when reported by CLI).
  - Per-group model cards (Gemini Models, Claude & GPT Models, and any other CLI-reported group) showing remaining %, animated wavy progress bar, reset countdown, and honest `Shared pool` vs `Per-model` tags.
  - Expandable details showing 5-hour and weekly breakdowns, exact local reset timestamps, and group descriptions.
  - Works even when the Paseo helper is stopped (probes `agy` CLI directly with fallback from `-p /usage --output-format json` to `usage --json`).
- **Agent Helper Controls & Diagnostics:**
  - Live built-in Linux & helper status indicator.
  - One-tap **Start helper**, **Restart helper**, **Clear stale lock & restart**, and **Check agents**.
  - **Auto-continue background commands** switch (persisted and applied live to Paseo gateways).
- **Workspace Artifacts Viewer:**
  - Read-only browser for Antigravity plans, walkthroughs, reports, and diffs under `.gemini/antigravity-cli/brain` (bounded scan & safe size cap).

### 3. Whole-App Kill Switch (+ Kill & Restart)
- Accessible from **Settings › This app › Kill & restart app** (searchable by `kill`, `restart`, `shutdown`, `force stop`, `cold start`) and directly from **Usage › Antigravity**.
- Cleanly stops the foreground service, cancels notifications, closes live server/helper sockets, stops all built-in Linux services & OpenCode, removes the Recents task, and terminates the entire app process so the next launch starts completely from scratch — **keeping all chats, profiles, and sign-ins intact**.
- Offers both **Kill app** and **Kill & restart**.

### 4. Live Chat Telemetry & Power-User Slash Commands
Directly above the composer in every active chat:
- **Live Telemetry Strip:** animated context window gauge (`%` and `used/limit`), live output generation speed (`tok/s`), token counts (`↑in ↓out`), TTFT / elapsed duration, estimated cost, git branch pill, quick **Antigravity quotas** shortcut, and a one-tap **Compact** chip when context is `>= 80%`.
- **Telemetry Detail Sheet:** tap the strip or run `/telemetry` to inspect input, output, reasoning, cache read/write, **cache hit ratio %**, generation speed, TTFT, last turn duration, turn counts, server totals/cost, and a one-tap **Compact context now** button.
- **Claude Code / Codex / Antigravity Commands:** `/quotas` (per-model limits & helper hub), `/telemetry` (live stats), `/storage` (visual disk breakdown & cleanups), plus `effort`/`reasoning` aliases on `/variants` and `permissions`/`mode` aliases on `/approvals`.

### 5. Visual Storage Breakdown & Safe Cache Cleanup
- **Linux Storage Manager** and the **Usage › Antigravity** storage quick card show **what is actually consuming disk space**: total hero card, animated multi-segment proportional stacked bar, color-coded `%` legend, **largest-first** category/folder breakdown, and `Protected` vs `Cleanable` badges.
- Safe cleanup covers apt caches, npm/pip/uv/Go/Yarn/pnpm/node-gyp/Playwright caches, old temp files/logs, and unused Paseo agent versions — **never touching projects, sign-ins, or settings**.

### 6. Material 3 Expressive UI, Motion & Shared Elements
- **Expressive Spatial Springs:** Added M3 Expressive spatial spring specs (`ζ = 0.78`) while keeping color/alpha effects strictly critically damped (`ζ = 1.0`).
- **Shared Element Transitions:** Upgraded `KitGrow` container transforms and `kitMorph` card-to-sheet morphs to expressive spatial springs (respecting `Calm` and `Off` motion settings).
- **M3 Expressive Shape Scale:** Aligned `MaterialBridge` corner radii to `8 / 12 / 16 / 24 / 32 dp`.
- **Animated Wavy Quota Bars:** Expressive RTL-safe wavy fill with low-quota attention tinting and ambient loop gating (`KitMotion.state.ambientLoops`).

### 7. Automated ARM64 Builds & Dynamic Package Name
- GitHub Actions workflow [`.github/workflows/build-arm64-release.yml`](.github/workflows/build-arm64-release.yml) runs on every push to `main` (and manual dispatch).
- Builds **only `arm64-v8a`** with R8 shrinking/obfuscation, native 16 KB alignment checks, and dynamic launcher shortcuts.
- Assigns a new package ID (`io.github.xrishna.opencode_antigravity.b<run_number>`) and incremented `versionCode` on every build.
- Automatically generates categorized release notes (`Added`, `Fixed`, `Enhanced`, `Upgraded`, `Changed`, `Removed`) + `SHA256SUMS` and publishes to **GitHub Releases**.

---

## Development Rules & Skills Used
- All compilation, R8 shrinking, and APK builds happen exclusively in **GitHub Actions** (no local APK builds).
- Respects `:quality` architecture gates (`KitOnly`, `MotionGates`, RTL-safe layouts, ambient loop gating).
- Built with reference guidance from Material 3 Expressive documentation and Android/Compose skills (`material-expressive-skill`, `compose-expert`, `adaptive`, `edge-to-edge`, `jetpack-compose-performance`, `navigation-3`, `anr-audit-and-fix`).

---

## Attribution & License
This project is a fork of **[Eslamasabry/opencode-mobile-next](https://github.com/Eslamasabry/opencode-mobile-next)** and preserves its original licensing and third-party notices. See [`LICENSE`](LICENSE), [`NOTICE`](NOTICE), and [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).
