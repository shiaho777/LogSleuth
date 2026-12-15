package io.github.shiaho777.logsleuth.app.core.apps

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.core.content.pm.PackageInfoCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** A launchable app on the device, for pickers and per-app filters. */
data class AppChoice(val packageName: String, val label: String)

/** Name and version of an installed package, captured when a crash lands. */
data class AppIdentity(
    val label: String,
    val versionName: String?,
    val versionCode: Long,
)

/** Loads the list of user-launchable apps (cached after first read). */
@Singleton
class InstalledApps @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    @Volatile
    private var cached: List<AppChoice>? = null

    suspend fun load(refresh: Boolean = false): List<AppChoice> {
        if (!refresh) cached?.let { return it }
        return withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val apps = runCatching {
                pm.queryIntentActivities(intent, PackageManager.MATCH_ALL).mapNotNull { ri ->
                    val info: ApplicationInfo = ri.activityInfo.applicationInfo
                    AppChoice(
                        packageName = info.packageName,
                        label = runCatching { pm.getApplicationLabel(info).toString() }
                            .getOrDefault(info.packageName),
                    )
                }.distinctBy { it.packageName }.sortedBy { it.label.lowercase() }
            }.getOrDefault(emptyList())
            cached = apps
            apps
        }
    }

    suspend fun loadForCapture(remotePackages: Map<Int, String>?): List<AppChoice> =
        remotePackages?.values?.distinct()?.sorted()?.map { AppChoice(it, it) } ?: load()

    /** Null when the package is already gone. */
    fun identity(packageName: String): AppIdentity? = runCatching {
        val pm = context.packageManager
        val info = pm.getPackageInfo(packageName, 0)
        val appInfo = info.applicationInfo
        val label = if (appInfo != null) {
            pm.getApplicationLabel(appInfo).toString()
        } else {
            packageName
        }
        AppIdentity(
            label = label.ifBlank { packageName },
            versionName = info.versionName,
            versionCode = PackageInfoCompat.getLongVersionCode(info),
        )
    }.getOrNull()

    fun resolveUid(packageName: String?): Int? {
        if (packageName == null) return null
        return runCatching {
            context.packageManager.getApplicationInfo(packageName, 0).uid
        }.getOrNull()
    }

    /**
     * Launchable package for [uid] when several share it; otherwise the
     * first package Android lists. Null when the uid maps nowhere.
     */
    fun packageForUid(uid: Int?): String? {
        if (uid == null) return null
        val pkgs = runCatching {
            context.packageManager.getPackagesForUid(uid)?.toList()
        }.getOrNull().orEmpty()
        if (pkgs.isEmpty()) return null
        val launchable = cached?.mapTo(HashSet()) { it.packageName }
        return if (launchable != null) {
            pkgs.firstOrNull { it in launchable } ?: pkgs.first()
        } else {
            pkgs.first()
        }
    }
}
