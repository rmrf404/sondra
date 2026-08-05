package com.example.sondra.domain.usecase.recording

import com.example.sondra.domain.model.RecordingStatus
import com.example.sondra.domain.repository.RecordingRepository
import javax.inject.Inject

class StopRecordingUseCase @Inject constructor(
    private val recordingRepository: RecordingRepository
) {
    suspend operator fun invoke(recordingId: String, durationMs: Long) {
        recordingRepository.updateDuration(recordingId, durationMs)
        recordingRepository.updateStatus(recordingId, RecordingStatus.PROCESSING)
    }
}
