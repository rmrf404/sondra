package com.example.sondra.domain.usecase.recording

import com.example.sondra.data.remote.UserStatsService
import com.example.sondra.domain.repository.RecordingRepository
import java.io.File
import javax.inject.Inject

class DeleteRecordingUseCase @Inject constructor(
    private val recordingRepository: RecordingRepository,
    private val userStatsService: UserStatsService
) {
    suspend operator fun invoke(recordingId: String, filePath: String) {
        recordingRepository.deleteRecording(recordingId)
        val pcmFile = File(filePath)
        val wavFile = File(filePath.replace(".pcm", ".wav"))
        pcmFile.delete()
        wavFile.delete()
        userStatsService.syncStats()
    }
}
