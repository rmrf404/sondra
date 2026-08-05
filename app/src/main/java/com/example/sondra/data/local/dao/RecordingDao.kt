package com.example.sondra.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.sondra.data.local.entity.RecordingCategoryRef
import com.example.sondra.data.local.entity.RecordingEntity
import com.example.sondra.data.local.entity.RecordingWithCategories
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordingDao {
    @Transaction
    @Query("SELECT * FROM recordings WHERE userId = :userId ORDER BY createdAt DESC")
    fun getAllRecordingsWithCategories(userId: String): Flow<List<RecordingWithCategories>>

    @Transaction
    @Query("SELECT * FROM recordings WHERE id = :id")
    fun getRecordingWithCategoriesById(id: String): Flow<RecordingWithCategories?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(recording: RecordingEntity)

    @Update
    suspend fun update(recording: RecordingEntity)

    @Query("DELETE FROM recordings WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE recordings SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)

    @Query("UPDATE recordings SET durationMs = :durationMs WHERE id = :id")
    suspend fun updateDuration(id: String, durationMs: Long)

    @Query("UPDATE recordings SET title = :title WHERE id = :id")
    suspend fun updateTitle(id: String, title: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrossRef(crossRef: RecordingCategoryRef)

    @Query("DELETE FROM recording_tag_cross_ref WHERE recordingId = :recordingId AND tagId = :categoryId")
    suspend fun deleteCrossRef(recordingId: String, categoryId: String)

    @Query("""
        SELECT DISTINCT r.* FROM recordings r
        LEFT JOIN transcript_segments ts ON ts.recordingId = r.id
        WHERE r.userId = :userId AND (r.title LIKE '%' || :query || '%' OR ts.text LIKE '%' || :query || '%')
        ORDER BY r.createdAt DESC
    """)
    fun searchRecordings(query: String, userId: String): Flow<List<RecordingEntity>>

    @Query("SELECT * FROM recordings WHERE status = :status")
    suspend fun getRecordingsByStatus(status: String): List<RecordingEntity>

    @Query("SELECT COUNT(*) FROM recordings WHERE userId = :userId AND status = 'DONE'")
    suspend fun getDoneRecordingCount(userId: String): Int

    @Query("SELECT COALESCE(SUM(durationMs), 0) FROM recordings WHERE userId = :userId AND status = 'DONE'")
    suspend fun getTotalDurationMs(userId: String): Long
}
