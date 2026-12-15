# Filters & rules

Use a **filter** to limit what you record. Use **search** to find text within the current results. For example, select an app and search for `timeout` to step through timeouts while keeping the surrounding lines visible.

## Level and app

- Toggle `V`, `D`, `I`, `W`, `E`, `F`, and `A` independently. To keep warnings and higher levels, select `W`, `E`, `F`, and `A`. Clearing the last level restores them all.
- Selecting an app keeps only lines attributed to it. **All apps** removes that constraint.
- For local app attribution, use [Shizuku or root](./log-access.md). [Remote capture](./remote-device.md) uses the remote device’s packages.

## Making a filter from a line

Tap a row to open its details, then select **Create filter**. A long press starts range selection.

The editor prefills the tag, level, beginning of the message, PID, TID, and any available UID and app information. Remove fields you do not need. For example, to match the same error after an app restart, clear the PID, TID, and any temporary values in the message.

## Keywords, empty tags and regular expressions

| Goal | Setting |
| --- | --- |
| Require both words | Enter `timeout retry` in plain mode. Each word can occur in the tag or message |
| Exclude lines containing both words | Enter `timeout retry` in the exclude field. A single matching word keeps the line |
| Match a missing tag | Enter `(empty)` in Tag. A blank field accepts any tag |
| Match either word | Enable regex and enter `timeout\|retry`. Matching is case-insensitive |

Regex mode treats the include, exclude, and tag fields as patterns. The editor flags invalid patterns and blocks saving. An invalid pattern in an existing rule suspends that rule.

## Presets and rules

Save, edit, and enable rules in **Filter presets**. Each line must pass the current quick filter. Enabled rules also apply as follows.

1. Any matching exclusion drops the line.
2. If inclusion rules exist, at least one must match.
3. Rules with no constraints are ignored.

For example, add separate inclusion rules for the tags `Checkout` and `Network` and exclude `heartbeat`. Heartbeats disappear from both tags. If the list unexpectedly goes blank, disable the rules and check the app and level selections.

## Search

Tap the magnifier to search the visible columns. Toggle case sensitivity, use the up and down arrows, or press Enter to jump to the next hit. The counter `3/57` marks the third of 57 matches.

## What a recording keeps

**Logs → Record** captures the quick filter at the start. Later changes to the quick filter affect the display only. Enabling or disabling saved rules affects subsequent writes. Text in the search box does not limit the recording.

The quick settings tile and floating controls start with enabled rules only. To include the screen’s quick filter, [start recording](./recording-and-crashes.md) from **Logs**.
