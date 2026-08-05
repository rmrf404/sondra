package com.example.sondra.data.remote.gemini

import kotlinx.serialization.Serializable

@Serializable
data class GeminiAnalysisResult(
    val summary: String = "",
    val keyPoints: List<String> = emptyList(),
    val actionItems: List<String> = emptyList()
)
