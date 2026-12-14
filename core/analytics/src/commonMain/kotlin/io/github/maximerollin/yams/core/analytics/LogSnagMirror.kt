package io.github.maximerollin.yams.core.analytics

/**
 * Returns the LogSnag event name for the given raw (un-prefixed) [event] on the
 * supplied [releaseChannel], or `null` when the event is not published to the
 * LogSnag feed or when LogSnag delivery is disabled for that channel.
 *
 * Only events listed in [LOGSNAG_CHANNELS_BY_EVENT] reach the feed; other events
 * may still bump an insight counter through [logSnagInsightTitle].
 *
 * The raw event never receives the `android` platform prefix that PostHog uses.
 */
internal fun logSnagEventName(event: String, releaseChannel: String): String? {
    if (event !in LOGSNAG_CHANNELS_BY_EVENT) return null
    return when (releaseChannel) {
        CLOSED_RELEASE_CHANNEL -> "$CLOSED_EVENT_PREFIX$event"
        PRODUCTION_RELEASE_CHANNEL -> event
        else -> null
    }
}

/**
 * Returns the dedicated LogSnag channel [event] is published to, or `null` when the
 * event is not published to the LogSnag feed.
 */
internal fun logSnagEventChannel(event: String): String? =
    LOGSNAG_CHANNELS_BY_EVENT[event]

/** Returns the single emoji used to identify [event] in LogSnag. */
internal fun logSnagEventIcon(event: String): String =
    LOGSNAG_EVENT_ICONS[event] ?: DEFAULT_LOGSNAG_EVENT_ICON

/**
 * Converts analytics properties to LogSnag string tags, dropping null values and
 * rendering each remaining value with its Kotlin string representation. Keys are
 * normalized to LogSnag's lowercase dash-separated tag format.
 */
internal fun Map<String, Any?>.toLogSnagTags(): Map<String, String> =
    mapNotNull { (key, value) ->
        val tagKey = key.toLogSnagTagKey()
        if (tagKey.isBlank()) {
            null
        } else {
            value?.let { tagKey to it.toString() }
        }
    }.toMap()

private fun String.toLogSnagTagKey(): String =
    lowercase()
        .replace(LOGSNAG_TAG_KEY_SEPARATOR_REGEX, "-")
        .trim('-')

/**
 * Returns the LogSnag insight title whose counter should be incremented for the
 * given raw [event] on the supplied [releaseChannel], or `null` when the event has
 * no associated counter or when delivery is disabled for that channel.
 *
 * The title carries the same `Test ` prefix as events on the `closed` channel so
 * alpha builds never increment the production counters.
 */
internal fun logSnagInsightTitle(event: String, releaseChannel: String): String? {
    val title = INSIGHT_TITLES_BY_EVENT[event] ?: return null
    return when (releaseChannel) {
        CLOSED_RELEASE_CHANNEL -> "$CLOSED_EVENT_PREFIX$title"
        PRODUCTION_RELEASE_CHANNEL -> title
        else -> null
    }
}

private const val CLOSED_RELEASE_CHANNEL = "closed"
private const val PRODUCTION_RELEASE_CHANNEL = "production"
private const val CLOSED_EVENT_PREFIX = "Test "
private val LOGSNAG_TAG_KEY_SEPARATOR_REGEX = Regex("[^a-z]+")

private val INSIGHT_TITLES_BY_EVENT: Map<String, String> = mapOf(
    "game created" to "Games created",
    "game completed" to "Games completed",
    "game abandoned" to "Games abandoned",
    "purchase succeeded" to "Purchases succeeded",
    "review prompt shown" to "Review prompts shown",
)

private const val INSTALLS_CHANNEL = "installs"
private const val GAMES_CHANNEL = "games"
private const val PLAYERS_CHANNEL = "players"
private const val REVIEWS_CHANNEL = "reviews"
private const val ASSISTANT_CHANNEL = "assistant"
private const val PURCHASES_CHANNEL = "purchases"

/** Raw events published to the LogSnag feed, each in its dedicated channel. */
private val LOGSNAG_CHANNELS_BY_EVENT: Map<String, String> = mapOf(
    "application installed" to INSTALLS_CHANNEL,
    "game created" to GAMES_CHANNEL,
    "game completed" to GAMES_CHANNEL,
    "game abandoned" to GAMES_CHANNEL,
    "gameplay density discovery acknowledged" to GAMES_CHANNEL,
    "player created" to PLAYERS_CHANNEL,
    "player updated" to PLAYERS_CHANNEL,
    "player deleted" to PLAYERS_CHANNEL,
    "review discovery acknowledged" to REVIEWS_CHANNEL,
    "review dialog opened" to REVIEWS_CHANNEL,
    "review postponed" to REVIEWS_CHANNEL,
    "review prompt shown" to REVIEWS_CHANNEL,
    "assistant ia clicked" to ASSISTANT_CHANNEL,
    "assistant ia scan started" to ASSISTANT_CHANNEL,
    "dice assistant discovery acknowledged" to ASSISTANT_CHANNEL,
    "paywall screen viewed" to PURCHASES_CHANNEL,
    "purchase started" to PURCHASES_CHANNEL,
    "purchase succeeded" to PURCHASES_CHANNEL,
    "purchase failed" to PURCHASES_CHANNEL,
    "purchase restore started" to PURCHASES_CHANNEL,
    "purchase restore completed" to PURCHASES_CHANNEL,
    "purchase restore failed" to PURCHASES_CHANNEL,
)

private const val DEFAULT_LOGSNAG_EVENT_ICON = "📌"

private val LOGSNAG_EVENT_ICONS: Map<String, String> = mapOf(
    "application installed" to "📲",
    "game created" to "🎲",
    "game completed" to "🏆",
    "game abandoned" to "🚪",
    "gameplay density discovery acknowledged" to "📐",
    "player created" to "👤",
    "player updated" to "✏️",
    "player deleted" to "🗑️",
    "review discovery acknowledged" to "👍",
    "review dialog opened" to "⭐",
    "review postponed" to "⏳",
    "review prompt shown" to "💬",
    "assistant ia clicked" to "🤖",
    "assistant ia scan started" to "📷",
    "dice assistant discovery acknowledged" to "🧠",
    "paywall screen viewed" to "👑",
    "purchase started" to "🛒",
    "purchase succeeded" to "🎉",
    "purchase failed" to "⚠️",
    "purchase restore started" to "🔄",
    "purchase restore completed" to "✅",
    "purchase restore failed" to "❌",
)
