package com.example.sondra.domain.usecase.recording

import com.example.sondra.data.remote.CloudFunctionsService
import com.example.sondra.domain.model.RecordingStatus
import com.example.sondra.domain.repository.RecordingRepository
import com.example.sondra.domain.repository.TranscriptRepository
import com.example.sondra.domain.usecase.summary.GenerateSummaryUseCase
import com.example.sondra.domain.usecase.transcript.TranscribeRecordingUseCase
import kotlinx.coroutines.flow.first
import java.io.File
import javax.inject.Inject

class ResumeProcessingUseCase @Inject constructor(
    private val recordingRepository: RecordingRepository,
    private val transcriptRepository: TranscriptRepository,
    private val transcribeRecordingUseCase: TranscribeRecordingUseCase,
    private val generateSummaryUseCase: GenerateSummaryUseCase,
    private val cloudFunctionsService: CloudFunctionsService
) {
    suspend operator fun invoke() {
        val stuckRecordings = recordingRepository.getRecordingsByStatus(RecordingStatus.PROCESSING) +
            recordingRepository.getRecordingsByStatus(RecordingStatus.ERROR)
        for (recording in stuckRecordings) {
            try {
                val wavFile = File(recording.filePath.replace(".pcm", ".wav"))
                if (!wavFile.exists()) {
                    recordingRepository.updateStatus(recording.id, RecordingStatus.ERROR)
                    continue
                }
                recordingRepository.updateStatus(recording.id, RecordingStatus.PROCESSING)
                val segments = transcriptRepository.getSegments(recording.id).first()
                if (segments.isEmpty()) {
                    val apiKey = cloudFunctionsService.getDeepgramToken(forceRefresh = false)
                    val transcribed = transcribeRecordingUseCase(wavFile, apiKey, recording.id)
                    if (!transcribed) continue
                }
                val summaryResult = generateSummaryUseCase(recording.id)
                if (summaryResult is GenerateSummaryUseCase.Result.QuotaExceeded) break
            } catch (e: Exception) {
                try {
                    recordingRepository.updateStatus(recording.id, RecordingStatus.ERROR)
                } catch (_: Exception) {}
            }
        }
    }
}
