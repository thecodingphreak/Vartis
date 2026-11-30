package com.vartis.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchDao {

    // ------------------------------------------------------------ watches

    @Transaction
    @Query("SELECT * FROM watches ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<WatchWithEvents>>

    @Transaction
    @Query("SELECT * FROM watches WHERE id = :id")
    fun observeById(id: String): Flow<WatchWithEvents?>

    @Transaction
    @Query("SELECT * FROM watches WHERE id = :id")
    suspend fun getById(id: String): WatchWithEvents?

    @Query("SELECT EXISTS(SELECT 1 FROM watches WHERE id = :id)")
    suspend fun exists(id: String): Boolean

    /** Aborts on a duplicate id. Never REPLACE here: that would cascade-delete history. */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertWatch(watch: WatchEntity)

    @Update
    suspend fun updateWatchRow(watch: WatchEntity): Int

    @Query("DELETE FROM watches WHERE id = :id")
    suspend fun deleteWatch(id: String)

    @Insert
    suspend fun insertEvents(events: List<WatchEventEntity>)

    @Query("DELETE FROM watch_events WHERE watchId = :watchId")
    suspend fun deleteEvents(watchId: String)

    @Transaction
    suspend fun insertWithEvents(watch: WatchEntity, events: List<WatchEventEntity>) {
        insertWatch(watch)
        insertEvents(events)
    }

    /** Replaces the watch row and its full history. Returns false if the watch doesn't exist. */
    @Transaction
    suspend fun replaceWithEvents(watch: WatchEntity, events: List<WatchEventEntity>): Boolean {
        if (updateWatchRow(watch) == 0) return false
        deleteEvents(watch.id)
        insertEvents(events)
        return true
    }

    // ------------------------------------------------------------ alerts

    @Query("SELECT * FROM announcement_alerts ORDER BY detectedAt DESC")
    fun observeAlerts(): Flow<List<AnnouncementAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAlertIfAbsent(alert: AnnouncementAlertEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAlert(alert: AnnouncementAlertEntity)

    @Query("UPDATE announcement_alerts SET isRead = 1 WHERE id = :id")
    suspend fun markAlertRead(id: String)

    @Query("UPDATE announcement_alerts SET isRead = 1 WHERE isRead = 0")
    suspend fun markAllAlertsRead()
}
