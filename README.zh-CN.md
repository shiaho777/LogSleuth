<div align="center">
  <h1><img src="docs/brand/logsleuth.svg" width="100%" alt="LogSleuth"></h1>
  <p><strong>现代、强大、易用的 Android 日志查看器。</strong></p>
  <p>在手机或平板上记录 Android 应用日志。选中应用，实时查看 Logcat，随时录制、回放和分享。</p>
  <p>
    <a href="https://github.com/shiaho777/LogSleuth/releases/latest"><strong>下载 APK</strong></a> ·
    <a href="#快速上手">快速上手</a> ·
    <a href="https://shiaho777.github.io/LogSleuth/zh/guide/">使用指南</a> ·
    <a href="#集成-sdk">SDK</a>&nbsp;·&nbsp;<a href="#本地-mcp">MCP</a>&nbsp;·&nbsp;<a href="README.md">English</a>
  </p>
</div>

<p align="center">
  <a href="docs/screenshots/v0.6.0/zh-phone/recording.png"><img src="docs/screenshots/v0.6.0/zh-phone/preview/recording.jpg" width="23%" alt="手机 · 按 Trail 标签筛选并录制日志"></a>
  <a href="docs/screenshots/v0.6.0/zh-phone/search.png"><img src="docs/screenshots/v0.6.0/zh-phone/preview/search.jpg" width="23%" alt="手机 · 搜索“重试”，定位两条匹配的日志"></a>
  <a href="docs/screenshots/v0.6.0/zh-phone/saved.png"><img src="docs/screenshots/v0.6.0/zh-phone/preview/saved.jpg" width="23%" alt="手机 · 预览录制结果或分享 ZIP、TXT 文件"></a>
  <a href="docs/screenshots/v0.6.0/zh-phone/dark.png"><img src="docs/screenshots/v0.6.0/zh-phone/preview/dark.jpg" width="23%" alt="手机 · 在深色模式下回放离线地图更新过程"></a>
</p>
<p align="center">手机 · 实时录制、搜索、分享与回放</p>

<p align="center">
  <a href="docs/screenshots/v0.6.0/zh-tablet/filters.png"><img src="docs/screenshots/v0.6.0/zh-tablet/preview/filters.jpg" width="47%" alt="平板 · 展开过滤条件"></a>
  <a href="docs/screenshots/v0.6.0/zh-tablet/inspector.png"><img src="docs/screenshots/v0.6.0/zh-tablet/preview/inspector.jpg" width="47%" alt="平板 · 横屏时在日志列表旁查看单行详情"></a>
</p>
<p align="center">平板 · 横屏筛选日志与查看单行详情</p>

<p align="center"><a href="docs/zh/screenshots/README.md">查看全部手机和平板截图 ↗</a></p>

## 为什么选择 LogSleuth

**适配手机和平板的界面**<br>
Material 3 Expressive 界面支持浅色和深色模式。自选显示列，给长消息留出更多空间。

