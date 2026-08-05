package com.example.sondra.data.local.entity

import androidx.room.Entity
import androidx.room.Fts4

@Fts4(contentEntity = TranscriptSegmentEntity::class)
@Entity(tableName = "transcript_segments_fts")
data class TranscriptSegmentFts(
    val text: String,
    val recordingId: String
)
