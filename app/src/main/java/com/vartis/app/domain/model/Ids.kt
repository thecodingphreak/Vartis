package com.vartis.app.domain.model

import java.util.UUID

/**
 * Type-safe identifiers for core domain entities. Backed by UUID strings so
 * any persistence layer (Room, network, etc.) can serialize them without
 * the domain knowing how.
 */
@JvmInline
value class LiveSearchId(val value: String) {
    companion object {
        fun new(): LiveSearchId = LiveSearchId(UUID.randomUUID().toString())
    }
}

@JvmInline
value class UserIntentId(val value: String) {
    companion object {
        fun new(): UserIntentId = UserIntentId(UUID.randomUUID().toString())
    }
}

@JvmInline
value class CandidateId(val value: String) {
    companion object {
        fun new(): CandidateId = CandidateId(UUID.randomUUID().toString())
    }
}

@JvmInline
value class ConnectorId(val value: String)

@JvmInline
value class MatchId(val value: String) {
    companion object {
        fun new(): MatchId = MatchId(UUID.randomUUID().toString())
    }
}