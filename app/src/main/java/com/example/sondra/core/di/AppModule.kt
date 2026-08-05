package com.example.sondra.core.di

import com.example.sondra.data.remote.CloudFunctionsService
import com.example.sondra.data.remote.deepgram.DeepgramRestClient
import com.example.sondra.data.repository.RecordingRepositoryImpl
import com.example.sondra.data.repository.TranscriptRepositoryImpl
import com.example.sondra.domain.repository.RecordingRepository
import com.example.sondra.domain.repository.TranscriptRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.functions.FirebaseFunctions
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds @Singleton
    abstract fun bindRecordingRepository(impl: RecordingRepositoryImpl): RecordingRepository

    @Binds @Singleton
    abstract fun bindTranscriptRepository(impl: TranscriptRepositoryImpl): TranscriptRepository

    companion object {
        @Provides @Singleton
        fun provideJson(): Json = Json {
            ignoreUnknownKeys = true
            isLenient = true
            coerceInputValues = true
        }

        @Provides @Singleton
        fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(300, TimeUnit.SECONDS)
            .writeTimeout(600, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            })
            .build()

        @Provides @Singleton
        fun provideDeepgramRestClient(okHttpClient: OkHttpClient, json: Json): DeepgramRestClient =
            DeepgramRestClient(okHttpClient, json)

        @Provides @Singleton @ApplicationScope
        fun provideApplicationScope(): CoroutineScope =
            CoroutineScope(SupervisorJob() + Dispatchers.Default)

        @Provides @Singleton
        fun provideFirebaseFunctions(): FirebaseFunctions = FirebaseFunctions.getInstance()

        @Provides @Singleton
        fun provideCloudFunctionsService(
            functions: FirebaseFunctions,
            auth: FirebaseAuth
        ): CloudFunctionsService = CloudFunctionsService(functions, auth)
    }
}
