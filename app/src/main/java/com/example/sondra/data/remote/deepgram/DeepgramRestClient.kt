package com.example.sondra.data.remote.deepgram

import com.example.sondra.core.constants.AppConstants
import com.example.sondra.domain.model.TranscriptSegment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.util.UUID

class DeepgramRestClient(
    private val okHttpClient: OkHttpClient,
    private val json: Json
) {
    suspend fun transcribe(wavFile: File, apiKey: String, recordingId: String): List<TranscriptSegment> =
        withContext(Dispatchers.IO) {
            val body = wavFile.asRequestBody("audio/wav".toMediaType())
            val request = Request.Builder()
                .url(AppConstants.DEEPGRAM_REST_URL)
                .addHeader("Authorization", "Token $apiKey")
                .post(body)
                .build()

            val responseBody = okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) error("Deepgram REST error: ${response.code}")
                response.body?.string() ?: error("Empty Deepgram response")
            }

            val words = json.decodeFromString<DeepgramPrerecordedResponse>(responseBody)
                .results.channels.firstOrNull()
                ?.alternatives?.firstOrNull()
                ?.words ?: return@withContext emptyList()

            buildSegments(words, recordingId)
        }

    private fun buildSegments(words: List<DeepgramWord>, recordingId: String): List<TranscriptSegment> {
        val segments = mutableListOf<TranscriptSegment>()
        if (words.isEmpty()) return segments

        var runWords = mutableListOf(words.first())

        for (word in words.drop(1)) {
            if (word.speaker == runWords.first().speaker) {
                runWords.add(word)
            } else {
                segments.add(runWords.toSegment(recordingId))
                runWords = mutableListOf(word)
            }
        }
        segments.add(runWords.toSegment(recordingId))
        return segments
    }

    private fun List<DeepgramWord>.toSegment(recordingId: String): TranscriptSegment {
        val text = joinToString(" ") { it.punctuatedWord.ifEmpty { it.word } }
        return TranscriptSegment(
            id = UUID.randomUUID().toString(),
            recordingId = recordingId,
            speakerId = first().speaker,
            text = text,
            startMs = (first().start * 1000).toLong(),
            endMs = (last().end * 1000).toLong()
        )
    }
}
