package com.multiclone.app.virtualization

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.AssetManager
import android.content.res.Resources
import com.multiclone.app.data.InstanceRegistryStore
import com.multiclone.app.domain.InstalledAppInfo
import com.multiclone.app.domain.VirtualInstanceRecord
import com.multiclone.app.utils.PocLogger
import dalvik.system.PathClassLoader
import java.io.File

class VirtualSandboxEngine(
    private val context: Context,
    private val registryStore: InstanceRegistryStore,
    private val inspector: ApkPackageInspector = ApkPackageInspector(context)
) {

    fun createVirtualInstance(
        app: InstalledAppInfo,
        customLabel: String,
        slotIndex: Int
    ): Result<VirtualInstanceRecord> {
        require(slotIndex in 0..4) { "PoC supports slots 0..4 (up to 5 virtual instances)" }

        // Validate package name to prevent path traversal
        if (!isValidPackageName(app.packageName)) {
            return Result.failure(IllegalArgumentException("Invalid package name: ${app.packageName}"))
        }

        val instanceId = "${app.packageName.replace('.', '_')}_slot_$slotIndex"
        val instDir = registryStore.createInstanceDirectories(app.packageName, instanceId)

        val record = VirtualInstanceRecord(
            instanceId = instanceId,
            targetPackageName = app.packageName,
            customLabel = customLabel.ifBlank { "${app.label} Clone ${slotIndex + 1}" },
            slotIndex = slotIndex,
            dataRootPath = instDir.absolutePath,
            createdAtEpochMs = System.currentTimeMillis(),
            lastLaunchStatus = "CREATED"
        )
        registryStore.upsert(record)
        PocLogger.info("Created virtual instance '${record.customLabel}' at ${record.dataRootPath}")
        return Result.success(record)
    }

    fun launchInStubProcess(app: InstalledAppInfo, record: VirtualInstanceRecord): Result<String> {
        val spec = inspector.buildLaunchSpec(app)

        if (spec.apkPaths.isEmpty()) {
            return Result.failure(IllegalStateException("No APK path found for ${app.packageName}"))
        }

        if (spec.launchActivityName == null || spec.launchActivityName.isBlank()) {
            return Result.failure(IllegalStateException("No launch activity found for ${app.packageName}"))
        }

        val stubActivityClass = when (record.slotIndex) {
            0 -> StubVirtualActivity0::class.java
            1 -> StubVirtualActivity1::class.java
            2 -> StubVirtualActivity2::class.java
            3 -> StubVirtualActivity3::class.java
            4 -> StubVirtualActivity4::class.java
            else -> StubVirtualActivity0::class.java
        }

        val intent = Intent(context, stubActivityClass).apply {
            putExtra(StubVirtualActivityBase.EXTRA_INSTANCE_ID, record.instanceId)
            putExtra(StubVirtualActivityBase.EXTRA_CUSTOM_LABEL, record.customLabel)
            putExtra(StubVirtualActivityBase.EXTRA_TARGET_PKG, spec.packageName)
            putExtra(StubVirtualActivityBase.EXTRA_LAUNCH_ACTIVITY, spec.launchActivityName)
            putExtra(StubVirtualActivityBase.EXTRA_DATA_ROOT, record.dataRootPath)
            putStringArrayListExtra(StubVirtualActivityBase.EXTRA_APK_PATHS, ArrayList(spec.apkPaths))
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(intent)
            val updated = record.copy(lastLaunchStatus = "DISPATCHED_TO_SLOT_${record.slotIndex}")
            registryStore.upsert(updated)
            return Result.success("Dispatched ${record.customLabel} to stub process :vproc${record.slotIndex}")
        } catch (e: Exception) {
            return Result.failure(IllegalStateException("Failed to launch stub activity: ${e.message}", e))
        }
    }

    /**
     * DEPRECATED: This method redirected to the installed original app via
     * getLaunchIntentForPackage. It is kept only for reference but must NOT be used.
     * The stub activities now perform real class/resource loading instead.
     */
    @Deprecated("Redirects to original app; use launchInStubProcess instead")
    fun launchTargetAppDirectly(app: InstalledAppInfo, record: VirtualInstanceRecord): Result<String> {
        val pm = context.packageManager
        val launchIntent = pm.getLaunchIntentForPackage(app.packageName)

        if (launchIntent == null) {
            return Result.failure(IllegalStateException("No launch intent found for ${app.packageName}"))
        }

        // Create a new intent for the target app with isolated data directory
        val targetIntent = Intent(launchIntent).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP
            )
            // Note: True process isolation requires more complex setup
            // This launches in the same process but with different data dir
            putExtra("multi_clone_instance_id", record.instanceId)
            putExtra("multi_clone_data_root", record.dataRootPath)
        }

        try {
            context.startActivity(targetIntent)
            val updated = record.copy(lastLaunchStatus = "LAUNCHED_DIRECTLY")
            registryStore.upsert(updated)
            return Result.success("Launched ${app.label} directly")
        } catch (e: Exception) {
            return Result.failure(IllegalStateException("Failed to launch target app: ${e.message}", e))
        }
    }

    fun probeClassAndResources(
        apkPaths: List<String>,
        launchActivityName: String?,
        optOutDir: File
    ): Result<String> {
        return try {
            optOutDir.mkdirs()
            val classPath = apkPaths.joinToString(File.pathSeparator)
            val classLoader = PathClassLoader(classPath, context.classLoader)

            @Suppress("DEPRECATION")
            val assetManager = AssetManager::class.java.getDeclaredConstructor().newInstance()
            val addAssetPath = AssetManager::class.java.getMethod("addAssetPath", String::class.java)
            var loadedApks = 0
            apkPaths.forEach { path ->
                val cookie = addAssetPath.invoke(assetManager, path) as? Int ?: 0
                if (cookie != 0) {
                    loadedApks++
                } else {
                    PocLogger.warn("addAssetPath returned 0 for $path")
                }
            }

            @Suppress("DEPRECATION")
            val resources = Resources(assetManager, context.resources.displayMetrics, context.resources.configuration)

            val activityLoaded = if (!launchActivityName.isNullOrBlank()) {
                try {
                    val clazz = classLoader.loadClass(launchActivityName)
                    "Loaded class: ${clazz.name}"
                } catch (e: ClassNotFoundException) {
                    "Class not found: $launchActivityName"
                }
            } else {
                "No entry activity resolved; APK/resources loaded (${loadedApks}/${apkPaths.size} APKs)"
            }

            Result.success("Probe OK: $activityLoaded")
        } catch (t: Throwable) {
            PocLogger.error("Probe failed", t)
            Result.failure(t)
        }
    }

    private fun isValidPackageName(packageName: String): Boolean {
        return packageName.matches(Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)*$"))
    }
}
