# Developer docs

Working on the viewer or SDK? Start with the [architecture](./architecture.md), then follow the [change recipes](./recipes.md) and [release runbook](./release.md). To add LogSleuth to another Android app, use the [SDK integration guide](../guide/sdk.md).

## Build locally

Use JDK 21 and Android SDK Platform 36. From the repository root, run the following checks.

```bash
python3 scripts/check_string_parity.py
./gradlew test lint assembleDebug
```

The debug viewer installs as `io.github.shiaho777.logsleuth.app.debug`. The release build uses `io.github.shiaho777.logsleuth.app`. Use the [ADB grant for the installed build](../guide/log-access.md#adb-grant).

## Repository layout

| Path | Responsibility |
| --- | --- |
| `app/` | Viewer, Compose UI, log sources, recordings, crash detection, automation, and local MCP |
| `sdk/` | Host-process logging library with no permissions, networking, or root dependencies |
| `sample/` | Android app for testing SDK capture, crash recovery, and report sharing |
| `mcp/` | Shared tool contract and optional Termux bridge for stdio clients |
| `scripts/` | Repository checks and release tooling |
| `docs/` | VitePress site, screenshots, and bilingual release notes |
| `fastlane/metadata/` | Store listing copy for F-Droid and Google Play |

## Local MCP

The Android service listens on IPv4 loopback and issues a fresh Streamable HTTP URL at each start. It shares the UI’s engine, recorder, and storage. The Termux bridge connects stdio clients to that URL and moves reports through its private transfer directory.

Keep `mcp/contract/tools.json` in sync with Android dispatch. Use Node.js 24 or newer to test and package the bridge.

```bash
scripts/package_mcp.sh /tmp/logsleuth-mcp-local.tgz
```

For same-device testing, follow the [English setup guide](../guide/local-mcp.md) or [中文接入指南](../zh/guide/local-mcp.md).

## Documentation

Run the following from the repository root. Use `npm run dev` inside `docs/` for a local preview.

```bash
cd docs
npm ci
npm run build
npm run preview
```

Open the [English gallery](../screenshots/README.md) and [Chinese gallery](../zh/screenshots/README.md) in the preview. Check that a thumbnail opens the original PNG and that switching languages keeps the current page.

See [CONTRIBUTING.md](https://github.com/shiaho777/LogSleuth/blob/main/CONTRIBUTING.md) for the contribution workflow and [AGENTS.md](https://github.com/shiaho777/LogSleuth/blob/main/AGENTS.md) for coding agent instructions.
