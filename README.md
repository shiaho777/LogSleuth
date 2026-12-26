<div align="center">
  <h1><img src="docs/brand/logsleuth.svg" width="100%" alt="LogSleuth"></h1>
  <p><strong>Capture Android logs and track down app crashes</strong></p>
  <p>Pick an app, reproduce the problem and send the developer a log file. You can also open a report on your phone or tablet.</p>
  <p>
    <a href="https://github.com/shiaho777/LogSleuth/releases/latest"><strong>Download APK</strong></a> ·
    <a href="#quick-start">Quick start</a> ·
    <a href="https://shiaho777.github.io/LogSleuth/guide/">User guide</a> ·
    <a href="#embedding-the-sdk">SDK</a>&nbsp;·&nbsp;<a href="#local-mcp">MCP</a>&nbsp;·&nbsp;<a href="README.zh-CN.md">简体中文</a>
  </p>
</div>

## Quick start

Install [LogSleuth 0.6.0](https://github.com/shiaho777/LogSleuth/releases/tag/v0.6.0) on Android 8.0 or newer. Choose `LogSleuth-0.6.0.APK` under **Assets**. The SDK and Termux downloads are optional.

### Try a checkout crash without granting access

1. Tap **Open sample report** on the welcome screen. Already past it? Go to **Settings → About → Quick start**.
2. In the session, tap **Bookmarks → Tapped Pay**. The log jumps to the checkout action. Look for the next warning from `Network`, **Quote response was missing total**.
3. Open **Crashes** in that session and tap the event. The stack points to `CheckoutActivity.kt:47`. You can reopen the sample from **Sessions**.

### Record an app on your device

1. Tap **Capture device logs** on the welcome screen. [Set up one log source](#capture-device-logs) and wait for **Logs** to open. If setup stays open, tap **Continue**.
2. In **Logs**, tap **All apps** (**Apps** on narrow screens) and choose your app. Check that its lines appear, then tap **Record**. The recording includes matching lines already in the buffer.
3. Reproduce the problem. Tap **Bookmark** in the recording notification to mark an action. Back in **Logs**, use the square stop button on the recording bar.
4. Tap **Preview logs**. Search for a message or open **Bookmarks** to check the surrounding lines. To share later, open **Sessions → ⋮ → Share logs** on that recording.

The screenshots below use a separate map download example. The search for `Retry` highlights two attempts after HTTP 503.

<p align="center">
  <a href="docs/screenshots/v0.6.0/en-phone/recording.png"><img src="docs/screenshots/v0.6.0/en-phone/preview/recording.jpg" width="23%" alt="Phone · Record logs with the Trail tag filter"></a>
  <a href="docs/screenshots/v0.6.0/en-phone/search.png"><img src="docs/screenshots/v0.6.0/en-phone/preview/search.jpg" width="23%" alt="Phone · Find both retries in the live stream"></a>
  <a href="docs/screenshots/v0.6.0/en-phone/saved.png"><img src="docs/screenshots/v0.6.0/en-phone/preview/saved.jpg" width="23%" alt="Phone · Preview a recording or share it as ZIP or TXT"></a>
  <a href="docs/screenshots/v0.6.0/en-phone/dark.png"><img src="docs/screenshots/v0.6.0/en-phone/preview/dark.jpg" width="23%" alt="Phone · Replay the offline map update in dark mode"></a>
</p>
<p align="center">Phone · Record, search, share and replay</p>

<p align="center">
  <a href="docs/screenshots/v0.6.0/en-tablet/filters.png"><img src="docs/screenshots/v0.6.0/en-tablet/preview/filters.jpg" width="47%" alt="Tablet · Expand the filter fields"></a>
  <a href="docs/screenshots/v0.6.0/en-tablet/inspector.png"><img src="docs/screenshots/v0.6.0/en-tablet/preview/inspector.jpg" width="47%" alt="Tablet · Inspect a line beside the log list in landscape"></a>
</p>
<p align="center">Tablet · Filter logs and inspect a line in landscape</p>

<p align="center"><a href="docs/screenshots/README.md">All phone and tablet screenshots ↗</a></p>

## Find the right tool

Tap or drag across the floating tabs on phones or the left rail on wide screens. If the keyboard hides the bottom tabs, dismiss it first.

| Goal | Where to start |
| --- | --- |
| Read a ZIP, TXT or LOG file | **Import a log file** on the welcome screen or **Sessions → Import**. [No log access required](docs/guide/index.md#open-a-report). |
| Keep only a few lines | Long-press a line in **Logs**, tap the other end of the range and choose **Save**. **Snapshot → All logs** includes hidden lines too. |
| Find a repeated error | Tap a live line and choose **Create filter**, or [search within the results](docs/guide/filters.md) without changing the recording. |
| Catch an intermittent crash | Enable **Settings → Crash detection → Watch for crashes in the background**. In **Crashes**, long-press an app and choose **Copy package name**. |
| Inspect a saved session | Open **Sessions** and tap a recording. [Replay, rename or export it](docs/guide/recording-and-crashes.md#sharing-and-export). |

### Send a bug report

In **Report**, select an app and tap **Next → Start recording**. Tap **Open target app** or switch to it yourself. For a remote capture, reproduce the problem on the connected device.

If LogSleuth detects a crash in the selected app, the report recording stops automatically. Otherwise, return and tap **Finish recording**. Check **Preview logs** before choosing **Share ZIP** or **Share TXT**. For the next report, clear the app search to see **Recently used**.

[What’s new in 0.6.0](docs/releases/v0.6.0.md) · [Recording and crashes](docs/guide/recording-and-crashes.md)

### Capture device logs

If you skipped the welcome screen, go to **Settings → Log source → Open setup guide**.

| Local access | When to use it |
| --- | --- |
| [Shizuku](docs/guide/log-access.md#shizuku) | Recommended on an unrooted phone, especially for per-app filtering and background monitoring. |
| [ADB grant](docs/guide/log-access.md#adb-grant) | If you have a computer. On Android 13+, keep LogSleuth on screen when starting or reconnecting the stream. |
| [Root](docs/guide/log-access.md#root) | On a rooted phone, turn on **Use root** and approve the request in your root manager. |

## Advanced features

- **[Remote devices](docs/guide/remote-device.md)** · Watch and record logs from another phone, tablet or TV over classic TCP ADB on a trusted network.
- **[Automation rules](docs/guide/automation.md)** · Forward matching lines to a specific app with a targeted broadcast to trigger a Tasker or MacroDroid action.

### Local MCP

In **Settings → Local MCP**, tap **Start local port**. Copy the connection URL into an AI client that supports Streamable HTTP on the same phone. Try this request after recording a session.

> Find the first occurrence of `timeout` in my latest recording. Show the line number, timestamp and five lines on either side.

The URL lets a client read logs, change settings and delete sessions. Share it only with trusted clients and copy a fresh URL after a restart. [Direct connection and Termux setup](docs/guide/local-mcp.md)

### Embedding the SDK

`logsleuth-sdk` captures only the host app’s logs, Java crashes and ANRs. It requests no Android permissions and makes no network calls. Users can share a ZIP directly from your app without installing the viewer.

[SDK integration guide](docs/guide/sdk.md) · [Sample application](sample/src/main/java/io/github/shiaho777/logsleuth/sample/SampleApp.kt)

## Community and contributions

[Report a bug](https://github.com/shiaho777/LogSleuth/issues/new?template=bug_report.yml) · [Issues](https://github.com/shiaho777/LogSleuth/issues) · [QQ 1127256026](https://qm.qq.com/q/Gzj7CpirAs) · [Bilibili](https://space.bilibili.com/2127032909)

### Help and privacy

The viewer stores captures locally and uses network access for updates, remote ADB and local MCP. Check for tokens, account details and other private data before sharing. Automation rules forward matching lines to an app you select. With MCP, your client configuration determines whether logs reach a model provider.

### Build and contribute

Use **JDK 21** to match CI and install **Android SDK platform 36**.

```bash
git clone https://github.com/shiaho777/LogSleuth.git
cd LogSleuth
python3 scripts/check_string_parity.py
./gradlew assembleDebug test lint
```

The viewer APK is written to `app/build/outputs/apk/debug/app-debug.apk`. The SDK sample APK is under `sample/build/outputs/apk/debug/`. See the [contribution guide](CONTRIBUTING.md) for changes to the viewer, SDK, tests or translations, and the [developer guide](docs/developer/index.md) for architecture.

[![Build and test status](https://github.com/shiaho777/LogSleuth/actions/workflows/ci.yml/badge.svg)](https://github.com/shiaho777/LogSleuth/actions/workflows/ci.yml)
[![Apache 2.0 license](https://img.shields.io/badge/license-Apache--2.0-006a60)](LICENSE)
