package io.github.maximerollin.yams.core.analytics

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class IosAnalyticsDispatcherTest {
    @Test
    fun trackerForwardsEquivalentPostHogAndLogSnagEvents() {
        var postHogEvent: String? = null
        var postHogProperties: Map<String, Any>? = null
        var firebaseEvent: String? = null
        var firebaseProperties: Map<String, String>? = null
        var logSnagChannel: String? = null
        var logSnagEvent: String? = null
        var logSnagIcon: String? = null
        var logSnagTags: Map<String, String>? = null
        var logSnagInsight: String? = "not-null"

        IosAnalyticsDispatcher.configure(
            releaseChannel = "production",
            postHogCapture = { event, properties ->
                postHogEvent = event
                postHogProperties = properties
            },
            firebaseCapture = { event, properties ->
                firebaseEvent = event
                firebaseProperties = properties
            },
            logSnagCapture = { channel, event, icon, tags, insight ->
                logSnagChannel = channel
                logSnagEvent = event
                logSnagIcon = icon
                logSnagTags = tags
                logSnagInsight = insight
            },
        )

        PlatformAnalyticsTracker().capture(
            event = "purchase succeeded",
            properties = mapOf("product_id" to "yams_plus", "missing" to null),
        )

        assertEquals("ios purchase succeeded", postHogEvent)
        assertEquals(
            mapOf(
                "product_id" to "yams_plus",
                "platform" to "ios",
                "release_channel" to "production",
            ),
            postHogProperties,
        )
        assertEquals("purchase_succeeded", firebaseEvent)
        assertEquals(
            mapOf(
                "product_id" to "yams_plus",
                "platform" to "ios",
                "release_channel" to "production",
            ),
            firebaseProperties,
        )
        assertEquals("purchases", logSnagChannel)
        assertEquals("purchase succeeded", logSnagEvent)
        assertEquals("🎉", logSnagIcon)
        assertEquals(
            mapOf(
                "product-id" to "yams_plus",
                "platform" to "ios",
                "release-channel" to "production",
            ),
            logSnagTags,
        )
        assertEquals("Purchases succeeded", logSnagInsight)
    }

    @Test
    fun feedOnlyEventsAreForwardedWithoutInsight() {
        var logSnagCalls = 0
        var logSnagChannel: String? = null
        var logSnagEvent: String? = null
        var logSnagInsight: String? = "not-null"

        IosAnalyticsDispatcher.configure(
            releaseChannel = "production",
            postHogCapture = { _, _ -> },
            firebaseCapture = { _, _ -> },
            logSnagCapture = { channel, event, _, _, insight ->
                logSnagCalls++
                logSnagChannel = channel
                logSnagEvent = event
                logSnagInsight = insight
            },
        )

        PlatformAnalyticsTracker().capture(event = "player created")

        assertEquals(1, logSnagCalls)
        assertEquals("players", logSnagChannel)
        assertEquals("player created", logSnagEvent)
        assertNull(logSnagInsight)

        PlatformAnalyticsTracker().capture(event = "unknown event")

        assertEquals(1, logSnagCalls)
    }

    @Test
    fun applicationInstalledUsesIosEventMapping() {
        var capturedEvent: String? = null
        var capturedProperties: Map<String, Any>? = null

        IosAnalyticsDispatcher.configure(
            releaseChannel = "closed",
            postHogCapture = { event, properties ->
                capturedEvent = event
                capturedProperties = properties
            },
            firebaseCapture = { _, _ -> },
            logSnagCapture = { _, _, _, _, _ -> },
        )

        IosAnalyticsDispatcher.captureApplicationInstalled(
            appVersion = "1.0",
            appBuild = "1",
        )

        assertEquals("ios application installed", capturedEvent)
        assertEquals("ios", capturedProperties?.get("platform"))
        assertEquals("closed", capturedProperties?.get("release_channel"))
        assertEquals("1.0", capturedProperties?.get("app_version"))
        assertEquals("1", capturedProperties?.get("app_build"))
    }
}
