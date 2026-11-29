package com.vartis.app.domain.model

import java.time.LocalDate

/**
 * A Live Search's deadline. First-class per the Vartis spec: it must exist
 * as a real field, not something buried in free text, because it can
 * influence urgency, ranking and notification priority.
 */
sealed class Deadline {
    data object None : Deadline()
    data class On(val date: LocalDate) : Deadline()
}

enum class Priority {
    LOW,
    NORMAL,
    HIGH,
    CRITICAL,
}