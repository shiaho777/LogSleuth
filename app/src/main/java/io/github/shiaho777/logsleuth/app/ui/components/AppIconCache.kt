package io.github.shiaho777.logsleuth.app.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import io.github.shiaho777.logsleuth.app.core.logcat.UidNames
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppIconCache(context: Context, private val scope: CoroutineScope) {
    private val pm = context.packageManager
    private data class AppInfo(val packageName: String?, val label: String?, val icon: ImageBitmap?)

    private val byUid = ConcurrentHashMap<Int, State<AppInfo?>>()
    private val packageIcons = ConcurrentHashMap<String, State<ImageBitmap?>>()
    private val launchable by lazy { loadLaunchable() }
    private val loader = Dispatchers.IO.limitedParallelism(4)

    private fun <T> load(block: () -> T?): State<T?> {
        val result = mutableStateOf<T?>(null)
        scope.launch { result.value = withContext(loader) { block() } }
        return result
    }

    fun iconForPackage(packageName: String?): ImageBitmap? {
        if (packageName.isNullOrBlank()) return null
        return packageIcons.computeIfAbsent(packageName) { name ->
            load { bitmap(name, 96) }
        }.value
    }

    private fun app(uid: Int?): AppInfo? = uid?.let { key ->
        byUid.computeIfAbsent(key) {
            load {
                val name = pickPackage(key)
                val label = UidNames.wellKnownName(key) ?: name?.let { pkg ->
                    runCatching { pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString() }
                        .getOrNull()?.takeIf(String::isNotBlank) ?: pkg
                }
                AppInfo(name, label, name?.let { bitmap(it, 48) })
            }
        }.value
    }

    fun iconFor(uid: Int?): ImageBitmap? = app(uid)?.icon

    fun labelFor(uid: Int?): String? = uid?.let { UidNames.wellKnownName(it) ?: app(it)?.label }

    fun packageFor(uid: Int?): String? = app(uid)?.packageName

    private fun bitmap(name: String, size: Int): ImageBitmap? =
        runCatching { pm.getApplicationIcon(name).toBitmap(size, size).asImageBitmap() }.getOrNull()

    private fun pickPackage(uid: Int): String? {
        val pkgs = runCatching { pm.getPackagesForUid(uid)?.toList() }
            .getOrNull().orEmpty()
        if (pkgs.isEmpty()) return null
        return pkgs.firstOrNull { it in launchable } ?: pkgs.first()
    }

    private fun loadLaunchable(): Set<String> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return runCatching {
            pm.queryIntentActivities(intent, 0)
                .mapTo(HashSet()) { it.activityInfo.packageName }
        }.getOrDefault(emptySet())
    }
}

val LocalAppIconCache = compositionLocalOf<AppIconCache?> { null }
