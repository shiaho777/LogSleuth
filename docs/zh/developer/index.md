# 开发者文档

要给自己的 Android 应用加日志采集，先看 [SDK 接入指南](../guide/sdk.md)。要修改 LogSleuth，可以先读[架构](./architecture.md)，再查[常见改动](./recipes.md)和[发布流程](./release.md)。

## 本地构建

安装 JDK 21 和 Android SDK Platform 36，在仓库根目录执行以下命令。

```bash
python3 scripts/check_string_parity.py
./gradlew test lint assembleDebug
```

调试版包名为 `io.github.shiaho777.logsleuth.app.debug`，发行版为 `io.github.shiaho777.logsleuth.app`。通过 [ADB 授权](../guide/log-access.md#adb-授权)时要使用已安装版本的包名。

## 仓库结构

| 路径 | 用途 |
| --- | --- |
| `app/` | 查看器、Compose 界面、日志来源、录制、崩溃检测、自动化和本地 MCP |
| `sdk/` | 在宿主进程内运行的日志库，无需权限、网络或 Root |
| `sample/` | 验证 SDK 采集、崩溃恢复和报告分享的示例应用 |
| `mcp/` | Android 端和 Termux 桥接程序共用的工具定义及 stdio 桥接实现 |
| `scripts/` | 仓库检查和发布脚本 |
| `docs/` | VitePress 站点、截图和双语发布说明 |
| `fastlane/metadata/` | F-Droid 和 Google Play 的应用介绍 |

## 本地 MCP

Android 服务监听 IPv4 回环地址，每次启动会生成新的 Streamable HTTP 地址。服务与界面共用日志引擎、录制器和存储。Termux 桥接程序让 stdio 客户端连接该地址，通过私有目录收发报告。

改动工具时，请同步更新 `mcp/contract/tools.json` 和 Android 端的调用分发。使用 Node.js 24 或更高版本测试并打包。

```bash
scripts/package_mcp.sh /tmp/logsleuth-mcp-local.tgz
```

在同一台设备上验证连接时，参考[中文接入指南](../guide/local-mcp.md)或[英文接入指南](../../guide/local-mcp.md)。

## 文档

在仓库根目录依次运行以下命令。编辑时可以在 `docs/` 中运行 `npm run dev`。

```bash
cd docs
npm ci
npm run build
npm run preview
```

在预览站打开[英文图库](../../screenshots/README.md)和[中文图库](../screenshots/README.md)。点击缩略图应能打开 PNG 原图，切换语言后应停留在对应页面。

提交改动前请阅读[贡献指南](https://github.com/shiaho777/LogSleuth/blob/main/CONTRIBUTING.md)和[仓库协作说明](https://github.com/shiaho777/LogSleuth/blob/main/AGENTS.md)。
