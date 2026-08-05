package com.example.sondra.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.sondra.data.local.entity.ActionItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ActionItemDao {
    @Query("SELECT * FROM action_items WHERE recordingId = :recordingId ORDER BY rowid ASC")
    fun getActionItems(recordingId: String): Flow<List<ActionItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ActionItemEntity>)

    @Update
    suspend fun update(item: ActionItemEntity)

    @Query("DELETE FROM action_items WHERE recordingId = :recordingId")
    suspend fun deleteByRecording(recordingId: String)
}
