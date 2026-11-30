package com.multiclone.app.virtualization

import android.content.Intent
import android.os.Bundle
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.multiclone.app.data.InstanceRegistryStore
import com.multiclone.app.utils.PocLogger
import java.io.File

/**
 * Shared base for the 5 stub activities (one per virtual slot / process).
 *
 * Each stub runs in its own dedicated Android process (":vproc0"..":vproc4") to prove
 * process-level isolation. When a clone is launched, the stub:
 *   1. Verifies it can load the target app's classes & resources (probe),
 *   2. Attempts to forward to the real target app's launcher activity so the user
 *      actually sees the app open,
 *   3. Falls back to the debug report screen only if the real launch is impossible.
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

        // Quick probe: prove we can load the target app's dex & resources in this process.
        val sandboxEngine = VirtualSandboxEngine(
            context = applicationContext,
            registryStore = InstanceRegistryStore(applicationContext)
        )
        val optDir = File(dataRoot, "dex_opt")
        val probeResult = sandboxEngine.probeClassAndResources(apkPaths, launchActivity, optDir)

        PocLogger.info(
            "Stub slot $slotNumber: instance=$label ($instanceId) target=$targetPkg " +
                "probe=${probeResult.getOrElse { it.message }}"
        )

        // Try to actually launch the real target app so the user sees it open.
        val launchedRealApp = tryLaunchTargetApp(targetPkg)

        if (launchedRealApp) {
            // The real app is now opening; finish the stub so it doesn't linger.
            finish()
            return
        }

        // Fallback: show the probe report (debug screen) when the real app can't be started.
        showReport(
            slotNumber = slotNumber,
            instanceId = instanceId,
            label = label,
            targetPkg = targetPkg,
            dataRoot = dataRoot,
            apkPaths = apkPaths,
            probeResult = probeResult
        )
    }

    /**
     * Attempts to launch the target app via its launcher intent.
     * @return true if an intent was successfully dispatched to the target package.
     */
    private fun tryLaunchTargetApp(targetPkg: String): Boolean {
        if (targetPkg.isBlank()) return false
        return try {
            val pm = packageManager
            val launchIntent = pm.getLaunchIntentForPackage(targetPkg)
            if (launchIntent == null) {
                PocLogger.warn("No launcher intent for $targetPkg")
                return false
            }
            launchIntent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            )
            startActivity(launchIntent)
            PocLogger.info("Dispatched to real app: $targetPkg")
            true
        } catch (e: Exception) {
            PocLogger.error("Failed to launch real app $targetPkg", e)
            false
        }
    }

    private fun showReport(
        slotNumber: Int,
        instanceId: String,
        label: String,
        targetPkg: String,
        dataRoot: String,
        apkPaths: List<String>,
        probeResult: Result<String>
    ) {
        val report = buildString {
            appendLine("Virtual Stub Host Active (Slot $slotNumber)")
            appendLine("Instance: $label ($instanceId)")
            appendLine("Target Package: $targetPkg")
            appendLine("Isolated Data Dir: $dataRoot")
            appendLine("APK Count: ${apkPaths.size}")
            appendLine()
            appendLine("Could not launch the real app, showing probe result instead.")
            appendLine()
            probeResult.fold(
                onSuccess = { msg ->
                    appendLine("RESULT: $msg")
                    appendLine("The target app could not be started from the stub process; " +
                        "this is expected for foreign-UID apps without virtualization support.")
                },
                onFailure = { err ->
                    appendLine("RESULT: FAILED - ${err.javaClass.simpleName}: ${err.message}")
                    appendLine("This is why real compatibility testing is critical on Nothing OS 5.0.")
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
