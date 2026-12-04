---
layout: home

hero:
  name: LogSleuth
  text: Capture and replay Android crashes
  tagline: Keep the logs and bookmarks around a failure, then share a report another person can open. Android 8.0 and newer.
  actions:
    - theme: brand
      text: Download Android APK
      link: https://github.com/shiaho777/LogSleuth/releases/latest
    - theme: alt
      text: Open your first report
      link: /guide/
    - theme: alt
      text: Embed the SDK
      link: https://github.com/shiaho777/LogSleuth#embedding-the-sdk

features:
  - icon: <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 5h16v14H4z"/><path d="M8 9h8M8 13h5"/></svg>
    title: A rail for the whole buffer
    details: The right edge carries a severity fingerprint of everything you have buffered, a thumb you can drag, and a readout of exactly where you are. Error clusters show up without scrolling or searching.
  - icon: <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3l8 4v5c0 5-3.5 8.5-8 10-4.5-1.5-8-5-8-10V7z"/></svg>
    title: No root required
    details: Shizuku, an opt-in root shell, or a single ADB grant. Auto mode prefers Shizuku, so an unrooted phone never sees a grant dialog it did not ask for.
  - icon: <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 18h4l3-9 4 13 2-6h3"/></svg>
    title: Crash and ANR detection
    details: Java crashes, native tombstones and ANRs are detected while you watch, with the surrounding lines kept next to the event.
  - icon: <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="4" width="18" height="16" rx="2"/><path d="M7 9h10M7 13h6"/></svg>
    title: Record and replay
    details: Sessions record with the filter you are actually looking at, survive a reboot, and replay line by line.
  - icon: <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3v12"/><path d="M8 11l4 4 4-4"/><path d="M4 19h16"/></svg>
    title: Zero-permission SDK
    details: logsleuth-sdk records your app's own logs, crashes and ANRs with no permissions and no network, then zips them for the user to send you.
  - icon: <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg>
    title: Built for reading
    details: Per-frame appends instead of copies, a 20k-line ring buffer, live column toggles, level sets, rule stacks, and an export that matches what you see.
---

<div class="wta-home">

## Two halves that work together

**The viewer app** is a live reader for the whole device log. Grant it access once
— Shizuku, root, or an ADB grant — and it streams every buffer your phone
writes: `main`, `system`, `crash` and `events`.

**`logsleuth-sdk`** is the other direction. Drop it into your own app and it
records that app's logs, crashes and ANRs with **zero permissions and zero
network**, then packages them into a zip your users can send you. LogSleuth
opens those zips directly.

## Install

The guided tour takes you from pausing live logs to finding the source line of a sample crash. [Read the 0.5.1 release notes](/releases/v0.5.1).

[Download the APK from GitHub Releases](https://github.com/shiaho777/LogSleuth/releases/latest). F-Droid and Google Play distribution are planned.

## Community

| Platform | Link |
| --- | --- |
| GitHub | [github.com/shiaho777/LogSleuth](https://github.com/shiaho777/LogSleuth) |
| Bilibili | [space.bilibili.com/2127032909](https://space.bilibili.com/2127032909) |
| QQ Group | 1127256026 — [tap to join](https://qm.qq.com/q/Gzj7CpirAs) |

## Where to go next

- [Getting started](/guide/) — open a report or capture logs on your device
- [Log access](/guide/log-access) — Shizuku, root and the ADB grant, compared
- [Filters & rules](/guide/filters) — levels, queries, rule stacks, presets
- [Recording & crashes](/guide/recording-and-crashes) — sessions, detection, export
- [Automation broadcasts](/guide/automation) — log matches into Tasker/MacroDroid
- [Remote device](/guide/remote-device) — read a second device over wireless ADB
- [Developer docs](/developer/) — architecture, recipes and the release runbook

</div>
