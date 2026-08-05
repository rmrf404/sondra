package com.example.sondra.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recordings")
data class RecordingEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val filePath: String,
    val durationMs: Long,
    val createdAt: Long,
    val status: String,
    val speakerCount: Int
)
