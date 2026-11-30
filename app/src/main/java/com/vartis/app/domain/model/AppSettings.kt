package com.vartis.app.domain.model

import java.time.Duration

enum class CheckFrequency(val label: String, val interval: Duration) {
    HOURLY("Hourly", Duration.ofHours(1)),
    SIX_HOURS("Every 6 h", Duration.ofHours(6)),
    DAILY("Daily", Duration.ofDays(1)),
}

data class AppSettings(
    val displayName: String = "Guest",
    val pushAlerts: Boolean = true,
    val importantOnly: Boolean = false,
    val quietHours: Boolean = false,
    val emailDigest: Boolean = false,
    val checkFrequency: CheckFrequency = CheckFrequency.SIX_HOURS,
    val autoCompleteOnFound: Boolean = false,
    val officialDomainsOnly: Boolean = true,
)
