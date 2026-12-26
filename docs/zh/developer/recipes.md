# 常见改动

按改动类型查找对应步骤。涉及多处共用的数据时，先看[架构](./architecture.md)。

## 1. 新增界面文案

1. 在 `app/src/main/res/values/strings.xml` 和 `app/src/main/res/values-zh-rCN/strings.xml` 中添加相同的键，保持格式参数的位置和类型一致。
2. 运行 `python3 scripts/check_string_parity.py`，检查缺失的键和不匹配的参数。
3. 用 `stringResource(R.string.your_key)` 引用文案。

## 2. 修改解析、筛选或检测逻辑

将逻辑写在 `core/<模块>/` 的纯 Kotlin 代码中，在 `app/src/test/java/…/core/<模块>/` 添加单元测试。引擎和 ViewModel 负责调用并发布结果。例如 `LogFilter.fromLine` 从一行日志生成筛选条件，保存操作由调用方完成。

## 3. 修改日志流

1. 由 `LogcatEngine` 统一管理查看器的 `logcat`，其他组件复用同一条流。
2. 重连时保留 `-T` 时间戳，避免重新读取整个缓冲区。
3. 在 Android 13 及以上保留前台检查。应用处于后台时，不能用应用 UID 启动或重连日志流。
4. 新增缓冲区时同步修改 `LogcatSource.buildCommand` 和 `LogcatCommandTest`。

## 4. 修改前台服务

持续监听使用 `specialUse`。Android 15 对 `dataSync` 有每 24 小时 6 小时的时长限制。通过 `startForegroundOrFalse` 启动，系统拒绝时停止服务。崩溃监听需记录 `watchBlockedAt`，避免立即重试，并在界面显示暂停状态。

## 5. 修改列表界面

1. 将展示组件放入 `StreamChrome.kt`，由 `StreamScreen.kt` 处理状态和手势。
2. 参考 `ScrollRailMath`，把位置与索引转换写成纯函数并添加测试。列表与滑块应使用同一份计数。
3. 对照[手机和平板截图](../screenshots/README.md)，检查中英文、窄屏大字号、平板横屏和键盘弹出状态。确认收起的筛选栏只有一行，窄屏下能从 **更多** 找到会话操作。

## 6. 修改 SDK

SDK 只读取宿主进程日志，保持无权限、无网络且不依赖 libsu。用 `:sample` 验证初始化、采集、崩溃、重新打开、分享 ZIP 和查看器导入。

## 7. 发布

参阅[发布流程](./release.md)、[仓库协作说明](https://github.com/shiaho777/LogSleuth/blob/main/AGENTS.md)和[贡献指南](https://github.com/shiaho777/LogSleuth/blob/main/CONTRIBUTING.md)。
