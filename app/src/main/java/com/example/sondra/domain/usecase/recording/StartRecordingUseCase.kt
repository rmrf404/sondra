package com.example.sondra.domain.usecase.recording

import com.example.sondra.domain.model.Recording
import com.example.sondra.domain.model.RecordingStatus
import com.example.sondra.domain.repository.AuthRepository
import com.example.sondra.domain.repository.RecordingRepository
import java.util.UUID
import javax.inject.Inject

class StartRecordingUseCase @Inject constructor(
    private val recordingRepository: RecordingRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(title: String, filePath: String): Recording {
        val recording = Recording(
            id = UUID.randomUUID().toString(),
            userId = authRepository.getCurrentUser()?.uid ?: "",
            title = title,
            filePath = filePath,
            durationMs = 0L,
            createdAt = System.currentTimeMillis(),
            status = RecordingStatus.RECORDING,
            speakerCount = 0
        )
        recordingRepository.insertRecording(recording)
        return recording
    }
}
