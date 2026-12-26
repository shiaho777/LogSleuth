# Automation broadcasts

Send matching log lines to Tasker, MacroDroid, or another app that receives targeted intents. [Set up log access](./log-access.md) first and check that the expected lines appear in **Logs**.

## Setting it up

1. Open **Settings → Automation → Manage automation rules**. Tap **+** (**Add rule**) and enter a **Rule name**, such as `Map sync failures`.
2. Under **Match incoming logs**, select the **Source app** if needed. For an app that logs map downloads, try `TrailNet` in **Tag** and `HTTP 503` in **Include (tag or message)**. Replace both with values from a real line in **Logs**.
3. Under **Send broadcast**, select **Receiving app**, such as Tasker. Copy the **Broadcast action** into your receiver configuration. The default is `io.github.shiaho777.logsleuth.app.LOG_MATCH`.
4. Set **Cooldown (seconds)** to `60` to send at most one match per minute for this rule. Use `0` for every match. Tap **Save**.
5. Check **Enable rule** on the row. Return to **Automation** and turn on **Broadcast log matches**. The running service shows a notification. LogSleuth attempts to restart enabled automation after reboot.

In automation, **Regular expressions** applies to the query. **Tag** still checks for a literal substring. If you leave the source app, tag and query unrestricted, every incoming line can trigger a broadcast. Set a condition before enabling the rule.

**No broadcast?** Check both switches and the action string. Trigger a new matching line after the cooldown. Replaying a saved session does not run live automation.

## Receiving in Tasker

Create an **Event → Intent Received** profile using the same action. Have the task display `%message`. In the example above, the text should contain `HTTP 503`.

| Extra | Meaning |
| --- | --- |
| `rule_name` | Name of the rule that matched |
| `package` | Package of the app that logged the line (best effort) |
| `level` | `V`/`D`/`I`/`W`/`E`/`F`/`A` |
| `tag`, `message`, `raw` | The log line (`message` and `raw` capped at 8,000 characters each) |
| `pid`, `tid`, `uid` | Process/thread/user ids (`uid` = -1 when unknown) |
| `time` | Log timestamp, epoch millis |
| `remote_endpoint` | Capture address for remote logs |

## Privacy

Automation is off by default. Each rule sends broadcasts only to the selected package. The receiver can read raw log lines. Choose a trusted app and check how it stores or forwards that data.
