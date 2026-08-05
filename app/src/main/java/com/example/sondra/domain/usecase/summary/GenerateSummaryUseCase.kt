package com.example.sondra.domain.usecase.summary

import com.example.sondra.core.utils.DateUtils
import com.example.sondra.data.remote.CloudFunctionsService
import com.example.sondra.data.remote.UserStatsService
import com.example.sondra.domain.model.ActionItem
import com.example.sondra.domain.model.AiQuotaExceededException
import com.example.sondra.domain.model.RecordingStatus
import com.example.sondra.domain.model.Summary
import com.example.sondra.domain.repository.RecordingRepository
import com.example.sondra.domain.repository.SubscriptionRepository
import com.example.sondra.domain.repository.TranscriptRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject

class GenerateSummaryUseCase @Inject constructor(
    private val transcriptRepository: TranscriptRepository,
    private val recordingRepository: RecordingRepository,
    private val cloudFunctionsService: CloudFunctionsService,
    private val userStatsService: UserStatsService,
    private val subscriptionRepository: SubscriptionRepository
) {
    sealed class Result {
        object Success : Result()
        object QuotaExceeded : Result()
        data class Error(val exception: Exception) : Result()
    }

    suspend operator fun invoke(recordingId: String): Result {
        val segments = transcriptRepository.getSegments(recordingId).first()
        if (segments.isEmpty()) {
            recordingRepository.updateStatus(recordingId, RecordingStatus.ERROR)
            return Result.Error(IllegalStateException("No transcript segments"))
        }

        val formattedTranscript = segments
            .sortedBy { it.startMs }
            .joinToString("\n") { segment ->
                "Speaker ${segment.speakerId + 1} [${DateUtils.formatTimestamp(segment.startMs)}]: ${segment.text}"
            }

        // Gemini is called server-side via our Cloud Function — key never touches the app
        repeat(3) { attempt ->
            try {
                val result = cloudFunctionsService.generateSummary(formattedTranscript)

                val summary = Summary(
                    id = recordingId,
                    recordingId = recordingId,
                    keyPoints = result.keyPoints,
                    fullSummary = result.summary,
                    generatedAt = System.currentTimeMillis()
                )
                recordingRepository.insertSummary(summary)

                val actionItems = result.actionItems.map { text ->
                    ActionItem(id = UUID.randomUUID().toString(), recordingId = recordingId, text = text)
                }
                if (actionItems.isNotEmpty()) {
                    recordingRepository.insertActionItems(actionItems)
                }

                recordingRepository.updateStatus(recordingId, RecordingStatus.DONE)
                userStatsService.syncStats()
                subscriptionRepository.refreshStatus()
                return Result.Success
            } catch (e: AiQuotaExceededException) {
                // Do not retry quota errors — mark done so it isn't stuck in PROCESSING
                recordingRepository.updateStatus(recordingId, RecordingStatus.DONE)
                return Result.QuotaExceeded
            } catch (e: Exception) {
                if (attempt < 2) delay(1000L * (1 shl attempt)) // 1s, 2s
            }
        }
        recordingRepository.updateStatus(recordingId, RecordingStatus.ERROR)
        return Result.Error(Exception("Failed after retries"))
    }
}
