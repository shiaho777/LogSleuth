# Local MCP

## Connect on this phone

1. In LogSleuth, open **Settings → Local MCP** and tap **Start local port**. The app listens on `127.0.0.1:47137`.
2. Tap **Copy connection URL**. In your MCP client on the same phone, add a **Streamable HTTP** server and paste the complete URL into its address field.
3. Ask the Agent to check LogSleuth’s status. To explore without granting device log access, ask it to open the bundled example with `open_example` and find an error in that session.

The URL grants access to logs, settings and actions such as deleting saved sessions. Give it only to trusted clients. **Stop MCP** closes the port and saves any recording started through MCP. Each start issues a new URL. Update your client’s address after restarting the service.

## Work with logs

1. Ask “Start a recording and tell me its session ID.”
2. Perform the actions you want to inspect. Ask “Add a bookmark called ‘Opened settings’ and finish the recording.”
3. Ask “Find the errors in this session, cite their line numbers and show the lines around the most relevant one.”

Saved-session references are file line numbers. Live references are sequence numbers within a source. Search results include the source ID and a cursor when more results are available.

HTTP clients can export a session or crash, read the returned transfer ID in chunks with `transfer_read`, and release it with `transfer_close`. To import a ZIP, TXT or LOG file, use `transfer_begin`, `transfer_write` and `transfer_commit`.

## Termux clients that use stdio

Install [Termux](https://github.com/termux/termux-app#installation) and Node.js 24 or later. Run `pkg upgrade`, then `pkg install nodejs-lts`. Download the bridge from the same [GitHub Release](https://github.com/shiaho777/LogSleuth/releases) as the app, and run `npm install --global ./logsleuth-mcp-<app-version>.tgz` with the downloaded filename. To build the package from the source checkout, run `./scripts/package_mcp.sh /tmp/logsleuth-mcp-local.tgz`.

If you previously paired the Termux bridge, install the matching updated package and replace the old configuration with the current connection URL. Set the URL in your Agent’s stdio server configuration, for example:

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
| Log access required or source unavailable | Return to LogSleuth, check [log access](/guide/log-access) and approve the Android prompt if shown. |
| Foreground or user action required | Open LogSleuth to start the requested Android service or complete the permission prompt. |
| Cursor expired | Search the active source again. The live buffer retains a limited history. |

Your Agent’s model configuration determines whether tool results are sent to a model provider. Use a local model for offline analysis.
