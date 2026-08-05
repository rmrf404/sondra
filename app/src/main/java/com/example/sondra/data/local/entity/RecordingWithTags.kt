package com.example.sondra.data.local.entity

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

data class RecordingWithCategories(
    @Embedded val recording: RecordingEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = RecordingCategoryRef::class,
            parentColumn = "recordingId",
            entityColumn = "tagId"
        )
    )
    val categories: List<CategoryEntity>
)
