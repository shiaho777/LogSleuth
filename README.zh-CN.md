<div align="center">
  <h1>LogSleuth</h1>
  <img src="docs/screenshots/app-icon.svg" width="88" height="88" alt="LogSleuth 图标，日志行上的放大镜">
  <p><strong>用 LogSleuth 录制 Android 日志，给关键操作加书签，回看崩溃前发生了什么。</strong></p>
  <p>支持 Android 8.0 及以上。打开示例或导入报告无需设备日志权限。</p>
  <p>
    <a href="https://github.com/shiaho777/LogSleuth/releases/latest">下载 APK</a> ·
    <a href="#快速上手">快速上手</a> ·
    <a href="#本地-mcp">本地 MCP</a> ·
    <a href="#集成-sdk">集成 SDK</a> ·
    <a href="README.md">English</a>
  </p>
  <p>
    <a href="https://github.com/shiaho777/LogSleuth/actions/workflows/ci.yml"><img src="https://github.com/shiaho777/LogSleuth/actions/workflows/ci.yml/badge.svg" alt="查看构建和测试状态"></a>
    <a href="LICENSE"><img src="https://img.shields.io/badge/license-Apache--2.0-245c52" alt="阅读 Apache 2.0 许可证"></a>
  </p>
</div>

<table align="center">
  <tr>
    <td width="25%" align="center" valign="top"><a href="docs/screenshots/viewer-fd19e78/04-live-home.png"><img src="docs/screenshots/viewer-fd19e78/04-live-home.png" width="160" alt="首页实时采集，显示所有级别和应用的日志。"></a><br><sub>日志首页</sub></td>
    <td width="25%" align="center" valign="top"><a href="docs/screenshots/viewer-fd19e78/13-session-replay.png"><img src="docs/screenshots/viewer-fd19e78/13-session-replay.png" width="160" alt="按原时间线查看虚构的结账故障。"></a><br><sub>回放会话</sub></td>
    <td width="25%" align="center" valign="top"><a href="docs/screenshots/viewer-fd19e78/23-crash-stack.png"><img src="docs/screenshots/viewer-fd19e78/23-crash-stack.png" width="160" alt="打开 Sleuth Sample 的崩溃记录，查看异常堆栈。"></a><br><sub>异常堆栈</sub></td>
    <td width="25%" align="center" valign="top"><a href="docs/screenshots/viewer-fd19e78/20-report-ready.png"><img src="docs/screenshots/viewer-fd19e78/20-report-ready.png" width="160" alt="上报页显示已捕获的故障，可以预览、分享或保留。"></a><br><sub>采集结果</sub></td>
  </tr>
</table>

[查看全部 29 张截图](docs/screenshots/README.md) · [0.5.0 更新与 MCP 迁移说明](docs/releases/v0.5.0.md#更新内容)

## 快速上手

从 [GitHub Releases](https://github.com/shiaho777/LogSleuth/releases/latest) 下载并安装 `LogSleuth-*.APK`。第一次使用，可以先试着查清示例里的结账应用为什么闪退。

1. 在欢迎页点 **打开示例报告**，进入虚构的结账会话。
2. 在 **书签** 中点 **点击支付**，跳回日志。紧接着的警告是 `Quote response was missing total`，说明报价响应缺少总金额。
3. 切到 **崩溃**，打开异常堆栈。`CheckoutActivity.kt:47` 指向处理这次支付的代码。

收到别人的 ZIP、TXT 或 LOG 文件时，选 **导入日志文件**。之后可以从 **会话** 重新打开。

## 采集设备日志

在欢迎页点 **采集设备日志**，或前往 **设置 → 日志来源 → 打开设置向导**。

| 你的设备 | 建议操作 |
| --- | --- |
| 未 Root 的手机 | 启动 [Shizuku](docs/zh/guide/log-access.md#shizuku)，授权 LogSleuth，适合持续监听崩溃。 |
| 有电脑可连接 | 使用 [ADB 授权](docs/zh/guide/log-access.md#adb-授权)。Android 13 及以上启动或重连日志流时，需要让 LogSleuth 保持在前台。 |
| 已 Root 的手机 | 按需开启 [使用 Root](docs/zh/guide/log-access.md#root)，并在管理器中授权。 |
| 另一台手机、平板或电视 | 在可信网络中[连接远程设备](docs/zh/guide/remote-device.md)，使用传统 TCP ADB。 |

**要把问题发给开发者？** 打开 **上报**，选择应用并点 **开始录制**。如果检测到目标应用崩溃，录制会自动结束。否则，复现后返回并点 **完成录制**。分享 ZIP 或 TXT 前，先点 **预览日志** 检查内容。

**想自己排查？** 在 **日志** 页按应用、级别或关键词[筛选日志](docs/zh/guide/filters.md)。问题已经发生时，用 **快照** 保存当前日志。准备复现时，用 **录制** 继续采集，从通知添加书签，再[回放会话、查看崩溃和 ANR](docs/zh/guide/recording-and-crashes.md)。

## 本地 MCP

在 **设置 → 本地 MCP** 启动本地端口，复制连接地址到同一部手机上的 Streamable HTTP 客户端。可以先试试这条指令。

> 打开 LogSleuth 的示例报告，找到点击支付后的第一条警告，给出行号和随后发生的异常。

连接地址允许客户端读取日志、修改设置和删除会话。只交给可信客户端，服务重启后需重新复制。[直连与 Termux 配置](docs/zh/guide/local-mcp.md)

## 集成 SDK

`logsleuth-sdk` 只采集宿主应用的日志、Java 崩溃和 ANR，不申请 Android 权限，不联网。用户无需安装查看器，就能从你的应用分享 ZIP。

[SDK 接入指南](docs/zh/guide/sdk.md) 包含 Maven 配置、初始化、脱敏和导入验证。也可以直接看[示例应用](sample/src/main/java/io/github/shiaho777/logsleuth/sample/SampleApp.kt)。

## 构建与贡献

使用与 CI 一致的 **JDK 21**，并安装 **Android SDK Platform 36**。

```bash
git clone https://github.com/shiaho777/LogSleuth.git
cd LogSleuth
python3 scripts/check_string_parity.py
./gradlew assembleDebug test lint
```

查看器 APK 位于 `app/build/outputs/apk/debug/app-debug.apk`，SDK 示例 APK 位于 `sample/build/outputs/apk/debug/`。参与开发、测试或翻译前，请阅读[贡献指南](CONTRIBUTING.md)和[开发者指南](docs/developer/index.md)。

## 帮助与隐私

查看器把采集文件保存在设备上，网络权限用于应用更新、远程 ADB 和本地 MCP。分享前请检查令牌、账号和其他私人信息。[自动化规则](docs/zh/guide/automation.md)会把匹配行发给指定应用。使用 MCP 时，日志是否传给模型服务商取决于客户端配置。

[使用指南](https://shiaho777.github.io/LogSleuth/zh/guide/) · [反馈问题](https://github.com/shiaho777/LogSleuth/issues/new?template=bug_report.yml) · [问题列表](https://github.com/shiaho777/LogSleuth/issues) · [QQ 群 1127256026](https://qm.qq.com/q/Gzj7CpirAs) · [Bilibili](https://space.bilibili.com/2127032909) · [Apache 2.0 许可证](LICENSE)
