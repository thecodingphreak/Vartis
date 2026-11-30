package com.vartis.app.data.local

import androidx.room.withTransaction
import com.vartis.app.domain.model.AnnouncementAlert
import com.vartis.app.domain.model.LiveSearchId
import com.vartis.app.domain.model.Watch
import com.vartis.app.domain.repository.WatchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.time.Instant

class RoomWatchRepository(
    private val database: VartisDatabase,
    private val clock: () -> Instant = Instant::now,
) : WatchRepository {

    private val dao = database.watchDao()

    override fun observeWatches(): Flow<List<Watch>> =
        dao.observeAll().map { rows -> rows.map { it.toDomain() } }.distinctUntilChanged()

    override fun observeWatch(id: LiveSearchId): Flow<Watch?> =
        dao.observeById(id.value).map { it?.toDomain() }.distinctUntilChanged()

    override suspend fun getWatch(id: LiveSearchId): Watch? = dao.getById(id.value)?.toDomain()

    override suspend fun createWatch(watch: Watch) {
        dao.insertWithEvents(watch.toEntity(), watch.eventEntities())
    }

    override suspend fun updateWatch(watch: Watch) {
        dao.replaceWithEvents(watch.toEntity(), watch.eventEntities())
    }

    override suspend fun updateWatch(id: LiveSearchId, transform: (Watch) -> Watch): Watch? =
        database.withTransaction {
            val current = dao.getById(id.value)?.toDomain() ?: return@withTransaction null
            val updated = transform(current)
            require(updated.id == id) { "A watch update must not change its id" }
            if (updated != current) dao.replaceWithEvents(updated.toEntity(), updated.eventEntities())
            updated
        }

    override suspend fun togglePaused(id: LiveSearchId): Watch? = updateWatch(id) { it.togglePaused(clock()) }

    override suspend fun markCompleted(id: LiveSearchId): Watch? = updateWatch(id) { it.completed(clock()) }

    override suspend fun deleteWatch(id: LiveSearchId) {
        // Events and alerts go with it via ON DELETE CASCADE.
        dao.deleteWatch(id.value)
    }

    override fun observeAlerts(): Flow<List<AnnouncementAlert>> =
        dao.observeAlerts().map { rows -> rows.map { it.toDomain() } }.distinctUntilChanged()

    override suspend fun addAlert(alert: AnnouncementAlert) {
        dao.upsertAlert(alert.toEntity())
    }

    override suspend fun markAlertRead(alertId: String) {
        dao.markAlertRead(alertId)
    }

    override suspend fun markAllAlertsRead() {
        dao.markAllAlertsRead()
    }

    override suspend fun insertIfAbsent(watches: List<Watch>, alerts: List<AnnouncementAlert>) {
        database.withTransaction {
            watches.forEach { watch ->
                if (!dao.exists(watch.id.value)) dao.insertWithEvents(watch.toEntity(), watch.eventEntities())
            }
            // An alert needs its watch; skip any whose watch isn't stored.
            alerts.forEach { alert ->
                if (dao.exists(alert.watchId.value)) dao.insertAlertIfAbsent(alert.toEntity())
            }
        }
    }
}
