package com.vartis.app.domain.repository

import com.vartis.app.domain.model.LiveSearch
import com.vartis.app.domain.model.LiveSearchId

/**
 * Persistence contract for Live Searches. The domain doesn't know or care
 * whether the implementation (added in M4) uses Room, plain SQLite, or
 * something else.
 */
interface LiveSearchRepository {
    suspend fun save(liveSearch: LiveSearch)
    suspend fun getById(id: LiveSearchId): LiveSearch?
    suspend fun getActive(): List<LiveSearch>
    suspend fun getAll(): List<LiveSearch>
    suspend fun delete(id: LiveSearchId)
}