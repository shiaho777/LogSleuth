# Automation broadcasts

Send matching log lines to Tasker, MacroDroid, or another app that receives targeted intents. [Set up log access](./log-access.md) first and check that the expected lines appear in **Logs**.

## Setting it up

1. Go to **Settings → Automation → Manage automation rules** and add a rule. Limit matches by source app, tag, or query. The query checks the tag and message and supports regex.
2. Choose the app that receives the broadcast. Note the action name. It defaults to `io.github.shiaho777.logsleuth.app.LOG_MATCH`.
3. Set the cooldown in seconds between broadcasts from this rule. A value of 0 removes the limit.
4. Configure the receiver, enable the rule, and turn on **Settings → Automation → Broadcast log matches**. A notification appears while the service runs. LogSleuth attempts to restore enabled automation after a reboot.

## Receiving in Tasker

Create an **Event → Intent Received** profile with the same action as the rule. For example, match `FATAL EXCEPTION` and have Tasker display `%message` to check the incoming exception text.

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
