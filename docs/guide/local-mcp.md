# Local MCP

## Connect on this phone

1. In LogSleuth, open **Settings → Local MCP** and tap **Start local port**. The app listens on `127.0.0.1:47137`.
2. Tap **Copy connection URL**. In your MCP client on the same device, add a **Streamable HTTP** server and paste the complete URL into its address field.
3. Ask the client to call `status` and show the active log source and recording state. To check the connection without granting device log access, ask it to call `open_example`, then use `search_logs` in that session to find `Checkout total is missing`.

A client on another computer cannot use this loopback address directly. Use the copied URL in full, including the path after the port.

The URL grants access to logs, settings and actions such as deleting saved sessions. Give it only to trusted clients. **Stop MCP** closes the port and saves any recording started through MCP. Each start issues a new URL. Update your client’s address after restarting the service.

## Work with logs

First [set up log access](./log-access.md). Try these requests in order.

1. “Call `start_recording` and tell me the session ID.”
2. Reproduce the issue. “Use `add_bookmark` to mark this moment as ‘Opened settings’, then call `stop_recording`.”
3. “Search that session for `timeout` with `search_logs`. Use `read_log_context` to show the first hit and five lines on either side.”

Saved-session references are file line numbers. Live references are sequence numbers within a source. Search results include the source ID and a cursor when more results are available.

HTTP clients can export a session or crash, read the returned transfer ID in chunks with `transfer_read`, and release it with `transfer_close`. To import a ZIP, TXT or LOG file, use `transfer_begin`, `transfer_write` and `transfer_commit`.

## Termux clients that use stdio

1. Install [Termux](https://github.com/termux/termux-app#installation). Run `pkg upgrade` and `pkg install nodejs-lts`. Confirm `node --version` shows 24 or later.
2. Download `logsleuth-mcp-0.6.3.tgz` from the [0.6.3 release](https://github.com/shiaho777/LogSleuth/releases/tag/v0.6.3). From the directory containing it, run `npm install --global ./logsleuth-mcp-0.6.3.tgz`.
3. Start the local port in LogSleuth. In the client’s stdio configuration, replace the placeholder below with the complete connection URL. If you used the old pairing flow, update the bridge as well as the configuration.

```yaml
mcp_servers:
  logsleuth:
    command: logsleuth-mcp
    args: [serve]
    env:
      LOGSLEUTH_MCP_URL: "<paste the connection URL here>"
```

If the Agent cannot find the executable, use the full path from `command -v logsleuth-mcp`. If it cannot find the interpreter, use the full path from `command -v node` as the command and pass the installed `cli.mjs` path and `serve` as arguments. Find the package directory with `npm root -g`.

With the same environment variable set in your shell, `logsleuth-mcp doctor` checks the connection, source and recording state. `logsleuth-mcp files` prints the private transfer directory. Place a ZIP, TXT or LOG there and pass its basename to `import_report`. Exports through stdio return the full local path.

## Troubleshooting

| Result | What to do |
| --- | --- |
| Disconnected or URL expired | Open Local MCP, make sure the service is running and copy its current URL. Check the session state before retrying an interrupted write. |
| Log access required or source unavailable | Return to LogSleuth, check [log access](./log-access.md) and approve the Android prompt if shown. |
| Foreground or user action required | Open LogSleuth to start the requested Android service or complete the permission prompt. |
| Cursor expired | Search the active source again. The live buffer retains a limited history. |

Your Agent’s model configuration determines whether tool results are sent to a model provider. Use a local model for offline analysis.
