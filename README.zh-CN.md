<div align="center">
  <h1><a href="https://shiaho777.github.io/LogSleuth/zh/"><img src="docs/brand/logsleuth.svg" width="100%" alt="LogSleuth"></a></h1>
  <h3>录制 Android 日志，排查崩溃</h3>
  <p>选中应用，复现问题，把日志发给开发者。你也可以在手机或平板上回放报告。</p>
  <p><a href="README.md">English</a> &nbsp;·&nbsp; <b>简体中文</b></p>
  <p>
    <a href="https://github.com/shiaho777/LogSleuth/stargazers"><img src="https://img.shields.io/github/stars/shiaho777/LogSleuth?style=flat&amp;logo=github&amp;color=006a60" height="20" alt="GitHub Stars"></a>
    <a href="https://github.com/shiaho777/LogSleuth/forks"><img src="https://img.shields.io/github/forks/shiaho777/LogSleuth?style=flat&amp;color=37658a" height="20" alt="GitHub Forks"></a>
    <a href="LICENSE"><img src="https://img.shields.io/badge/License-Apache--2.0-37658a" height="20" alt="Apache 2.0 许可证"></a>
    <a href="https://github.com/shiaho777/LogSleuth/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/shiaho777/LogSleuth/ci.yml?branch=main&amp;label=CI" height="20" alt="构建与测试"></a>
    <a href="https://github.com/shiaho777/LogSleuth/releases/latest"><img src="https://img.shields.io/github/v/release/shiaho777/LogSleuth?color=006a60" height="20" alt="最新版本"></a>
    <a href="https://github.com/shiaho777/LogSleuth/releases"><img src="https://img.shields.io/badge/Android-8.0%2B-006a60?logo=android&amp;logoColor=white" height="20" alt="Android 8.0+"></a>
  </p>
  <p>
    <a href="https://github.com/shiaho777/LogSleuth/releases/download/v0.6.1/LogSleuth-0.6.1.APK"><img src=".github/assets/readme/download-zh.svg" width="256" alt="下载 LogSleuth 0.6.1 APK，适用于 Android 8.0 及以上版本"></a>
    <a href="https://github.com/shiaho777/LogSleuth/releases"><img src=".github/assets/readme/releases-zh.svg" width="256" alt="GitHub 发布页 · 全部版本、SDK 和 MCP"></a>
  </p>
  <p>
    <a href="https://shiaho777.github.io/LogSleuth/zh/guide/"><b>使用指南</b></a> &nbsp;·&nbsp;
    <a href="#本地-mcp"><b>本地&nbsp;MCP</b></a> &nbsp;·&nbsp;
    <a href="#集成-sdk"><b>SDK</b></a>
  </p>
</div>

<table align="center">
  <tr>
    <td align="center" width="50%">
      <a href="#快速上手"><img src=".github/assets/readme/start-zh.svg" width="140" height="38" alt="快速上手"></a>
      <a href="#界面截图"><img src=".github/assets/readme/screens-zh.svg" width="140" height="38" alt="界面截图"></a>
    </td>
    <td align="center" width="50%">
      <a href="#按任务找入口"><img src=".github/assets/readme/tools-zh.svg" width="140" height="38" alt="功能速查"></a>
      <a href="#进阶用法"><img src=".github/assets/readme/advanced-zh.svg" width="140" height="38" alt="进阶用法"></a>
    </td>
  </tr>
</table>

## 快速上手

