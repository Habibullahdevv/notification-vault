package com.habibullah.notificationvault.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(record: NotificationRecord): Long

    @Query(
        """
        SELECT * FROM notification_records
        WHERE (:query = ''
            OR title LIKE '%' || :query || '%'
            OR body LIKE '%' || :query || '%'
            OR transcript LIKE '%' || :query || '%'
            OR appName LIKE '%' || :query || '%'
            OR subText LIKE '%' || :query || '%')
          AND (:packageName IS NULL OR packageName = :packageName)
        ORDER BY capturedAt DESC
        """
    )
    fun observeRecords(
        query: String,
        packageName: String?
    ): Flow<List<NotificationRecord>>

    @Query(
        """
        SELECT packageName, appName, COUNT(*) AS count
        FROM notification_records
        GROUP BY packageName, appName
        ORDER BY count DESC, appName COLLATE NOCASE ASC
        """
    )
    fun observeApps(): Flow<List<AppCount>>

    @Query("SELECT * FROM notification_records ORDER BY capturedAt DESC")
    suspend fun getAll(): List<NotificationRecord>

    @Query("SELECT COUNT(*) FROM notification_records WHERE capturedAt >= :since")
    fun observeCountSince(since: Long): Flow<Int>

    @Query("DELETE FROM notification_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM notification_records WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)

    @Query("DELETE FROM notification_records")
    suspend fun deleteAll()
}
