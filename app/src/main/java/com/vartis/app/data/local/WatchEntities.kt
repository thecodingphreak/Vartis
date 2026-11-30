package com.vartis.app.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

/**
 * Row for one watch: the [com.vartis.app.domain.model.LiveSearch] it wraps
 * (intent, deadline, status, schedule) plus the announcement draft and
 * alert preferences. Timestamps are epoch milliseconds.
 */
@Entity(tableName = "watches")
data class WatchEntity(
    @PrimaryKey val id: String,
    // UserIntent
    val intentId: String,
    val intentDomain: String,
    val rawExpression: String,
    /** JSON array of intent attributes, see [com.vartis.app.data.IntentJson]. */
    val intentAttributes: String,
    val intentActionable: Boolean,
    // LiveSearch
    /** ISO-8601 date, or null for no deadline. */
    val deadline: String?,
    val priority: String,
    val createdAt: Long,
    val status: String,
    val lastCheckedAt: Long?,
    val nextCheckAt: Long?,
    val consecutiveErrorCount: Int,
    val lastError: String?,
    // WatchDraft
    val institution: String,
    val institutionCategory: String,
    val announcement: String,
    val cycle: String?,
    val sourceName: String,
    val sourceUrl: String?,
    val sourceVerification: String,
    // WatchPreferences
    val instantAlert: Boolean,
    val relatedUpdates: Boolean,
    val emailDigest: Boolean,
)

/** One entry in a watch's history. [position] 0 is the newest event. */
@Entity(
    tableName = "watch_events",
    foreignKeys = [
        ForeignKey(
            entity = WatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["watchId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("watchId")],
)
data class WatchEventEntity(
    @PrimaryKey(autoGenerate = true) val rowId: Long = 0,
    val watchId: String,
    val position: Int,
    val kind: String,
    val title: String,
    val at: Long,
    val detail: String?,
)

/** An announcement (or related change) detected for a watch. */
@Entity(
    tableName = "announcement_alerts",
    foreignKeys = [
        ForeignKey(
            entity = WatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["watchId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("watchId")],
)
data class AnnouncementAlertEntity(
    @PrimaryKey val id: String,
    val watchId: String,
    val institution: String,
    val title: String,
    val summary: String,
    val sourceUrl: String?,
    val detectedAt: Long,
    val isRead: Boolean,
    val isImportant: Boolean,
)

data class WatchWithEvents(
    @Embedded val watch: WatchEntity,
    @Relation(parentColumn = "id", entityColumn = "watchId")
    val events: List<WatchEventEntity>,
)
