package com.example.sondra.domain.model

data class Summary(
    val id: String,
    val recordingId: String,
    val keyPoints: List<String>,
    val fullSummary: String,
    val generatedAt: Long
)
