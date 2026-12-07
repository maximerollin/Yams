package io.github.maximerollin.yams.update

import com.google.android.play.core.install.model.UpdateAvailability

/**
 * Minimum Play Console in-app update priority (0-5) that makes an update mandatory.
 * The priority is set per release at upload time (see the Play Store deploy workflow).
 */
internal const val FORCED_UPDATE_MIN_PRIORITY: Int = 4

/**
 * Returns `true` when the blocking (immediate) update flow must be shown: either a
 * mandatory update is available, or a previously started immediate update was
 * interrupted and must be resumed.
 */
internal fun shouldForceUpdate(
    updateAvailability: Int,
    updatePriority: Int,
    isImmediateUpdateAllowed: Boolean,
): Boolean {
    if (!isImmediateUpdateAllowed) return false
    return when (updateAvailability) {
        UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> true
        UpdateAvailability.UPDATE_AVAILABLE -> updatePriority >= FORCED_UPDATE_MIN_PRIORITY
        else -> false
    }
}
