package io.github.maximerollin.yams.update

import com.google.android.play.core.install.model.UpdateAvailability
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ForcedUpdatePolicyTest {
    @Test
    fun forcesHighPriorityUpdate() {
        assertTrue(
            shouldForceUpdate(
                updateAvailability = UpdateAvailability.UPDATE_AVAILABLE,
                updatePriority = FORCED_UPDATE_MIN_PRIORITY,
                isImmediateUpdateAllowed = true,
            ),
        )
    }

    @Test
    fun ignoresLowPriorityUpdate() {
        assertFalse(
            shouldForceUpdate(
                updateAvailability = UpdateAvailability.UPDATE_AVAILABLE,
                updatePriority = FORCED_UPDATE_MIN_PRIORITY - 1,
                isImmediateUpdateAllowed = true,
            ),
        )
    }

    @Test
    fun resumesInterruptedImmediateUpdate() {
        assertTrue(
            shouldForceUpdate(
                updateAvailability = UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS,
                updatePriority = 0,
                isImmediateUpdateAllowed = true,
            ),
        )
    }

    @Test
    fun ignoresUpdateWhenImmediateFlowNotAllowed() {
        assertFalse(
            shouldForceUpdate(
                updateAvailability = UpdateAvailability.UPDATE_AVAILABLE,
                updatePriority = 5,
                isImmediateUpdateAllowed = false,
            ),
        )
    }

    @Test
    fun ignoresWhenNoUpdate() {
        assertFalse(
            shouldForceUpdate(
                updateAvailability = UpdateAvailability.UPDATE_NOT_AVAILABLE,
                updatePriority = 5,
                isImmediateUpdateAllowed = true,
            ),
        )
    }
}
