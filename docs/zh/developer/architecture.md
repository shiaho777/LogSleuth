# 架构

## 数据流

```text
LogcatSource（本机 / Shizuku / Root / 远程 ADB）
  → LogcatEngine
      ├→ LogHistory → 快照与录制缺口恢复
      ├→ SharedFlow<LogcatEntry> ─┬→ StreamViewModel → LogListPipeline → 界面
      │                           ├→ RecordingManager → 会话文件和 Room 记录
      │                           └→ AutomationManager → 定向广播
      └→ CrashDetector → CrashRecorder → crash_events 和通知

logsleuth-sdk（宿主应用进程）
  Sleuth.init → LogcatCaptureThread
              + SleuthCrashHandler
              + AnrWatchdog
                → LogFileStore → LogSharer
```

## 日志引擎

查看器的单例 `LogcatEngine` 统一管理一个 `logcat` 进程。界面、录制、自动化和崩溃监听分别持有引用。只要还有使用者，引擎就会保持采集。

- **权限。** `AccessPolicy` 在自动模式下依次尝试 Shizuku、已启用并授权的 Root、ADB 授权。用户开启 Root 前不会执行 `su`。
- **缓冲区。** 命令读取 `main`、`system`、`crash` 和 `events`，请求 `uid` 列以便按应用归类。
- **重连。** 本机进程退出后按退避策略重试，用 `-T` 从上次时间戳接续。各远程地址分别维护游标和 UID 映射。远程断开后会尝试可用的本机来源。
- **录制。** 每段会话只对应一台设备。录制器按序号从该来源保留的历史中补回遗漏的日志，无法恢复的缺口会写入会话文件并在回放时显示。
- **Android 13 及以上。** 应用 UID 在后台启动或重连时，系统可能直接拒绝并缓存结果约一分钟。Shizuku 和 Root 通过各自的路径读取日志，无需这次确认。

## 实时列表

`StreamViewModel` 每隔约 16 毫秒批量处理新日志。`LogListPipeline.kt` 管理已接收、筛选后可见、暂停期间积压的三组日志，负责裁剪和恢复顺序。ViewModel 在主线程将变更应用到 `SnapshotStateList`。

| 组件 | 目录 | 用途 |
| --- | --- | --- |
| `LogcatParser` | `core/logcat/` | 解析 threadtime、UID 和跨年时间戳 |
| `EntryAssembler` | `core/logcat/` | 将解析结果组装为带稳定 ID 的日志条目 |
| `LogFilter`、`CompiledFilter` | `core/filter/` | 保存筛选条件并编译匹配器 |
| `CrashDetector` | `core/detect/` | 识别 Java 崩溃、原生崩溃和 ANR |
| `SessionExporter`、`ImportCore` | `core/export/`、`core/importer/` | 导入和导出文本及 ZIP |
| `ScrollRailMath` | `ui/stream/` | 将滑块位置映射到列表索引 |
| `LogListPipeline` | `ui/stream/` | 串行处理缓冲区裁剪和暂停积压 |

## 界面

`NavGraph.kt` 根据窗口宽度选择布局。`InstrumentNavigation.kt` 在紧凑窗口使用 Mochi 的 `MochiTabBar`，在较宽窗口使用 `MochiNavigationRail`。键盘弹出时底栏隐藏，进入详情页时两种导航控件都会隐藏。

`StreamScreen.kt` 管理状态与手势，`StreamChrome.kt` 提供顶部栏、状态提示、跳转按钮、选区工具栏及保存结果面板。`LogScrollRail.kt` 显示当前列表各区段的日志级别、滑块和行号，拖动与点击的计算交给 `ScrollRailMath`。

实时日志和会话回放共用 `FilterBar.kt`。只有实时页会给 `LogEntryDetail.kt` 传入创建筛选的回调。会话列表与回放工具栏使用 `SessionShareSheet.kt`。录制刚结束时使用 `RecordingSavedSheet`。

Mochi 0.7.0 在 Compose 预测布局和实际测量时都会写入滚动区域的尺寸。滚动后展开筛选时，动画目标高度与当前高度可能交替触发重新测量，导致界面卡死。根构建脚本中的 `MochiViewportGuard` 让查看器和示例应用只在实际测量时更新尺寸，保留原有的拖动和回弹动画。

升级 Mochi 时，检查 `OffsetOverscrollEffect` 并在 Android 上运行 `MochiOverscrollTest`。上游修复后即可移除这项保护。手动验证时，先滚动已保存会话的日志，再展开、收起筛选，随后在实时日志页重复同样的操作。

## 崩溃处理

引擎把组装好的条目直接交给 `CrashDetector`。界面筛选和共享流溢出不会影响检测。发现事件时，引擎查找同一设备的录制并提供历史读取入口。`CrashRecorder` 根据保存和通知设置写入事件及上下文，按需发出通知。

## SDK

SDK 运行在宿主应用进程中，不依赖查看器，不申请权限，不联网。

- `LogcatCaptureThread` 使用 `logcat --pid=<宿主 PID>` 读取本进程日志。
- `SleuthCrashHandler` 会继续调用宿主已有的 `UncaughtExceptionHandler`。
- `AnrWatchdog` 监测主线程心跳。
- `LogFileStore` 按配置脱敏并轮换文件，`LogSharer` 打包 ZIP 供用户分享。
