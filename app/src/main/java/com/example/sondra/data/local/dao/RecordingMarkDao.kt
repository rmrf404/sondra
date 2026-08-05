package com.example.sondra.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.sondra.data.local.entity.RecordingMarkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordingMarkDao {
    @Query("SELECT * FROM recording_marks WHERE recordingId = :recordingId ORDER BY timestampMs ASC")
    fun getMarksForRecording(recordingId: String): Flow<List<RecordingMarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(mark: RecordingMarkEntity)

    @Query("DELETE FROM recording_marks WHERE id = :id")
    suspend fun deleteById(id: String)
}
