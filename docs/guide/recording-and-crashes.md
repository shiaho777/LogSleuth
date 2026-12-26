# Recording & crashes

| Situation | Action |
| --- | --- |
| The issue just happened and the lines are still visible | **Logs → Snapshot** saves existing logs as a session |
| You are about to reproduce a failure | **Logs → Record** saves matching buffered lines and continues capturing |
| A developer needs a report about one app | **Report** guides you through app selection, recording, and preview |
| You do not know when the next crash will occur | **Settings → Crash detection → Watch for crashes in the background** |

## Save something that just happened

- **Whole buffer or selected apps.** Tap **Snapshot** beside the live status. In **Save to session**, choose **All logs** or **Per app**. Check the line count and tap **Save**. The snapshot reads the retained buffer, including lines hidden by filters and new lines waiting while the list is paused.
- **Just a few lines.** Long-press the first line in **Logs**, tap the last one and check the selection count. Tap **Save** on the selection bar. This saves only the selected range.

## Report an app problem

1. Open **Report** and search for the app. Clear the query to see **Recently used**. LogSleuth remembers up to eight apps per device, with separate histories for local and remote captures.
2. Select the app and tap **Next → Start recording**. Look for **Recording** and the line count. If another recording is running, tap **View active recording** and finish it first.
3. For a local app, tap **Open target app** or switch to it manually. For a remote app, perform the steps on the connected device.
4. Return and tap **Finish recording**. If LogSleuth detects a crash in the selected app, it stops the report recording and shows **Crash captured**. An ordinary recording started in **Logs** does not use this stop condition.
5. Tap **Preview logs** and check the lines around the problem. Return to the report and choose **Share ZIP**, **Share TXT** or **View in Sessions**.

Report uses the selected app and enabled rules. To record with additional temporary filters, start in **Logs**.

## Recording a session

1. In **Logs**, check the source and [filters](./filters.md), then tap **Record**. The quick settings tile and floating controls also start recordings, using only the enabled rules.
2. Switch to the target app. Tap **Bookmark** in the recording notification at the moment you want to revisit. To use **Floating controls**, enable them under **Settings → Recording & export** and allow display over other apps.
3. In **Logs**, tap the square stop button on the recording bar. In **Recording saved**, check the line count and tap **Preview logs**. Select **Bookmarks** and tap an entry to jump to nearby lines.

**Which pause button?** **Pause** next to the stream status freezes the list while recording continues. **Pause recording** on the recording bar suspends file writes. **Resume recording** skips the paused interval.

### Why a recording stops or shows a gap

- **Limits.** Set the maximum size and duration in **Settings → Recording & export → Recording limits**. The default size limit is 64 MB. A duration of 0 means unlimited.
- **Device changes.** Each recording follows one device. Switching devices or losing the remote connection ends and saves the recording.
- **Gaps.** During bursts, the recorder recovers missing entries from the buffer. If entries have expired, the session and export show a gap count measured before filtering.

## Crash and ANR detection

| Kind | Log markers |
| --- | --- |
| Java crash | `FATAL EXCEPTION` under the `AndroidRuntime` tag |
| Native crash | `Fatal signal` and tombstone markers |
| ANR | `ANR in <package>` or the `am_anr` event |

In **Settings → Crash detection**, configure saving and notifications separately for each type. To keep a history quietly, leave saving on and turn off alerts. Repeated failures of the same type in one app are grouped in notification counts.

If events appear without an alert, check **Crash notifications**. When Android notifications are blocked, tap **Open system notification settings**. If an app is missing, review **Ignored apps**.

In **Crashes**, long-press an app and choose **Copy package name**. Tap the app to see its events, then open an event to search the stack and saved surrounding logs. Use the arrows to move between matches. **More** offers ZIP and text export and, for captured events, controls for notifications and ignoring the app.

History holds up to 500 events. Events older than 30 days are removed along with their context files. Export any reports you need to keep longer.

## The background crash watch

The watch uses a foreground service after you leave LogSleuth and attempts to restart after a reboot. If Android refuses the service start, Settings shows the watch as paused. Reopen LogSleuth or toggle the watch off and on.

With an [ADB grant](./log-access.md) on Android 13+, an approved stream can keep running in the background. Starting or reconnecting requires bringing LogSleuth back on screen. Use Shizuku or authorized root for background reconnects.

## Sharing and export

1. In **Sessions**, use **Captured** for recordings and snapshots or **Imported** for files. Tap **⋮ → Share logs** on the session row. During playback, use the share icon or **More → Share logs** on a narrow screen. **Rename** is in the same toolbar or menu.
2. Check the session name and line count. **Share ZIP** and **Share TXT** open Android’s share sheet. **Save to file** opens the file picker to save a ZIP. Replay filters and searches leave the full session intact.
3. Review the file before sending it. To omit device information from a ZIP, turn off **Settings → Recording & export → Include device info in ZIP exports**. Check **Include app info in crash ZIP exports** separately.

For a single crash, open the event. **Share logs** sends the stack and saved context, using a text file for long reports. Use **More → Save ZIP archive** or **Save plain text** to keep a local copy.

To open a report from another device or the [SDK](./sdk.md), choose **Import a log file** on the welcome screen or **Import** in **Sessions**.