**[实时日志](docs/zh/guide/index.md#阅读实时日志)**<br>
实时查看 Logcat，拖动右侧色带跳到警告和错误集中的位置。暂停列表慢慢读，录制仍在继续。

**[筛选与搜索](docs/zh/guide/filters.md)**<br>
点一行日志就能创建筛选。按应用、级别、标签或正则表达式缩小范围，把常用规则存成预设。搜索只定位匹配项，不改变录制内容。

**[录制与回放](docs/zh/guide/recording-and-crashes.md)**<br>
用快照保存刚刚发生的事，或开始录制并从通知添加书签。回放时点书签，就能看到那次操作前后的日志。

**[多种日志来源](#采集设备日志)**<br>
通过 Shizuku、ADB 授权或 Root 采集本机日志，连接另一台 Android 设备，或导入别人发来的日志文件。

**[崩溃与 ANR 检测](docs/zh/guide/recording-and-crashes.md#崩溃与-anr-检测)**<br>
自动识别 Java 崩溃、原生崩溃和 ANR，保留堆栈和附近日志。每种类型都能单独设置保存和通知。

## 进阶用法

- **[远程设备](docs/zh/guide/remote-device.md)** · 在可信网络中通过传统 TCP ADB 连接另一台手机、平板或电视，在手里的手机上查看和录制它的日志。
- **[自动化规则](docs/zh/guide/automation.md)** · 日志命中规则时，通过显式广播把匹配行发送给指定应用，触发 Tasker 或 MacroDroid 任务。

### 本地 MCP

进入 **设置 → 本地 MCP**，点 **启动本地端口**，把连接地址复制到同一部手机上支持 Streamable HTTP 的 AI 客户端。你可以让它查找一段日志。

> 在最近一次录制中找出第一次出现 `timeout` 的位置，列出行号、时间和前后各五行日志。

连接地址允许客户端读取日志、修改设置和删除会话。只交给可信客户端，服务重启后需重新复制。[直连与 Termux 配置](docs/zh/guide/local-mcp.md) · [0.5.0 迁移说明](docs/releases/v0.5.0.md#更新内容)

### 集成 SDK

`logsleuth-sdk` 只采集宿主应用的日志、Java 崩溃和 ANR，不申请 Android 权限，不联网。用户无需安装查看器，就能从你的应用分享 ZIP。

[SDK 接入指南](docs/zh/guide/sdk.md) · [示例应用](sample/src/main/java/io/github/shiaho777/logsleuth/sample/SampleApp.kt)

## 快速上手

从 [GitHub Releases](https://github.com/shiaho777/LogSleuth/releases/latest) 下载 `LogSleuth-*.APK`，安装到 Android 8.0 及以上设备。 [0.6.0 更新内容](docs/releases/v0.6.0.md#更新内容)

1. **连接日志来源。** 在欢迎页点 **采集设备日志**。未 Root 的设备推荐使用 [Shizuku](docs/zh/guide/log-access.md#shizuku)，启动后授权 LogSleuth。
2. **选应用，开始录制。** 在 **日志** 页点 **全部应用**，选中目标应用。确认有日志后点 **录制**，符合筛选条件的缓冲日志也会一起保存。
3. **标记关键操作。** 切到目标应用，照常操作。想记下某个时刻，就从录制通知添加书签。
4. **回放或分享。** 结束录制，在 **会话** 里打开记录，点书签跳到对应位置，或导出 TXT、ZIP 文件。

已有日志文件？在欢迎页点 **导入日志文件**，打开 ZIP、TXT 或 LOG。也可以点 **打开示例报告** 试用回放。两种方式都无需设备日志权限。

### 采集设备日志

跳过了欢迎页，可以从 **设置 → 日志来源 → 打开设置向导** 重新配置。

| 本机授权方式 | 适用场景 |
| --- | --- |
| [Shizuku](docs/zh/guide/log-access.md#shizuku) | 未 Root 的手机，尤其适合按应用筛选或在后台持续监听。 |
| [ADB 授权](docs/zh/guide/log-access.md#adb-授权) | 可以连接电脑。Android 13 及以上启动或重连日志流时，需要让 LogSleuth 保持在前台。 |
| [Root](docs/zh/guide/log-access.md#root) | 已 Root 的手机。手动开启 **使用 Root**，并在管理器中授权。 |

**要向开发者反馈问题？** 在 **上报** 中选择应用，点 **开始录制**，然后切到目标应用复现问题。检测到目标应用崩溃时，录制会自动结束。其他情况下，返回并点 **完成录制**。分享前先点 **预览日志**。下次录制同一个应用时，可直接从 **最近使用** 中选取。

## 社区与贡献

[反馈问题](https://github.com/shiaho777/LogSleuth/issues/new?template=bug_report.yml) · [问题列表](https://github.com/shiaho777/LogSleuth/issues) · [QQ 群 1127256026](https://qm.qq.com/q/Gzj7CpirAs) · [哔哩哔哩](https://space.bilibili.com/2127032909)

### 帮助与隐私

查看器把采集文件保存在设备上，网络权限用于应用更新、远程 ADB 和本地 MCP。分享前请检查令牌、账号和其他私人信息。启用自动化规则后，匹配行会发给指定应用。使用 MCP 时，日志是否传给模型服务商取决于客户端配置。

### 构建与贡献

使用与 CI 一致的 **JDK 21**，并安装 **Android SDK Platform 36**。

```bash
git clone https://github.com/shiaho777/LogSleuth.git
cd LogSleuth
python3 scripts/check_string_parity.py
./gradlew assembleDebug test lint
```

查看器 APK 位于 `app/build/outputs/apk/debug/app-debug.apk`，SDK 示例 APK 位于 `sample/build/outputs/apk/debug/`。参与开发、测试或翻译前，请阅读[贡献指南](CONTRIBUTING.md)和[开发者指南](docs/developer/index.md)。

[![构建与测试](https://github.com/shiaho777/LogSleuth/actions/workflows/ci.yml/badge.svg)](https://github.com/shiaho777/LogSleuth/actions/workflows/ci.yml)
[![Apache 2.0 许可证](https://img.shields.io/badge/license-Apache--2.0-006a60)](LICENSE)
