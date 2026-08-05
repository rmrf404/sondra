package com.example.sondra.data.repository

import com.example.sondra.data.local.dao.TranscriptSegmentDao
import com.example.sondra.data.local.entity.TranscriptSegmentEntity
import com.example.sondra.domain.model.TranscriptSegment
import com.example.sondra.domain.repository.TranscriptRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TranscriptRepositoryImpl @Inject constructor(
    private val dao: TranscriptSegmentDao
) : TranscriptRepository {

    override fun getSegments(recordingId: String): Flow<List<TranscriptSegment>> =
        dao.getSegmentsByRecording(recordingId).map { list -> list.map { it.toDomain() } }

    override suspend fun insertSegment(segment: TranscriptSegment) =
        dao.insert(segment.toEntity())

    override suspend fun insertSegments(segments: List<TranscriptSegment>) =
        dao.insertAll(segments.map { it.toEntity() })

    override suspend fun deleteSegments(recordingId: String) =
        dao.deleteByRecording(recordingId)

    override fun searchSegments(query: String): Flow<List<TranscriptSegment>> =
        dao.searchSegments(query).map { list -> list.map { it.toDomain() } }

    private fun TranscriptSegmentEntity.toDomain() = TranscriptSegment(
        id = id, recordingId = recordingId, speakerId = speakerId,
        text = text, startMs = startMs, endMs = endMs
    )

    private fun TranscriptSegment.toEntity() = TranscriptSegmentEntity(
        id = id, recordingId = recordingId, speakerId = speakerId,
        text = text, startMs = startMs, endMs = endMs
    )
}
