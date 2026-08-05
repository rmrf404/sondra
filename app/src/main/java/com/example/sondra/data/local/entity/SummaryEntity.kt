package com.example.sondra.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "summaries")
data class SummaryEntity(
    @PrimaryKey val recordingId: String,
    val keyPoints: String,
    val fullSummary: String,
    val generatedAt: Long
)
