# 日志权限

打开示例、导入文件和回放会话都不需要读取设备日志。要采集其他应用的实时日志，请在 **设置 → 日志来源 → 打开设置向导** 中选择一种授权方式。

首次使用时，在欢迎页点 **采集设备日志**。授权成功后，向导会自动进入 **日志** 页。如果仍停留在向导，点 **继续**。想先看已有文件，可以点 **继续，无需日志权限**，以后再从 **日志** 页点 **设置日志权限**。

## 选择本机授权方式

### Shizuku

适合未 Root 且需要按应用筛选或在后台持续监听的手机。

1. 展开 **Shizuku（推荐）**。未安装时点 **获取 Shizuku**，已安装时点 **打开 Shizuku**，启动服务后回到 LogSleuth。
2. 在 LogSleuth 设置向导中点 **授权**，同意 Shizuku 的请求。
3. 回到 **日志** 页确认来源。重启手机后，如果 Shizuku 未运行，请先重新启动它。

### Root

如果手机已 Root，在 **设置 → 日志来源** 开启 **使用 Root**，并在 Root 管理器中授权。此开关默认关闭。开启前，LogSleuth 不会执行 `su`。

### ADB 授权

在手机上启用 USB 调试，连接电脑并确认调试请求。在电脑终端为对应的安装包执行一条命令。

**从 GitHub Releases 安装的版本**

```bash
adb shell pm grant io.github.shiaho777.logsleuth.app android.permission.READ_LOGS
```

**从源码构建的 debug 版本**

```bash
adb shell pm grant io.github.shiaho777.logsleuth.app.debug android.permission.READ_LOGS
```

也可在向导中展开 **ADB 授权**，点 **复制命令** 获取对应当前安装包的命令。在电脑上执行后回到 LogSleuth。如果仍在向导中，点 **检查权限**。**Android 13 及以上**通过这种方式启动或重连日志流时，应用需要在前台，以便系统显示确认弹窗。已批准的日志流可以在后台继续运行。如果断开，LogSleuth 会等你回到前台再尝试重连。Shizuku 和 Root 不受此限制。

## 如何确认正在使用的来源

在 **设置 → 日志来源 → 优先使用** 选择优先顺序，在 **日志** 页查看实际来源。

- **自动** 依次尝试 Shizuku、已启用且获授权的 Root、ADB 授权。
- 指定一种本机方式后，LogSleuth 会先尝试它。如果不可用，会继续尝试其他已授权方式。
- 选择[远程设备](./remote-device.md)后，优先读取已连接设备。远程断开时，当前录制结束并保存。若本机已有授权，实时列表会切回本机。

查看器读取 `main`、`system`、`crash` 和 `events` 四个缓冲区。按应用筛选依赖日志中的 UID 和可用的包名信息。本机建议使用 Shizuku 或 Root。远程采集使用远程设备的应用信息。

## 排查常见问题

| 现象 | 先检查什么 |
| --- | --- |
| 授权后仍然没有日志 | 确认授权命令中的包名对应已安装的版本，清除应用、级别和规则限制，再回到前台确认系统提示 |
| Android 13 及以上没出现确认弹窗 | 如果刚拒绝过请求，系统可能会记住约一分钟。稍后在前台重试 |
| 重启后 Shizuku 未连接 | 先确认 Shizuku 正在运行，再打开 LogSleuth |
| Root 提示 `Permission denied` | 在 Root 管理器中授权，然后关闭再开启 **使用 Root** |
| 日志有内容但缺少应用名 | 检查日志是否包含 UID。远程设备上多个包共用同一 UID 时，只显示 UID |

## 查看器声明的权限

| 权限 | 用途 |
| --- | --- |
| `READ_LOGS`、`moe.shizuku.manager.permission.API_V23` | 分别用于 ADB 授权和 Shizuku 授权 |
| `FOREGROUND_SERVICE`、`FOREGROUND_SERVICE_SPECIAL_USE` | 录制、崩溃监听、自动化和本地 MCP 等前台服务 |
| `POST_NOTIFICATIONS` | 崩溃提醒与运行中的服务通知 |
| `SYSTEM_ALERT_WINDOW` | 在其他应用上方显示可选的悬浮控件 |
| `RECEIVE_BOOT_COMPLETED` | 重启后尝试恢复已开启的崩溃监听和自动化 |
| `INTERNET` | 检查和下载更新、连接远程 ADB、提供本地 MCP 服务 |
| `REQUEST_INSTALL_PACKAGES` | 请求安装下载的 APK 更新 |

[内嵌 SDK](./sdk.md) 只读取宿主进程的日志，不声明这些权限。
