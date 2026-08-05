package com.example.sondra.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tags")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val color: String = "#888888"
)
