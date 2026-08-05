package com.example.sondra.domain.model

data class RecordingMark(
    val id: String,
    val recordingId: String,
    val timestampMs: Long,
    val note: String = ""
)
