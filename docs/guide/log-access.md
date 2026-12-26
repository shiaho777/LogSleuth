# Log access

Opening the sample, importing files, and replaying sessions need no device log access. To read other apps’ live logs, go to **Settings → Log source → Open setup guide**.

On first launch, choose **Capture device logs**. When access is granted, setup can open **Logs** automatically. If the guide stays open, tap **Continue**. To explore saved files first, choose **Continue without log access**. In **Logs**, tap **Set up log access** to return later.

## Choose a local access method

### Shizuku

A good choice for an unrooted phone when you want per-app filtering or background monitoring.

1. Expand **Shizuku (recommended)**. Use **Get Shizuku** to install it or **Open Shizuku** to start the service, then return to LogSleuth.
2. Tap **Grant permission** in the LogSleuth setup guide and accept the Shizuku prompt.
3. Check the source on the **Logs** screen. After rebooting, start Shizuku again if its service has stopped.

### Root

On a rooted phone, enable **Use root** in **Settings → Log source** and grant access in your root manager. The switch is off by default. LogSleuth only runs `su` after you opt in.

### ADB grant

Enable USB debugging on the phone, connect it to your computer, and accept the debugging prompt. In a terminal on the computer, run the command for your installed build.

**GitHub Releases build**

```bash
adb shell pm grant io.github.shiaho777.logsleuth.app android.permission.READ_LOGS
```

**Debug build from source**

```bash
adb shell pm grant io.github.shiaho777.logsleuth.app.debug android.permission.READ_LOGS
```

You can also expand **ADB grant → Copy command** in setup to get the command for this installation. Run it on the computer, then tap **Check access** if setup is still open. On **Android 13 and later**, keep it on screen when starting or reconnecting an ADB-granted stream so Android can show the approval prompt. An approved stream can continue in the background. If it disconnects, LogSleuth waits until you return to reconnect. Shizuku and root are exempt from this restriction.

## Check the active source

Set the order in **Settings → Log source → Preferred access**. Check the **Logs** screen to see which source is actually running.

- **Auto** tries Shizuku, then root if enabled and granted, then the ADB grant.
- Selecting a local method gives it priority. If unavailable, LogSleuth tries the other granted methods.
- Selecting a [remote device](./remote-device.md) gives that device priority while connected. A disconnect ends and saves the recording. Live logs switch to the local device if a local grant is available.

The viewer reads four buffers, `main`, `system`, `crash`, and `events`. App filtering depends on the UID in each entry and available package information. Use Shizuku or root for local attribution. Remote capture uses the remote device’s packages.

## When the stream does not start

| Symptom | What to check |
| --- | --- |
| Empty stream after granting access | Check the package name against the installed build. Clear app, level, and rule filters and return to LogSleuth to check for prompts |
| Missing approval prompt on Android 13+ | Android may remember a recent denial for about a minute. Retry with LogSleuth on screen |
| Shizuku disconnected after a reboot | Start Shizuku again, then reopen LogSleuth |
| Root reports `Permission denied` | Grant access in your root manager and toggle **Use root** off and on |
| Missing app names | Check for a UID in the log. When several packages share a remote UID, LogSleuth shows the UID alone |

## Viewer permissions

| Permission | Purpose |
| --- | --- |
| `READ_LOGS`, `moe.shizuku.manager.permission.API_V23` | ADB and Shizuku grants respectively |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` | Foreground services including recording, crash monitoring, automation, and local MCP |
| `POST_NOTIFICATIONS` | Crash alerts and service notifications |
| `SYSTEM_ALERT_WINDOW` | Optional floating controls over other apps |
| `RECEIVE_BOOT_COMPLETED` | Attempt to restore enabled crash monitoring and automation after reboot |
| `INTERNET` | Update checks and downloads, remote ADB, and the local MCP listener |
| `REQUEST_INSTALL_PACKAGES` | Request installation of a downloaded APK update |

The [embedded SDK](./sdk.md) reads only its host process’s logs and declares none of these permissions.
