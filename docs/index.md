---
layout: home

hero:
  name: LogSleuth
  text: Capture logs and track down Android crashes
  tagline: Follow a crash from the last tap to the failing line. Try the sample first or record an app on your phone or tablet.
  actions:
    - theme: brand
      text: Download APK
      link: https://github.com/shiaho777/LogSleuth/releases/latest
    - theme: alt
      text: Record logs
      link: '#record-your-first-session'
    - theme: alt
      text: Guide
      link: /guide/

features:
  - icon: <svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 5h16M4 10h9M4 15h6M4 20h9M16 12l5 3-5 3z"/></svg>
    title: Live Logcat
    details: Drag the colored rail to a burst of warnings. Pause the list to read a message while recording continues.
    link: /guide/#reading-the-list
  - icon: <svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M3 6h9m4 0h5M3 12h3m4 0h11M3 18h12m4 0h2M12 4v4M10 10v4M15 16v4"/></svg>
    title: Filters and search
    details: Tap a line to build a filter. Save it as a preset, then search within the results without changing the recording.
    link: /guide/filters
  - icon: <svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M21 12a9 9 0 1 1-18 0 9 9 0 1 1 18 0M16 12a4 4 0 1 1-8 0 4 4 0 1 1 8 0"/></svg>
    title: Snapshots and recordings
    details: Save the buffer by app, select a few lines or record what happens next. Mark key moments from the notification.
    link: /guide/recording-and-crashes
  - icon: <svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M8 3h8q2 0 2 2v14q0 2-2 2H8q-2 0-2-2V5q0-2 2-2M11 18h2"/></svg>
    title: Log access
    details: Use Shizuku for per-app logs on an unrooted phone. You can also use an ADB grant or opt into root access.
    link: /guide/log-access
  - icon: <svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M3 12h4l3-8 4 16 3-8h4"/></svg>
    title: Crashes and ANRs
    details: Review Java crashes, native crashes and ANRs alongside nearby logs. Choose which events trigger a notification.
    link: /guide/recording-and-crashes#crash-and-anr-detection
  - icon: <svg aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M5 4h14v17l-7-5-7 5zM9 9h6"/></svg>
    title: Session playback
    details: Jump to a bookmark and read the lines before and after it. Import a ZIP, TXT or LOG file without granting log access.
    link: /guide/
---

## Record your first session

Install `LogSleuth-0.6.3.APK` from [GitHub Releases](https://github.com/shiaho777/LogSleuth/releases/tag/v0.6.3) on Android 8.0 or newer. [What’s new in 0.6.3](/releases/v0.6.3)

1. Choose **Capture device logs** and [connect a log source](/guide/log-access). In **Logs**, check that the status says **Streaming**.
2. Tap **All apps** (or **Apps**) and select your app. Once you see its logs, tap **Record**.
3. Reproduce the problem. Tap **Bookmark** in the recording notification to mark a key action.
4. Tap the square stop button in the recording bar, then **Preview logs → Bookmarks**. Tap your bookmark to read the surrounding lines.

To send a report for one app, use [Report → Next → Start recording](/guide/recording-and-crashes#report-an-app-problem) after selecting the app.

[Browse the screenshots](/screenshots/README) · [Try the sample without granting access](/guide/#open-a-report)

## More ways to use LogSleuth

- [Remote devices](/guide/remote-device) · Record logs from another phone, tablet or TV over classic TCP ADB on a trusted network.
- [Automation](/guide/automation) · Trigger a Tasker or MacroDroid action when a line matches your rule.
- [Local MCP](/guide/local-mcp) · Connect an AI client on the same phone to search logs by keyword or line number. [Termux setup](/guide/local-mcp#termux-clients-that-use-stdio)
- [Embed the SDK](/guide/sdk) · Let users share logs from your app. The SDK needs no Android permissions and makes no network calls.

## Community

[Developer docs](/developer/) · [GitHub](https://github.com/shiaho777/LogSleuth) · [Bilibili](https://space.bilibili.com/2127032909) · [QQ group 1127256026](https://qm.qq.com/q/Gzj7CpirAs)
