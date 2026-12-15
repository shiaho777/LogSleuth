<div align="center">
  <h1>LogSleuth</h1>
  <img src="docs/screenshots/app-icon.svg" width="88" height="88" alt="LogSleuth’s magnifier over log lines">
  <p><strong>Record Android logs, bookmark a failing action, and replay the lines leading up to a crash.</strong></p>
  <p>Android 8.0 and newer. Explore the sample or import a report without device log access.</p>
  <p>
    <a href="https://github.com/shiaho777/LogSleuth/releases/latest">Download APK</a> ·
    <a href="#quick-start">Quick start</a> ·
    <a href="#local-mcp">Local MCP</a> ·
    <a href="#embedding-the-sdk">Embed the SDK</a> ·
    <a href="README.zh-CN.md">简体中文</a>
  </p>
  <p>
    <a href="https://github.com/shiaho777/LogSleuth/actions/workflows/ci.yml"><img src="https://github.com/shiaho777/LogSleuth/actions/workflows/ci.yml/badge.svg" alt="View build and test status"></a>
    <a href="LICENSE"><img src="https://img.shields.io/badge/license-Apache--2.0-245c52" alt="Read the Apache 2.0 license"></a>
  </p>
</div>

<table align="center">
  <tr>
    <td width="25%" align="center" valign="top"><a href="docs/screenshots/viewer-fd19e78/04-live-home.png"><img src="docs/screenshots/viewer-fd19e78/04-live-home.png" width="160" alt="The main Logs tab is streaming with all levels and apps visible."></a><br><sub>Live logs home</sub></td>
    <td width="25%" align="center" valign="top"><a href="docs/screenshots/viewer-fd19e78/13-session-replay.png"><img src="docs/screenshots/viewer-fd19e78/13-session-replay.png" width="160" alt="Read the fictional checkout crash in its original timeline."></a><br><sub>Replay a session</sub></td>
    <td width="25%" align="center" valign="top"><a href="docs/screenshots/viewer-fd19e78/23-crash-stack.png"><img src="docs/screenshots/viewer-fd19e78/23-crash-stack.png" width="160" alt="Open the Sleuth Sample crash and read the exception stack."></a><br><sub>Read the stack trace</sub></td>
    <td width="25%" align="center" valign="top"><a href="docs/screenshots/viewer-fd19e78/20-report-ready.png"><img src="docs/screenshots/viewer-fd19e78/20-report-ready.png" width="160" alt="The report shows the captured crash and offers preview, share, and save actions."></a><br><sub>Captured report</sub></td>
  </tr>
</table>

[Browse all 29 screenshots](docs/screenshots/README.md) · [0.5.0 changes and MCP migration](docs/releases/v0.5.0.md)

## Quick start

Install `LogSleuth-*.APK` from [GitHub Releases](https://github.com/shiaho777/LogSleuth/releases/latest). Try finding out why the checkout app in the sample crashes.

1. Choose **Open sample report** on the welcome screen to open a fictional checkout session.
2. In **Bookmarks**, tap **Tapped Pay** to jump to the log. The next warning reads `Quote response was missing total`.
3. Open the event under **Crashes**. The stack points to `CheckoutActivity.kt:47`, where the app tried to confirm the payment without a total.

Already have a ZIP, TXT, or LOG file? Choose **Import a log file**. Reopen it later from **Sessions**.

## Capture device logs

Choose **Capture device logs** on the welcome screen or go to **Settings → Log source → Open setup guide**.

| Your setup | How to capture |
| --- | --- |
| Unrooted phone | Start [Shizuku](docs/guide/log-access.md#shizuku) and grant access to LogSleuth. A good fit for background crash monitoring. |
| Computer available | Use an [ADB grant](docs/guide/log-access.md#adb-grant). On Android 13+, keep LogSleuth on screen when the stream starts or reconnects. |
| Rooted phone | Turn on [Use root](docs/guide/log-access.md#root) and approve the request in your root manager. |
| Second phone, tablet, or TV | [Connect the remote device](docs/guide/remote-device.md) over classic TCP ADB on a trusted network. |

**Sending a bug report?** Open **Report**, pick an app, and tap **Start recording**. Reproduce the issue. If LogSleuth detects the target app crashing, it finishes the recording automatically. Otherwise, tap **Finish recording**. Use **Preview logs** before sharing a ZIP or TXT file.

**Investigating it yourself?** In **Logs**, [filter by app, level, or keyword](docs/guide/filters.md). Use **Snapshot** to save an incident already in the buffer. To capture a new one, tap **Record**, add a bookmark from the notification, then [replay the session and inspect crashes and ANRs](docs/guide/recording-and-crashes.md).

## Local MCP

Start the local port in **Settings → Local MCP**. Copy the connection URL into a Streamable HTTP client on the same phone. Try this prompt.

> Open the LogSleuth sample report. Find the first warning after the user tapped Pay. Give me its line number and the exception that followed.

The URL lets a client read logs, change settings, and delete sessions. Share it only with trusted clients and copy a fresh URL after a restart. [Direct connection and Termux setup](docs/guide/local-mcp.md)

## Embedding the SDK

`logsleuth-sdk` captures the host app’s own logs, Java crashes, and ANRs. It requests no Android permissions and makes no network calls. Users can share a ZIP directly from your app without installing the viewer.

Follow the [SDK guide](docs/guide/sdk.md) for Maven setup, initialization, redaction, and an import test, or see the [sample application](sample/src/main/java/io/github/shiaho777/logsleuth/sample/SampleApp.kt).

## Build and contribute

Use **JDK 21** to match CI and install **Android SDK platform 36**.

```bash
git clone https://github.com/shiaho777/LogSleuth.git
cd LogSleuth
python3 scripts/check_string_parity.py
./gradlew assembleDebug test lint
```

The viewer APK is written to `app/build/outputs/apk/debug/app-debug.apk`. The SDK sample APK is under `sample/build/outputs/apk/debug/`. See the [contribution guide](CONTRIBUTING.md) for changes to the viewer, SDK, tests, or translations, and the [developer guide](docs/developer/index.md) for architecture.

## Help and privacy

The viewer stores captures locally and uses network access for updates, remote ADB, and local MCP. Check for tokens, account details, and other private data before sharing. [Automation rules](docs/guide/automation.md) forward matching lines to an app you select. With MCP, your client configuration determines whether logs reach a model provider.

[User guide](https://shiaho777.github.io/LogSleuth/guide/) · [Report a bug](https://github.com/shiaho777/LogSleuth/issues/new?template=bug_report.yml) · [Issues](https://github.com/shiaho777/LogSleuth/issues) · [QQ 1127256026](https://qm.qq.com/q/Gzj7CpirAs) · [Bilibili](https://space.bilibili.com/2127032909) · [Apache 2.0 license](LICENSE)
