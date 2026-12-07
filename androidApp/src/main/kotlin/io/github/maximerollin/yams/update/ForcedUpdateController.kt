package io.github.maximerollin.yams.update

import android.app.Activity
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType

/**
 * Blocks the app behind Google Play's immediate update screen when a mandatory
 * update is available (see [shouldForceUpdate]). Dismissing the update screen
 * closes the app; a download/install failure lets the user keep playing.
 *
 * Must be created in `onCreate` so the activity result launcher is registered
 * before the activity is started. The check runs on every resume, which also
 * resumes an immediate update interrupted by the user leaving the app.
 */
internal class ForcedUpdateController(
    private val activity: ComponentActivity,
) : DefaultLifecycleObserver {
    private val appUpdateManager = AppUpdateManagerFactory.create(activity)
    private var isUpdateFlowRunning = false

    private val updateLauncher = activity.registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        isUpdateFlowRunning = false
        if (result.resultCode == Activity.RESULT_CANCELED) {
            activity.finish()
        }
    }

    init {
        activity.lifecycle.addObserver(this)
    }

    override fun onResume(owner: LifecycleOwner) {
        if (isUpdateFlowRunning || activity.isFinishing) return

        appUpdateManager.appUpdateInfo.addOnSuccessListener { info ->
            if (info.isForced() && !isUpdateFlowRunning && !activity.isFinishing) {
                startImmediateUpdate(info)
            }
        }
    }

    private fun AppUpdateInfo.isForced(): Boolean = shouldForceUpdate(
        updateAvailability = updateAvailability(),
        updatePriority = updatePriority(),
        isImmediateUpdateAllowed = isUpdateTypeAllowed(AppUpdateType.IMMEDIATE),
    )

    private fun startImmediateUpdate(info: AppUpdateInfo) {
        isUpdateFlowRunning = runCatching {
            appUpdateManager.startUpdateFlowForResult(
                info,
                updateLauncher,
                AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build(),
            )
        }.getOrDefault(false)
    }
}