需要 **Android 8.0 或更高版本**。点上方的 **下载 APK**，然后打开文件安装。也可以打开 [0.6.1 发布页](https://github.com/shiaho777/LogSleuth/releases/tag/v0.6.1)，从 **Assets** 下载 `LogSleuth-0.6.1.APK`。日常查看日志只需安装这个文件。

### 无需授权，先查一次结账闪退

1. 在欢迎页点 **打开示例报告**。已经跳过欢迎页，可以从 **设置 → 关于 → 快速开始** 重新打开。
2. 在会话里点 **书签 → 点击支付**，日志会跳到支付操作附近。往下找 `Network` 的警告 **Quote response was missing total**，说明报价响应里缺少总额。
3. 在这段会话的 **崩溃** 标签下打开事件。堆栈指向 `CheckoutActivity.kt:47`。以后可以从 **会话** 再次打开示例。

### 录制设备上的应用

1. 在欢迎页点 **采集设备日志**，按提示[配置一种日志来源](#采集设备日志)。首次授权成功后会自动进入 **日志** 页。如果仍在设置向导中，点 **继续**。
2. 在 **日志** 页点 **全部应用**（窄屏上显示为 **应用**），选中目标应用。确认能看到它的日志，再点 **录制**。符合筛选条件的已有缓冲日志也会一起保存。
3. 切到目标应用复现问题。遇到关键操作，在录制通知里点 **书签**。回到 **日志** 页，点录制条上的方形停止按钮。
4. 点 **预览日志**，搜索消息或通过 **书签** 查看操作前后的日志。以后要分享，在 **会话** 中找到这条记录，点右侧的 **⋮ → 分享日志**。

## 界面截图

LogSleuth 默认使用青绿色。在 Android 12 及以上版本上，打开 **设置 → 应用偏好 → 动态取色** 即可使用系统配色。

离线地图更新时遇到 HTTP 503。搜索 `重试` 可以找到两次重试记录，保存会话后还能回放。点任意截图查看原图。

### 手机

<table align="center">
  <tr>
    <td align="center" width="50%">
      <b>录制 · 搜索</b><br>
      <a href="docs/screenshots/current/zh-phone/recording.png"><img src="docs/screenshots/current/zh-phone/preview/recording.jpg" width="178" alt="手机 · 按 Trail 标签筛选并录制日志"></a>
      <a href="docs/screenshots/current/zh-phone/search.png"><img src="docs/screenshots/current/zh-phone/preview/search.jpg" width="178" alt="手机 · 搜索“重试”，定位两条匹配的日志"></a>
    </td>
    <td align="center" width="50%">
      <b>分享 · 回放</b><br>
      <a href="docs/screenshots/current/zh-phone/saved.png"><img src="docs/screenshots/current/zh-phone/preview/saved.jpg" width="178" alt="手机 · 预览录制结果或分享 ZIP、TXT 文件"></a>
      <a href="docs/screenshots/current/zh-phone/dark.png"><img src="docs/screenshots/current/zh-phone/preview/dark.jpg" width="178" alt="手机 · 在深色模式下回放离线地图更新过程"></a>
    </td>
  </tr>
</table>

### 平板横屏

<table align="center">
  <tr>
    <td align="center" width="50%">
      <b>展开筛选条件</b><br>
      <a href="docs/screenshots/current/zh-tablet/filters.png"><img src="docs/screenshots/current/zh-tablet/preview/filters.jpg" width="360" alt="平板 · 展开过滤条件"></a>
    </td>
    <td align="center" width="50%">
      <b>分栏查看详情</b><br>
      <a href="docs/screenshots/current/zh-tablet/inspector.png"><img src="docs/screenshots/current/zh-tablet/preview/inspector.jpg" width="360" alt="平板 · 横屏时在日志列表旁查看单行详情"></a>
    </td>
  </tr>
</table>

<p align="center"><a href="docs/zh/screenshots/README.md">查看全部手机和平板截图 ↗</a></p>

## 按任务找入口

手机上用底部悬浮标签栏，宽屏上用左侧导航栏。轻点或拖动都能切换页面。输入时如果底栏消失，先收起键盘。

| 想做什么 | 从哪里开始 |
| --- | --- |
| 打开别人发来的 ZIP、TXT 或 LOG | 在欢迎页点 **导入日志文件**，或从 **会话 → 导入** 打开。[无需设备日志权限](docs/zh/guide/index.md#打开报告)。 |
| 只保留几行日志 | 在 **日志** 页长按一行，再点选区另一端，点 **保存**。**快照 → 全部日志** 还会保存被筛选隐藏的行。 |
| 找出反复出现的错误 | 点一行实时日志，选 **创建筛选**。也可以[在结果中搜索](docs/zh/guide/filters.md)，不改变录制内容。 |
| 等待偶发崩溃 | 打开 **设置 → 崩溃检测 → 后台监听崩溃**。在 **崩溃** 页长按应用，选择 **复制包名**。 |
| 查看已有录制 | 在 **会话** 中点开记录，[回放、重命名或导出](docs/zh/guide/recording-and-crashes.md#分享与导出)。 |

### 给开发者发一份问题报告

进入 **上报**，选择应用，点 **下一步 → 开始录制**。点 **打开目标应用** 或手动切换过去复现问题。远程采集时，在已连接的设备上操作。

检测到目标应用崩溃时，上报录制会自动结束。其他情况下，返回 LogSleuth 点 **完成录制**。先点 **预览日志** 检查内容，再选 **分享 ZIP** 或 **分享 TXT**。下次上报时，清空应用搜索框即可看到 **最近使用**。

[0.6.1 更新内容](docs/releases/v0.6.1.md#更新内容) · [录制与崩溃](docs/zh/guide/recording-and-crashes.md)

### 采集设备日志

跳过了欢迎页，可以从 **设置 → 日志来源 → 打开设置向导** 重新配置。

| 本机授权方式 | 适用场景 |
| --- | --- |
| [Shizuku](docs/zh/guide/log-access.md#shizuku) | 未 Root 的手机，尤其适合按应用筛选或在后台持续监听。 |
| [ADB 授权](docs/zh/guide/log-access.md#adb-授权) | 可以连接电脑。Android 13 及以上启动或重连日志流时，需要让 LogSleuth 保持在前台。 |
| [Root](docs/zh/guide/log-access.md#root) | 已 Root 的手机。手动开启 **使用 Root**，并在管理器中授权。 |

## 进阶用法

- **[远程设备](docs/zh/guide/remote-device.md)** · 在可信网络中通过传统 TCP ADB 连接另一台手机、平板或电视，在手里的手机上查看和录制它的日志。
- **[自动化规则](docs/zh/guide/automation.md)** · 日志命中规则时，通过显式广播把匹配行发送给指定应用，触发 Tasker 或 MacroDroid 任务。

### 本地 MCP

进入 **设置 → 本地 MCP**，点 **启动本地端口**，把连接地址复制到同一部手机上支持 Streamable HTTP 的 AI 客户端。录制一段会话后，可以这样问。

> 在最近一次录制中找出第一次出现 `timeout` 的位置，列出行号、时间和前后各五行日志。

连接地址允许客户端读取日志、修改设置和删除会话。只交给可信客户端，服务重启后需重新复制。[直连与 Termux 配置](docs/zh/guide/local-mcp.md)

### 集成 SDK

`logsleuth-sdk` 只采集宿主应用的日志、Java 崩溃和 ANR，不申请 Android 权限，不联网。用户无需安装查看器，就能从你的应用分享 ZIP。

[SDK 接入指南](docs/zh/guide/sdk.md) · [示例应用](sample/src/main/java/io/github/shiaho777/logsleuth/sample/SampleApp.kt)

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

查看器 APK 位于 `app/build/outputs/apk/debug/app-debug.apk`，SDK 示例 APK 位于 `sample/build/outputs/apk/debug/`。参与开发、测试或翻译前，请阅读[贡献指南](CONTRIBUTING.md)和[开发者指南](docs/zh/developer/index.md)。
