package com.example.sondra.domain.model

data class ActionItem(
    val id: String,
    val recordingId: String,
    val text: String,
    val isDone: Boolean = false
)
