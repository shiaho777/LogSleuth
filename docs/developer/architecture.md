# Architecture

## The whole picture

```text
LogcatSource (local / Shizuku / root / remote ADB)
  → LogcatEngine (singleton, owns the viewer’s logcat process)
      ├→ LogHistory → snapshots and recording recovery
      ├→ SharedFlow<LogcatEntry> ─┬→ StreamViewModel → LogListPipeline → UI
      │                           ├→ RecordingManager → session file + Room row
      │                           └→ AutomationManager → targeted broadcasts
      └→ CrashDetector → CrashRecorder → crash_events + notification

logsleuth-sdk (inside a host app, no permissions):
  Sleuth.init → LogcatCaptureThread (logcat --pid=<host PID>)
              + SleuthCrashHandler (chained UncaughtExceptionHandler)
              + AnrWatchdog (main-looper heartbeat)
                → LogFileStore (ring files, redaction) → LogSharer (zip share)
```

## The engine

`LogcatEngine` is a `@Singleton` that owns the viewer’s single `logcat` process. It is reference counted: the UI, recording, automation, and the crash
watch each hold a client, and the process lives while at least one does.

- **Access** — `AccessPolicy` decides the path: `auto` tries Shizuku, then
  root, then the ADB grant. Root is opt-in; the app never executes `su`
  until the user switches it on.
- **Buffers** — the command reads `-b main -b system -b crash -b events`.
  The `uid` column is requested so the client can group lines by app.
- **Reconnects** — a dead local process restarts with backoff and `-T` at
  the device's last timestamp. Remote ADB has a separate cursor and UID map
  for each configured endpoint. When a remote link dies, access selection
  tries the local paths.
- **Recording** — each session captures one source. If a consumer falls
  behind, it can recover entries by sequence from that source's retained
  history. Any remaining gap is written to the session file and shown in
  replay.
- **Android 13+** — a logcat started as an app is declined while the app is in
  the background, and the decline is cached for about a minute. Shizuku and
  root use separate execution paths and avoid this app-UID approval prompt.

## The stream

`StreamViewModel` consumes the flow in **per-frame batches**: emissions are
collected and flushed on a 16 ms frame, not one by one. The three lists behind
the stream (everything received, what the filter admits, and the paused
backlog) live in `ui/stream/LogListPipeline.kt`: it owns trimming and the
pause/resume ordering, and emits list edits that the ViewModel mirrors onto
the `SnapshotStateList` on the main thread. The list is appended to and has its
prefix dropped when the ring buffer evicts rows — it never copies itself.

The pure side of the stream lives in `core/`:

| Piece | File | What it does |
| --- | --- | --- |
| `LogcatParser` | `core/logcat/` | threadtime + uid → `LogcatEntry`, with the year-boundary fix |
| `EntryAssembler` | `core/logcat/` | Turns parsed lines into entries with stable ids |
| `LogFilter` / `CompiledFilter` | `core/filter/` | The filter model and its compiled matcher |
| `CrashDetector` | `core/detect/` | The crash / native crash / ANR state machine |
| `SessionExporter` / `ImportCore` | `core/export/`, `core/importer/` | Text and zip export, and the import path |
| `ScrollRailMath` | `ui/stream/` | The rail's geometry — pure, so the drag mapping is testable |
| `LogListPipeline` | `ui/stream/` | Ring-buffer trimming and the paused backlog — pure, serialized by its own lock |

## The UI

`NavGraph.kt` selects the layout by window width. `InstrumentNavigation.kt` uses Mochi’s `MochiTabBar` for compact windows and `MochiNavigationRail` for wider windows. The bar hides while the keyboard is visible. Detail routes hide both controls.

`FilterBar.kt` is shared by live logs and session playback. `LogEntryDetail.kt` offers **Create filter** when called from the live view. The session list and replay toolbar share `SessionShareSheet.kt`. The immediate recording result uses `RecordingSavedSheet` instead.

Mochi 0.7.0 writes the scroll viewport during both the Compose lookahead pass and the actual measure pass. When a filter opens after scrolling, the target and current heights can repeatedly invalidate each other. The root build script applies `MochiViewportGuard` to the viewer and sample so only the actual pass updates the viewport. The original drag and spring animations still run.

When upgrading Mochi, check `OffsetOverscrollEffect` and run `MochiOverscrollTest` on Android. Remove the guard once the dependency handles lookahead itself. To check the original failure, scroll a saved session before expanding and collapsing the filter, then repeat on the live stream.

`StreamScreen.kt` owns state and gestures. The pure chrome — top bars,
banners, the jump buttons, the selection bar, the saved-session sheet — lives
in `StreamChrome.kt`, so those pieces can be reasoned about on their own.

`LogScrollRail.kt` is the right-edge rail. It draws a severity fingerprint of
the displayed list, a thumb sized to the viewport that can be dragged or
tapped, and a `Line N of M` readout. Its geometry is in `ScrollRailMath`, so
the drag mapping is unit tested; the rail itself only reports an index.

## Crash handling

The engine feeds each assembled entry directly to `CrashDetector`, a pure
state machine. Detection runs independently of UI filters and the shared
flow’s overflow policy. For a new signal, the engine identifies a recording
on the same device and passes `CrashRecorder` a way to read that device’s
history. The recorder applies the save and notification policies, persists
events and context, and sends notifications.

## The SDK

The SDK runs in a different process entirely — the host app's — and may only
read its own logs. It must never assume the viewer app is installed, never
ask for a permission, and never touch the network.

- `LogcatCaptureThread` reads `logcat --pid=<host PID>`.
- `SleuthCrashHandler` chains the host's existing `UncaughtExceptionHandler`.
- `AnrWatchdog` watches the main looper's heartbeat.
- `LogFileStore` keeps redacted ring files; `LogSharer` zips them for the
  user to share.
