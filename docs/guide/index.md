# Getting started

Install `LogSleuth-*.APK` from [GitHub Releases](https://github.com/shiaho777/LogSleuth/releases/latest) on Android 8.0 (API 26) or newer. Choose an entry point on the welcome screen.

| Goal | Welcome screen action | Device log access |
| --- | --- | --- |
| Investigate a fictional crash | Open sample report | None |
| Read a ZIP, TXT, or LOG file | Import a log file | None |
| Watch other apps’ live logs | Capture device logs | [Choose a log source](./log-access.md) |

To reopen the welcome screen, go to **Settings → About → Quick start**.

## Open a report

The sample checkout app crashes after the user taps Pay. Follow the bookmark to find out what happened.

1. Choose **Open sample report**. In **Bookmarks**, tap **Tapped Pay** to jump to the log near `User tapped Pay`.
2. Look for the next `Network` warning, `Quote response was missing total`. The main thread throws an exception 50 milliseconds later.
3. Open the event under **Crashes**. The exception says `Checkout total is missing`. The stack points to line 47 in `CheckoutActivity.confirm`.

You now have the user action, the missing response field, and the failing line of code. Reopen the sample or an imported file from **Sessions**.

## Capture device logs

1. Choose **Capture device logs** on the welcome screen or go to **Settings → Log source → Open setup guide**.
2. On an unrooted phone, start with Shizuku. With a computer you can also grant access over ADB. For a second device, follow the [remote setup guide](./remote-device.md).
3. In **Logs**, check the active source and stream status. Filter by app or level and confirm that the expected lines appear.

To send a developer a report, open **Report**, pick an app, and tap **Start recording**. Switch to the target app to reproduce the issue. If LogSleuth detects the selected app crashing, the report recording ends automatically. Otherwise, return to LogSleuth and tap **Finish recording**. Choose **Preview logs** to review the contents before sharing a ZIP or TXT file.

## Reading the list

| Action | Result |
| --- | --- |
| Tap a row | Inspect the message and raw line or [create a filter](./filters.md) |
| Long-press one row, then tap another | Select a range to copy or save |
| Drag the thumb on the right | Jump by line number. Each colored band shows the highest severity in that section |
| Tap the magnifier and enter a query | Search visible columns. Press Enter to jump to the next match |
| Tap **Pause** | Freeze the list while capture continues. Use **Pause recording** separately to pause file writes |
| Tap **Snapshot** or **Record** | Save existing logs or keep capturing new activity. See [Recording & crashes](./recording-and-crashes.md) |

Replay the tour from **Settings → About**. To reset preferences, go to **Settings → App preferences → Restore defaults**. This keeps saved sessions, crashes, and imported logs.

## Next

[Automation broadcasts](./automation.md) · [Local MCP](./local-mcp.md) · [Embed the SDK](./sdk.md) · [Report a problem](https://github.com/shiaho777/LogSleuth/issues/new?template=bug_report.yml)
