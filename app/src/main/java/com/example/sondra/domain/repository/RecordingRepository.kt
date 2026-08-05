package com.example.sondra.domain.repository

import com.example.sondra.domain.model.ActionItem
import com.example.sondra.domain.model.Category
import com.example.sondra.domain.model.Recording
import com.example.sondra.domain.model.RecordingMark
import com.example.sondra.domain.model.RecordingStatus
import com.example.sondra.domain.model.Summary
import kotlinx.coroutines.flow.Flow

interface RecordingRepository {
    fun getAllRecordings(userId: String): Flow<List<Recording>>
    fun getRecordingById(id: String): Flow<Recording?>
    suspend fun insertRecording(recording: Recording)
    suspend fun updateRecording(recording: Recording)
    suspend fun deleteRecording(id: String)
    suspend fun updateStatus(id: String, status: RecordingStatus)
    suspend fun updateDuration(id: String, durationMs: Long)
    suspend fun updateTitle(id: String, title: String)
    fun getSummary(recordingId: String): Flow<Summary?>
    suspend fun insertSummary(summary: Summary)
    fun getActionItems(recordingId: String): Flow<List<ActionItem>>
    suspend fun insertActionItems(items: List<ActionItem>)
    suspend fun updateActionItem(item: ActionItem)
    fun getAllCategories(): Flow<List<Category>>
    suspend fun insertCategory(category: Category)
    suspend fun deleteCategory(id: String)
    suspend fun addCategoryToRecording(recordingId: String, categoryId: String)
    suspend fun removeCategoryFromRecording(recordingId: String, categoryId: String)
    suspend fun getRecordingsByStatus(status: RecordingStatus): List<Recording>
    fun searchRecordings(query: String, userId: String): Flow<List<Recording>>
    fun getMarksForRecording(recordingId: String): Flow<List<RecordingMark>>
    suspend fun insertMark(mark: RecordingMark)
    suspend fun deleteMark(id: String)
}
