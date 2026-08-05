package com.example.sondra.data.remote.deepgram

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DeepgramPrerecordedResponse(
    val results: DeepgramResults = DeepgramResults()
)

@Serializable
data class DeepgramResults(
    val channels: List<DeepgramChannel> = emptyList()
)

@Serializable
data class DeepgramChannel(
    val alternatives: List<DeepgramAlternative> = emptyList()
)

@Serializable
data class DeepgramAlternative(
    val transcript: String = "",
    val confidence: Double = 0.0,
    val words: List<DeepgramWord> = emptyList()
)

@Serializable
data class DeepgramWord(
    val word: String = "",
    val start: Double = 0.0,
    val end: Double = 0.0,
    val confidence: Double = 0.0,
    val speaker: Int = 0,
    @SerialName("punctuated_word") val punctuatedWord: String = "",
    val language: String = ""
)
