package com.example.sondra.domain.usecase.transcript

import com.example.sondra.domain.model.TranscriptSegment
import com.example.sondra.domain.repository.TranscriptRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTranscriptUseCase @Inject constructor(
    private val transcriptRepository: TranscriptRepository
) {
    operator fun invoke(recordingId: String): Flow<List<TranscriptSegment>> =
        transcriptRepository.getSegments(recordingId)
}
