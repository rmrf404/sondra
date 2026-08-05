package com.example.sondra.data.repository

import com.example.sondra.data.local.dao.ActionItemDao
import com.example.sondra.data.local.dao.CategoryDao
import com.example.sondra.data.local.dao.RecordingDao
import com.example.sondra.data.local.dao.RecordingMarkDao
import com.example.sondra.data.local.dao.SummaryDao
import com.example.sondra.data.local.entity.ActionItemEntity
import com.example.sondra.data.local.entity.CategoryEntity
import com.example.sondra.data.local.entity.RecordingCategoryRef
import com.example.sondra.data.local.entity.RecordingEntity
import com.example.sondra.data.local.entity.RecordingMarkEntity
import com.example.sondra.data.local.entity.SummaryEntity
import com.example.sondra.domain.model.ActionItem
import com.example.sondra.domain.model.Category
import com.example.sondra.domain.model.Recording
import com.example.sondra.domain.model.RecordingMark
import com.example.sondra.domain.model.RecordingStatus
import com.example.sondra.domain.model.Summary
import com.example.sondra.domain.repository.RecordingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecordingRepositoryImpl @Inject constructor(
    private val recordingDao: RecordingDao,
    private val summaryDao: SummaryDao,
    private val actionItemDao: ActionItemDao,
    private val categoryDao: CategoryDao,
    private val recordingMarkDao: RecordingMarkDao,
    private val json: Json
) : RecordingRepository {

    override fun getAllRecordings(userId: String): Flow<List<Recording>> =
        recordingDao.getAllRecordingsWithCategories(userId).map { list ->
            list.map { it.toDomain() }
        }

    override fun getRecordingById(id: String): Flow<Recording?> =
        recordingDao.getRecordingWithCategoriesById(id).map { it?.toDomain() }

    override suspend fun insertRecording(recording: Recording) =
        recordingDao.insert(recording.toEntity())

    override suspend fun updateRecording(recording: Recording) =
        recordingDao.update(recording.toEntity())

    override suspend fun deleteRecording(id: String) =
        recordingDao.deleteById(id)

    override suspend fun updateStatus(id: String, status: RecordingStatus) =
        recordingDao.updateStatus(id, status.name)

    override suspend fun updateDuration(id: String, durationMs: Long) =
        recordingDao.updateDuration(id, durationMs)

    override suspend fun updateTitle(id: String, title: String) =
        recordingDao.updateTitle(id, title)

    override fun getSummary(recordingId: String): Flow<Summary?> =
        summaryDao.getSummary(recordingId).map { it?.toDomain() }

    override suspend fun insertSummary(summary: Summary) =
        summaryDao.insert(summary.toEntity(json))

    override fun getActionItems(recordingId: String): Flow<List<ActionItem>> =
        actionItemDao.getActionItems(recordingId).map { list -> list.map { it.toDomain() } }

    override suspend fun insertActionItems(items: List<ActionItem>) =
        actionItemDao.insertAll(items.map { it.toEntity() })

    override suspend fun updateActionItem(item: ActionItem) =
        actionItemDao.update(item.toEntity())

    override fun getAllCategories(): Flow<List<Category>> =
        categoryDao.getAllCategories().map { list -> list.map { it.toDomain() } }

    override suspend fun insertCategory(category: Category) =
        categoryDao.insert(category.toEntity())

    override suspend fun deleteCategory(id: String) =
        categoryDao.deleteById(id)

    override suspend fun addCategoryToRecording(recordingId: String, categoryId: String) =
        recordingDao.insertCrossRef(RecordingCategoryRef(recordingId, categoryId))

    override suspend fun removeCategoryFromRecording(recordingId: String, categoryId: String) =
        recordingDao.deleteCrossRef(recordingId, categoryId)

    override suspend fun getRecordingsByStatus(status: RecordingStatus): List<Recording> =
        recordingDao.getRecordingsByStatus(status.name).map { entity ->
            Recording(entity.id, entity.userId, entity.title, entity.filePath,
                entity.durationMs, entity.createdAt, RecordingStatus.valueOf(entity.status), entity.speakerCount)
        }

    override fun searchRecordings(query: String, userId: String): Flow<List<Recording>> =
        recordingDao.searchRecordings(query, userId).map { list ->
            list.map { Recording(it.id, it.userId, it.title, it.filePath, it.durationMs, it.createdAt, RecordingStatus.valueOf(it.status), it.speakerCount) }
        }

    override fun getMarksForRecording(recordingId: String): Flow<List<RecordingMark>> =
        recordingMarkDao.getMarksForRecording(recordingId).map { list -> list.map { it.toDomain() } }

    override suspend fun insertMark(mark: RecordingMark) =
        recordingMarkDao.insert(mark.toEntity())

    override suspend fun deleteMark(id: String) =
        recordingMarkDao.deleteById(id)

    // Mappers
    private fun com.example.sondra.data.local.entity.RecordingWithCategories.toDomain() = Recording(
        id = recording.id,
        userId = recording.userId,
        title = recording.title,
        filePath = recording.filePath,
        durationMs = recording.durationMs,
        createdAt = recording.createdAt,
        status = RecordingStatus.valueOf(recording.status),
        speakerCount = recording.speakerCount,
        categories = categories.map { Category(it.id, it.name, it.color) }
    )

    private fun Recording.toEntity() = RecordingEntity(
        id = id, userId = userId, title = title, filePath = filePath,
        durationMs = durationMs, createdAt = createdAt,
        status = status.name, speakerCount = speakerCount
    )

    private fun SummaryEntity.toDomain() = Summary(
        id = recordingId, recordingId = recordingId,
        keyPoints = try { json.decodeFromString<List<String>>(keyPoints) } catch (e: Exception) { emptyList() },
        fullSummary = fullSummary, generatedAt = generatedAt
    )

    private fun Summary.toEntity(json: Json) = SummaryEntity(
        recordingId = recordingId,
        keyPoints = json.encodeToString(keyPoints),
        fullSummary = fullSummary,
        generatedAt = generatedAt
    )

    private fun ActionItemEntity.toDomain() = ActionItem(id, recordingId, text, isDone)
    private fun ActionItem.toEntity() = ActionItemEntity(id, recordingId, text, isDone)
    private fun CategoryEntity.toDomain() = Category(id, name, color)
    private fun Category.toEntity() = CategoryEntity(id, name, color)
    private fun RecordingMarkEntity.toDomain() = RecordingMark(id, recordingId, timestampMs, note)
    private fun RecordingMark.toEntity() = RecordingMarkEntity(id, recordingId, timestampMs, note)
}
