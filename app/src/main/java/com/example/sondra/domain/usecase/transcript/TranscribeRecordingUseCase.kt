package com.example.sondra.domain.usecase.transcript

import com.example.sondra.data.remote.deepgram.DeepgramRestClient
import com.example.sondra.domain.repository.TranscriptRepository
import kotlinx.coroutines.delay
import java.io.File
import javax.inject.Inject

class TranscribeRecordingUseCase @Inject constructor(
    private val deepgramRestClient: DeepgramRestClient,
    private val transcriptRepository: TranscriptRepository
) {
    suspend operator fun invoke(wavFile: File, apiKey: String, recordingId: String): Boolean {
        repeat(3) { attempt ->
            try {
                val segments = deepgramRestClient.transcribe(wavFile, apiKey, recordingId)
                if (segments.isNotEmpty()) transcriptRepository.insertSegments(segments)
                return true
            } catch (e: Exception) {
                if (attempt < 2) delay(1000L * (1 shl attempt)) // 1s, 2s
            }
        }
        return false
    }
}
