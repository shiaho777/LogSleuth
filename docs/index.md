---
layout: home

hero:
  name: LogSleuth
  text: Record and replay Android logs
  tagline: Bookmark a failure, inspect the surrounding logs, and share a report another person can open. Android 8.0 and newer.
  actions:
    - theme: brand
      text: Download Android APK
      link: https://github.com/shiaho777/LogSleuth/releases/latest
    - theme: alt
      text: Open your first report
      link: /guide/
    - theme: alt
      text: Embed the SDK
      link: /guide/sdk

features:
  - icon: <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 5h16v14H4z"/><path d="M8 9h8M8 13h5"/></svg>
    title: Follow a bookmark
    details: Open the sample checkout report and follow the Pay action from a warning to the stack trace.
    link: /guide/
  - icon: <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3l8 4v5c0 5-3.5 8.5-8 10-4.5-1.5-8-5-8-10V7z"/></svg>
    title: Choose a log source
    details: Use Shizuku or an ADB grant on an unrooted phone. On rooted devices, you can opt into root access.
    link: /guide/log-access
  - icon: <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 18h4l3-9 4 13 2-6h3"/></svg>
    title: Find an error
    details: Filter by app, level, or keyword. Use the colored rail to jump to clusters of errors.
    link: /guide/filters
  - icon: <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="4" width="18" height="16" rx="2"/><path d="M7 9h10M7 13h6"/></svg>
    title: Record and replay
    details: Save a snapshot or record a reproduction. Review Java crashes, native crashes, and ANRs.
    link: /guide/recording-and-crashes
  - icon: <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3v12"/><path d="M8 11l4 4 4-4"/><path d="M4 19h16"/></svg>
    title: Query logs with an agent
    details: Connect an MCP client on the same phone and ask for the lines surrounding an error.
    link: /guide/local-mcp
  - icon: <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg>
    title: Embed the SDK
    details: Capture your app’s own logs, Java crashes, and ANRs without adding permissions or network calls.
    link: /guide/sdk
---

<div class="wta-home">

## Download and upgrade

Install `LogSleuth-*.APK` from [GitHub Releases](https://github.com/shiaho777/LogSleuth/releases/latest). If you already use MCP through Termux, see the [0.5.0 migration notes](/releases/v0.5.0).

[Browse the screenshot gallery](/screenshots/README)

## More workflows

- [Read a second device](/guide/remote-device) · Connect a phone, tablet, or TV over classic TCP ADB.
- [Automation broadcasts](/guide/automation) · Send matching lines to Tasker or MacroDroid.
- [Developer docs](/developer/) · Explore the architecture, build, and release process.

## Community

| Platform | Link |
| --- | --- |
| GitHub | [github.com/shiaho777/LogSleuth](https://github.com/shiaho777/LogSleuth) |
| Bilibili | [space.bilibili.com/2127032909](https://space.bilibili.com/2127032909) |
| QQ Group | 1127256026 — [tap to join](https://qm.qq.com/q/Gzj7CpirAs) |

</div>
