package com.example.sondra.domain.model

data class Recording(
    val id: String,
    val userId: String,
    val title: String,
    val filePath: String,
    val durationMs: Long,
    val createdAt: Long,
    val status: RecordingStatus,
    val speakerCount: Int,
    val categories: List<Category> = emptyList()
)

enum class RecordingStatus {
    RECORDING, PROCESSING, DONE, ERROR
}
