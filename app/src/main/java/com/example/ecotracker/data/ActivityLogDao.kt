package com.example.ecotracker.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityLogDao {

    @Insert
    suspend fun insert(log: ActivityLog)

    @Update
    suspend fun update(log: ActivityLog)

    @Delete
    suspend fun delete(log: ActivityLog)

    @Query("DELETE FROM activity_logs")
    suspend fun deleteAll()

    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<ActivityLog>>

    /** One-shot snapshot of every log, used for CSV export. */
    @Query("SELECT * FROM activity_logs ORDER BY timestamp ASC")
    suspend fun getAllOnce(): List<ActivityLog>

    @Query("SELECT * FROM activity_logs WHERE id = :id")
    suspend fun getById(id: Long): ActivityLog?

    /** Logs from [since] (epoch millis) onwards — used for today/week totals and the chart. */
    @Query("SELECT * FROM activity_logs WHERE timestamp >= :since ORDER BY timestamp ASC")
    fun getLogsSince(since: Long): Flow<List<ActivityLog>>
}
