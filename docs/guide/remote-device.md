# Read logs from a second device

Use LogSleuth on your phone to read logs from another phone, tablet, or TV. The remote device needs neither root nor a LogSleuth installation.

Both devices must be reachable on a trusted network. The connection uses classic TCP ADB. Android wireless debugging pairing codes and TLS pairing ports are unsupported.

## Setup

1. Connect the remote device to your computer over USB and approve debugging. Run `adb tcpip 5555` on the computer. Note the remote device’s local IP address.
2. On the phone running LogSleuth, open **Settings → Log source** and scroll to **Remote device**. Enter the address in **Host / IP** and `5555` in **Port**. If you changed the address or port, tap **Save**. Then tap **Test connection**.
3. If the remote device asks **Allow USB debugging?**, approve the request after confirming it corresponds to this connection. LogSleuth uses its own key stored in app-private storage.
4. When the status shows **Connected**, choose **Remote device (wireless ADB)** under **Preferred access**. Open **Logs** and check that the source shows the remote address.

## Confirm the source

The live view, session, and export identify the remote address. App filters use package information from the remote device. When several packages share a UID, the log shows only the UID.

Recordings, crash and ANR detection, and [automation rules](./automation.md) follow the active device. LogSleuth captures one device at a time.

**Check before recording.** Testing the connection alone leaves your preferred source unchanged. In **Report**, check the app list for the remote device. Choose an app, tap **Next → Start recording** and reproduce the issue on that device. The **Open target app** button only appears for local captures.

To return to the local device, finish the recording, change **Preferred access** back to **Auto** and tap **Disconnect** in the remote section.

## After a disconnect

Switching devices or losing the remote connection ends and saves the recording. If [local log access](./log-access.md) is available, the live view indicates it has switched back to this phone. Test the connection again and check the source before starting a new remote recording.
