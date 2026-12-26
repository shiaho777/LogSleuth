<div align="center">
  <h1><img src="docs/brand/logsleuth.svg" width="100%" alt="LogSleuth"></h1>
  <p><strong>A modern, powerful and intuitive Android log viewer.</strong></p>
  <p>Record Android app logs on your phone or tablet. Pick an app, watch Logcat live, then replay or share the session.</p>
  <p>
    <a href="https://github.com/shiaho777/LogSleuth/releases/latest"><strong>Download APK</strong></a> ·
    <a href="#quick-start">Quick start</a> ·
    <a href="https://shiaho777.github.io/LogSleuth/guide/">User guide</a> ·
    <a href="#embedding-the-sdk">SDK</a>&nbsp;·&nbsp;<a href="#local-mcp">MCP</a>&nbsp;·&nbsp;<a href="README.zh-CN.md">简体中文</a>
  </p>
</div>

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

## Why LogSleuth

**Designed for phones and tablets**<br>
Choose light or dark mode in a Material 3 Expressive interface. Hide columns to make room for longer messages.

**[Live logs](docs/guide/index.md#reading-the-list)**<br>
Drag the colored rail to clusters of warnings and errors. Pause the list to read at your own pace while recording continues.

**[Filters and search](docs/guide/filters.md)**<br>
Create a filter from a single line. Narrow the stream by app, level, tag or regex and save presets for later. Search highlights matches without changing what gets recorded.

**[Recording and playback](docs/guide/recording-and-crashes.md)**<br>
Take a snapshot of what just happened or start recording and add bookmarks from the notification. Tap a bookmark during playback to read the surrounding lines.

**[Log sources](#capture-device-logs)**<br>
Capture local logs with Shizuku, an ADB grant or root. Connect another Android device or import a log file someone sent you.

**[Crash and ANR detection](docs/guide/recording-and-crashes.md#crash-and-anr-detection)**<br>
Detect Java crashes, native crashes and ANRs with stack traces and nearby logs. Choose what to save and when to get notified for each type.

## Advanced features

- **[Remote devices](docs/guide/remote-device.md)** · Watch and record logs from another phone, tablet or TV over classic TCP ADB on a trusted network.
- **[Automation rules](docs/guide/automation.md)** · Forward matching lines to a specific app with a targeted broadcast to trigger a Tasker or MacroDroid action.

### Local MCP

In **Settings → Local MCP**, tap **Start local port**. Copy the connection URL into an AI client that supports Streamable HTTP on the same phone. Try asking it to find a specific event.

> Find the first occurrence of `timeout` in my latest recording. Show the line number, timestamp and five lines on either side.

The URL lets a client read logs, change settings and delete sessions. Share it only with trusted clients and copy a fresh URL after a restart. [Direct connection and Termux setup](docs/guide/local-mcp.md) · [0.5.0 migration notes](docs/releases/v0.5.0.md)

### Embedding the SDK

`logsleuth-sdk` captures only the host app’s logs, Java crashes and ANRs. It requests no Android permissions and makes no network calls. Users can share a ZIP directly from your app without installing the viewer.

[SDK integration guide](docs/guide/sdk.md) · [Sample application](sample/src/main/java/io/github/shiaho777/logsleuth/sample/SampleApp.kt)

## Quick start

Install `LogSleuth-*.APK` from [GitHub Releases](https://github.com/shiaho777/LogSleuth/releases/latest) on Android 8.0 or newer. [What’s new in 0.6.0](docs/releases/v0.6.0.md)

1. **Connect a log source.** Choose **Capture device logs** on the welcome screen. On an unrooted phone, start [Shizuku](docs/guide/log-access.md#shizuku) and grant LogSleuth access.
2. **Choose an app and record.** In **Logs**, tap **All apps** and select your app. Once you see its logs, tap **Record**. The recording includes matching lines already in the buffer.
3. **Mark a moment.** Switch to the app and use it as usual. Add a bookmark from the recording notification whenever you want to remember an action.
4. **Replay or share.** Stop recording and open the result in **Sessions**. Tap a bookmark to jump back to that moment or export the session as TXT or ZIP.

Already have a ZIP, TXT or LOG file? Choose **Import a log file** on the welcome screen. You can also choose **Open sample report** to try playback. Both work without device log access.

### Capture device logs

If you skipped the welcome screen, go to **Settings → Log source → Open setup guide**.

| Local access | When to use it |
| --- | --- |
| [Shizuku](docs/guide/log-access.md#shizuku) | Recommended on an unrooted phone, especially for per-app filtering and background monitoring. |
| [ADB grant](docs/guide/log-access.md#adb-grant) | If you have a computer. On Android 13+, keep LogSleuth on screen when starting or reconnecting the stream. |
| [Root](docs/guide/log-access.md#root) | On a rooted phone, turn on **Use root** and approve the request in your root manager. |

**Sending a bug report?** Open **Report** and pick an app. Return to **Recently used** for repeat captures. Tap **Start recording** and reproduce the issue. Recording ends automatically if LogSleuth detects the target app crashing. Otherwise, tap **Finish recording**. Use **Preview logs** before sharing.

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
