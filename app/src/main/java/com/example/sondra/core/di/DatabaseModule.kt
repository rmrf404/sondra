package com.example.sondra.core.di

import android.content.Context
import androidx.room.Room
import com.example.sondra.data.local.dao.ActionItemDao
import com.example.sondra.data.local.dao.CategoryDao
import com.example.sondra.data.local.dao.RecordingDao
import com.example.sondra.data.local.dao.RecordingMarkDao
import com.example.sondra.data.local.dao.SummaryDao
import com.example.sondra.data.local.dao.TranscriptSegmentDao
import com.example.sondra.data.local.db.SondraDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SondraDatabase =
        Room.databaseBuilder(context, SondraDatabase::class.java, "sondra.db")
            .fallbackToDestructiveMigration(true)
            .build()

    @Provides
    fun provideRecordingDao(db: SondraDatabase): RecordingDao = db.recordingDao()

    @Provides
    fun provideTranscriptSegmentDao(db: SondraDatabase): TranscriptSegmentDao = db.transcriptSegmentDao()

    @Provides
    fun provideSummaryDao(db: SondraDatabase): SummaryDao = db.summaryDao()

    @Provides
    fun provideActionItemDao(db: SondraDatabase): ActionItemDao = db.actionItemDao()

    @Provides
    fun provideCategoryDao(db: SondraDatabase): CategoryDao = db.categoryDao()

    @Provides
    fun provideRecordingMarkDao(db: SondraDatabase): RecordingMarkDao = db.recordingMarkDao()
}
