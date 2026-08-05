package com.example.sondra.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.sondra.data.local.dao.ActionItemDao
import com.example.sondra.data.local.dao.CategoryDao
import com.example.sondra.data.local.dao.RecordingDao
import com.example.sondra.data.local.dao.RecordingMarkDao
import com.example.sondra.data.local.dao.SummaryDao
import com.example.sondra.data.local.dao.TranscriptSegmentDao
import com.example.sondra.data.local.entity.ActionItemEntity
import com.example.sondra.data.local.entity.CategoryEntity
import com.example.sondra.data.local.entity.RecordingCategoryRef
import com.example.sondra.data.local.entity.RecordingEntity
import com.example.sondra.data.local.entity.RecordingMarkEntity
import com.example.sondra.data.local.entity.SummaryEntity
import com.example.sondra.data.local.entity.TranscriptSegmentEntity
import com.example.sondra.data.local.entity.TranscriptSegmentFts

@Database(
    entities = [
        RecordingEntity::class,
        TranscriptSegmentEntity::class,
        TranscriptSegmentFts::class,
        SummaryEntity::class,
        ActionItemEntity::class,
        CategoryEntity::class,
        RecordingCategoryRef::class,
        RecordingMarkEntity::class,
    ],
    version = 4,
    exportSchema = false
)
abstract class SondraDatabase : RoomDatabase() {
    abstract fun recordingDao(): RecordingDao
    abstract fun transcriptSegmentDao(): TranscriptSegmentDao
    abstract fun summaryDao(): SummaryDao
    abstract fun actionItemDao(): ActionItemDao
    abstract fun categoryDao(): CategoryDao
    abstract fun recordingMarkDao(): RecordingMarkDao
}
