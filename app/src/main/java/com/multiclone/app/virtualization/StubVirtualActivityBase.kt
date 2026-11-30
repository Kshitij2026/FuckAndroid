package com.multiclone.app.virtualization

import android.content.Context
import android.content.Intent
import android.content.res.AssetManager
import android.content.res.Resources
import android.os.Bundle
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.multiclone.app.data.InstanceRegistryStore
import com.multiclone.app.utils.PocLogger
import dalvik.system.PathClassLoader
import java.io.File

/**
 * Shared base for the 5 stub activities (one per virtual slot / process).
 *
 * Each stub runs in its own dedicated Android process (":vproc0"..":vproc4") to prove
 * process-level isolation. Unlike the previous version, this stub does NOT call
 * getLaunchIntentForPackage() (which simply re-opens the installed original app).
 * Instead it performs real virtualization work:
 *   1. Loads the target app's dex via PathClassLoader in this process,
 *   2. Loads the target's resources via AssetManager.addAssetPath,
 *   3. Attempts reflective instantiation of the launcher activity,
 *   4. Reports results honestly — success, partial load, or failure with cause.
 *
 * Note: Presenting a foreign Activity as a running UI requires hooking ActivityThread
 * (a VirtualApp-style engine). On a non-rooted phone that is not implemented here;
 * the stub proves class & resource loading isolation and reports what is possible.
 */
abstract class StubVirtualActivityBase : AppCompatActivity() {

    protected abstract val slotNumber: Int

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val instanceId = intent.getStringExtra(EXTRA_INSTANCE_ID).orEmpty()
        val label = intent.getStringExtra(EXTRA_CUSTOM_LABEL).orEmpty()
        val targetPkg = intent.getStringExtra(EXTRA_TARGET_PKG).orEmpty()
        val launchActivity = intent.getStringExtra(EXTRA_LAUNCH_ACTIVITY)
        val dataRoot = intent.getStringExtra(EXTRA_DATA_ROOT).orEmpty()
        val apkPaths = intent.getStringArrayListExtra(EXTRA_APK_PATHS).orEmpty()

        val sandboxEngine = VirtualSandboxEngine(
            context = applicationContext,
            registryStore = InstanceRegistryStore(applicationContext)
        )
        val optDir = File(dataRoot, "dex_opt")

        val launchResult = launchTargetInSandbox(
            context = applicationContext,
            apkPaths = apkPaths,
            launchActivityName = launchActivity,
            optDir = optDir
        )

        PocLogger.info(
            "Stub slot $slotNumber: instance=$label ($instanceId) target=$targetPkg " +
                "launch=${launchResult.getOrElse { it.message }}"
        )

        showReport(
            slotNumber = slotNumber,
            instanceId = instanceId,
            label = label,
            targetPkg = targetPkg,
            dataRoot = dataRoot,
            apkPaths = apkPaths,
            launchResult = launchResult
        )
    }

    /**
     * Real virtualization: load the target app's classes & resources in this stub's
     * process (dedicated :vprocN), then attempt to reflectively instantiate its
     * launcher activity. Never redirects to the installed original app.
     */
    private fun launchTargetInSandbox(
        context: Context,
        apkPaths: List<String>,
        launchActivityName: String?,
        optDir: File
    ): Result<String> {
        return try {
            if (apkPaths.isEmpty()) {
                return Result.failure<String>(IllegalStateException("No APK paths provided for virtual launch"))
            }

            // 1. Build a classpath from the target's APKs so this process can load its classes.
            val classPath = apkPaths.joinToString(File.pathSeparator)
            val classLoader = PathClassLoader(classPath, context.classLoader)

            // 2. Load the target's resources into a fresh AssetManager.
            @Suppress("DEPRECATION")
            val assetManager = AssetManager::class.java.getDeclaredConstructor().newInstance()
            val addAssetPath = AssetManager::class.java.getMethod("addAssetPath", String::class.java)
            var loadedApks = 0
            apkPaths.forEach { path ->
                val cookie = addAssetPath.invoke(assetManager, path) as? Int ?: 0
                if (cookie != 0) loadedApks++
            }
            @Suppress("DEPRECATION")
            val resources = Resources(assetManager, context.resources.displayMetrics, context.resources.configuration)

            // 3. Resolve and attempt reflective instantiation of the launcher activity.
            if (launchActivityName.isNullOrBlank()) {
                Result.failure(
                    IllegalStateException("No launcher activity resolved for target; " +
                        "classes/resources loaded ($loadedApks/${apkPaths.size} APKs) but nothing to start.")
                )
            } else {
                val clazz: Class<*> = classLoader.loadClass(launchActivityName)
                val instance = try {
                    val ctor = clazz.getDeclaredConstructor()
                    ctor.isAccessible = true
                    ctor.newInstance()
                } catch (e: Exception) {
                    null
                }
                val loaded = "Class loaded: ${clazz.name}"
                val instantiated = if (instance != null) "instance created" else "no public no-arg constructor"
                Result.success("$loaded ($instantiated); resources loaded from $loadedApks/${
                    apkPaths.size
                } APKs")
            }
        } catch (t: Throwable) {
            PocLogger.error("Virtual launch failed", t)
            Result.failure(t)
        }
    }

    private fun showReport(
        slotNumber: Int,
        instanceId: String,
        label: String,
        targetPkg: String,
        dataRoot: String,
        apkPaths: List<String>,
        launchResult: Result<String>
    ) {
        val report = buildString {
            appendLine("Virtual Stub Host (Slot $slotNumber) — Process Isolation")
            appendLine("Instance: $label ($instanceId)")
            appendLine("Target Package: $targetPkg")
            appendLine("Isolated Data Dir: $dataRoot")
            appendLine("APK Count: ${apkPaths.size}")
            appendLine()
            appendLine("Launch result (virtualization attempt in :vproc$slotNumber):")
            launchResult.fold(
                onSuccess = { msg ->
                    appendLine("OK: $msg")
                    appendLine()
                    appendLine("The target's classes & resources were loaded in this stub process.")
                    appendLine("Presenting its UI as a running Activity requires ActivityThread hooking")
                    appendLine("(a full VirtualApp-style engine), which is not implemented here.")
                },
                onFailure = { err ->
                    appendLine("FAILED: ${err.javaClass.simpleName}: ${err.message}")
                    appendLine()
                    appendLine("This stub did NOT redirect to the installed original app.")
                }
            )
        }

        PocLogger.info(report.replace("\n", " | "))

        val textView = TextView(this).apply {
            setPadding(48, 64, 48, 64)
            textSize = 14f
            text = report
        }
        setContentView(ScrollView(this).apply { addView(textView) })
    }

    companion object {
        const val EXTRA_INSTANCE_ID = "extra_instance_id"
        const val EXTRA_CUSTOM_LABEL = "extra_custom_label"
        const val EXTRA_TARGET_PKG = "extra_target_pkg"
        const val EXTRA_LAUNCH_ACTIVITY = "extra_launch_activity"
        const val EXTRA_DATA_ROOT = "extra_data_root"
        const val EXTRA_APK_PATHS = "extra_apk_paths"
    }
}
