# Recording & crashes

| Situation | Action |
| --- | --- |
| The issue just happened and the lines are still visible | **Logs → Snapshot** saves existing logs as a session |
| You are about to reproduce a failure | **Logs → Record** saves matching buffered lines and continues capturing |
| A developer needs a report about one app | **Report** guides you through app selection, recording, and preview |
| You do not know when the next crash will occur | **Settings → Crash detection → Watch for crashes in the background** |

## Recording a session

1. In **Logs**, check the source and [filters](./filters.md), then tap **Record**. The quick settings tile and floating controls also start recordings, using only the enabled rules.
2. Switch to the target app and reproduce the problem. Use the recording notification or floating controls to bookmark an important action.
3. Stop recording and open the saved entry under **Sessions**. Choose an item in **Bookmarks** to jump to nearby lines and compare them with crashes at that time.

Pausing the live list freezes the display. **Pause recording** suspends file writes and skips logs from the paused interval when you resume.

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

Open an event under **Crashes** to search the stack and saved surrounding logs. Use the arrows to move between matches. **More** offers ZIP and text export and, for captured events, controls for notifications and ignoring the app.

History holds up to 500 events. Events older than 30 days are removed along with their context files. Export any reports you need to keep longer.

## The background crash watch

The watch uses a foreground service after you leave LogSleuth and attempts to restart after a reboot. If Android refuses the service start, Settings shows the watch as paused. Reopen LogSleuth or toggle the watch off and on.

With an [ADB grant](./log-access.md) on Android 13+, an approved stream can keep running in the background. Starting or reconnecting requires bringing LogSleuth back on screen. Use Shizuku or authorized root for background reconnects.

## Sharing and export

Sharing a crash includes the stack and saved surrounding logs. Long reports go through the system share sheet as a `.txt` file. Export a full session as TXT or ZIP from the session list.

Review logs for private information before sharing. To replay a ZIP from the viewer or [SDK](./sdk.md), choose **Import a log file** on the welcome screen.
