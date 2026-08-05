package com.example.sondra.domain.model

data class TranscriptSegment(
    val id: String,
    val recordingId: String,
    val speakerId: Int,
    val text: String,
    val startMs: Long,
    val endMs: Long,
    val isFinal: Boolean = true
)
