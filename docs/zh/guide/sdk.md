# 集成 Android SDK

在 Android 8.0（API 26）及以上的应用中接入 `logsleuth-sdk`，可以记录应用日志、Java 崩溃和主线程卡顿。SDK 只读取宿主进程的 Logcat，不申请 Android 权限，不联网。用户无需安装 LogSleuth 查看器。

## 添加依赖

在 `settings.gradle.kts` 的 `dependencyResolutionManagement.repositories` 中加入以下 Maven 仓库。

```kotlin
maven { url = uri("https://shiaho777.github.io/LogSleuth/maven/") }
```

在应用模块 `build.gradle.kts` 的 `dependencies` 中添加依赖。

```kotlin
implementation("io.github.shiaho777.logsleuth:logsleuth-sdk:0.6.4")
```

若要从本地仓库接入，从 [0.6.4 发布页](https://github.com/shiaho777/LogSleuth/releases/tag/v0.6.4) 下载 `logsleuth-sdk-0.6.4-maven.zip`，解压到项目根目录的 `logsleuth-maven/`。确认存在 `logsleuth-maven/io/github/shiaho777/logsleuth/logsleuth-sdk/0.6.4/`，再把上面的在线仓库替换为下列配置，依赖坐标保持不变。

```kotlin
maven { url = uri(rootDir.resolve("logsleuth-maven")) }
```

## 初始化

如果已有 `Application` 子类，在其 `onCreate()` 中调用 `super.onCreate()` 后执行 `Sleuth.init(this)`。如果需要新建子类，记得在 Manifest 的 `<application>` 元素上注册 `android:name=".MyApp"`。

```kotlin
import android.app.Application
import io.github.shiaho777.logsleuth.sdk.Sleuth

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Sleuth.init(this)
    }
}
```

默认轮换保存 3 个日志文件，每个文件上限为 2 MiB。SDK 还会监测主线程卡顿。要在下次启动时收到上次崩溃的报告，可注册 `Sleuth.onCrash` 回调，具体写法见[示例应用](https://github.com/shiaho777/LogSleuth/blob/main/sample/src/main/java/io/github/shiaho777/logsleuth/sample/SampleApp.kt)。

## 在写入文件前脱敏

脱敏规则需要自行配置。例如，要把 `token=demo` 保存为 `token=***`，先导入 `io.github.shiaho777.logsleuth.sdk.SleuthConfig`，再用下面的代码替换上面的初始化调用。配置以第一次成功初始化时传入的值为准。

```kotlin
val config = SleuthConfig.Builder()
    .addRedaction(Regex("(?<=token=)\\S+"))
    .build()
Sleuth.init(this, config)
```

这条规则只匹配 `token=` 后连续的非空白字符。请按实际日志格式为其他敏感字段编写并测试规则，尽量避免把密钥写进日志。

## 验证导出的报告

1. 初始化后，用 `Sleuth.log("Checkout", "Tapped Pay token=demo")` 记录一次测试操作。
2. 在 Activity 的反馈按钮中调用下面的方法，打开系统分享面板。

   ```kotlin
   Sleuth.shareLogs(this)
   ```

3. 保存 ZIP，在 LogSleuth 欢迎页选择 **导入日志文件**。打开会话并搜索 `Tapped Pay`。如果配置了上面的规则，应看到 `token=***`。

ZIP 包含轮换日志、应用和设备信息。如果有上一次崩溃的报告，也会一起打包。发送真实报告前请检查文件内容。

## 用示例应用验证

打开示例应用，点 **写入 50 条日志**，再点 **分享日志压缩包（ZIP）**。保存压缩包，在查看器里点 **会话 → 导入**。从 **已导入** 中打开新会话，搜索 `breadcrumb`，应能找到 `breadcrumb: wrote 50 test lines`。

[用本地 Maven 产物构建示例应用](../developer/release.md#sdk-验证构建)
