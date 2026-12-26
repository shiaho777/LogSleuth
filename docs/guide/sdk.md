# Embed the Android SDK

Use `logsleuth-sdk` to collect logs, Java crashes, and signs of an unresponsive main thread in your own Android app (API 26+). The SDK reads only the host process’s Logcat output. It declares no Android permissions, makes no network requests, and works without the LogSleuth viewer.

## Add the dependency

In `settings.gradle.kts`, add this repository inside `dependencyResolutionManagement.repositories`.

```kotlin
maven { url = uri("https://shiaho777.github.io/LogSleuth/maven/") }
```

Add the dependency inside `dependencies` in the app module’s `build.gradle.kts`.

```kotlin
implementation("io.github.shiaho777.logsleuth:logsleuth-sdk:0.6.1")
```

For a local copy, download `logsleuth-sdk-0.6.1-maven.zip` from the [0.6.1 release](https://github.com/shiaho777/LogSleuth/releases/tag/v0.6.1). Extract it into `logsleuth-maven/` at the project root. Check for `logsleuth-maven/io/github/shiaho777/logsleuth/logsleuth-sdk/0.6.1/`. Replace the online repository entry with the following and keep the same dependency.

```kotlin
maven { url = uri(rootDir.resolve("logsleuth-maven")) }
```

## Initialize once

If your app has an `Application` subclass, call `Sleuth.init(this)` in its `onCreate()` after `super.onCreate()`. Otherwise, create one and register it with `android:name=".MyApp"` on the manifest’s `<application>` element.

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

By default the SDK rotates three 2 MiB log files. It also watches the main thread for stalls. Use `Sleuth.onCrash` to receive a pending crash report on the next startup. See the [sample application](https://github.com/shiaho777/LogSleuth/blob/main/sample/src/main/java/io/github/shiaho777/logsleuth/sample/SampleApp.kt) for a working callback.

## Redact values before writing

Redaction rules are opt-in. For example, to save `token=demo` as `token=***`, import `io.github.shiaho777.logsleuth.sdk.SleuthConfig` and replace the initialization call above with this block. The first successful initialization sets the configuration.

```kotlin
val config = SleuthConfig.Builder()
    .addRedaction(Regex("(?<=token=)\\S+"))
    .build()
Sleuth.init(this, config)
```

This pattern matches a non-whitespace value after `token=`. Define and test rules for the specific fields your app logs. Keep secrets out of logs wherever possible.

## Verify a report

1. After initialization, record a test action with `Sleuth.log("Checkout", "Tapped Pay token=demo")`.
2. Call the following from an Activity’s feedback button to open the Android share sheet.

   ```kotlin
   Sleuth.shareLogs(this)
   ```

3. Save the ZIP and choose **Import a log file** in LogSleuth. Search the session for `Tapped Pay`. With the rule above, the line should contain `token=***`.

The ZIP contains rotated logs, app and device details, and the last crash report if available. Review the contents before sending a real report.

## Try the sample app

In the sample, tap **Write 50 log lines**, then **Share captured logs (ZIP)**. Save the archive and open it with **Sessions → Import** in the viewer. Look under **Imported** for the new session and search for `breadcrumb`. The sample writes `breadcrumb: wrote 50 test lines`.

[Build the sample against a local Maven artifact](../developer/release.md#sdk-smoke-build)
