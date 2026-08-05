package com.example.sondra.domain.repository

import com.example.sondra.domain.model.TranscriptSegment
import kotlinx.coroutines.flow.Flow

interface TranscriptRepository {
    fun getSegments(recordingId: String): Flow<List<TranscriptSegment>>
    suspend fun insertSegment(segment: TranscriptSegment)
    suspend fun insertSegments(segments: List<TranscriptSegment>)
    suspend fun deleteSegments(recordingId: String)
    fun searchSegments(query: String): Flow<List<TranscriptSegment>>
}
