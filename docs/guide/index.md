# Getting started

Install `LogSleuth-0.6.0.APK` from [GitHub Releases](https://github.com/shiaho777/LogSleuth/releases/tag/v0.6.0) on Android 8.0 (API 26) or newer. Choose an entry point on the welcome screen.

| Goal | Welcome screen action | Device log access |
| --- | --- | --- |
| Investigate a fictional crash | Open sample report | None |
| Read a ZIP, TXT, or LOG file | Import a log file | None |
| Watch other apps’ live logs | Capture device logs | [Choose a log source](./log-access.md) |
| Reopen a recording or an import | View saved sessions | None |

To reopen the welcome screen, go to **Settings → About → Quick start**.

## Open a report

The sample checkout app crashes after the user taps Pay. Follow the bookmark to find out what happened.

1. Choose **Open sample report**. In **Bookmarks**, tap **Tapped Pay** to jump to the log near `User tapped Pay`.
2. Look for the next `Network` warning, `Quote response was missing total`. The main thread throws an exception 50 milliseconds later.
3. Open **Crashes** inside the session and tap the event. The exception says `Checkout total is missing`. The stack points to line 47 in `CheckoutActivity.confirm`.

You now have the user action, the missing response field, and the failing line of code. Reopen the sample or an imported file from **Sessions**.

## Capture device logs

1. Choose **Capture device logs** on the welcome screen or go to **Settings → Log source → Open setup guide**.
2. On an unrooted phone, start with Shizuku. With a computer you can also grant access over ADB. For a second device, follow the [remote setup guide](./remote-device.md).
3. In **Logs**, check the active source and stream status. Filter by app or level and confirm that the expected lines appear.

To send a developer a report, [select an app in Report](./recording-and-crashes.md#report-an-app-problem), tap **Next**, then **Start recording**. To keep a copy of something that already happened, use **Logs → Snapshot**.

## Find your way around

The five destinations are **Logs**, **Sessions**, **Report**, **Crashes** and **Settings**. Tap or drag along the floating bottom bar on a phone or the left rail on a wide screen. Narrow windows may show only icons. Dismiss the keyboard to bring the bottom bar back. Press Back from a detail screen to return to the list.

| Setting | What to try |
| --- | --- |
| **Settings → Stream & display** | Adjust **Log text size**, hide PID and TID in **Log columns** or turn on **Show full log lines**. |
| **Settings → App preferences** | Change **Theme** or **Language**. |
| **Settings → About** | Choose **Check for updates**, **Quick start** or **Replay guided tour**. |

### Theme and color

Open **Settings → App preferences**. **Theme** controls brightness. Choose **System** to follow your device, or select **Light** or **Dark**.

The development build uses teal by default. On Android 12 and later, turn on **Dynamic color** to use your system palette for the viewer and floating controls. Turn it off to return to teal without changing the brightness setting. Version 0.6.0 always uses system colors on these devices.

## Reading the list

| Action | Result |
| --- | --- |
| Tap a row | Inspect the message and raw line or [create a filter](./filters.md) |
| Long-press one row, then tap another | Select a range to copy or save |
| Drag the thumb on the right | Jump by line number. Each colored band shows the highest severity in that section |
| Tap the magnifier and enter a query | Search visible columns. Press Enter to jump to the next match |
| Tap **Pause** | Freeze the list while capture continues. Use **Pause recording** separately to pause file writes |
| Tap **Snapshot** or **Record** | Save existing logs or keep capturing new activity. See [Recording & crashes](./recording-and-crashes.md) |

To reset preferences, go to **Settings → App preferences → Restore defaults**. This keeps saved sessions, crashes, and imported logs.

## Can’t find your recording or bookmark?

| Symptom | Where to look |
| --- | --- |
| Only imported files appear | Clear the search in **Sessions** and select **All** or **Captured**. |
| The notification has no bookmark button | Check that the recording bar says **Recording**, allow notifications for LogSleuth and expand the recording notification. |
| You want to find the map retries in the screenshots | The gallery uses demo data. The built-in report shows a checkout crash. Search for `missing` to find both the warning and the exception. |

## Next

[Automation broadcasts](./automation.md) · [Local MCP](./local-mcp.md) · [Embed the SDK](./sdk.md) · [Report a problem](https://github.com/shiaho777/LogSleuth/issues/new?template=bug_report.yml)
