package com.example.sondra.domain.usecase.search

import com.example.sondra.domain.model.Recording
import com.example.sondra.domain.repository.AuthRepository
import com.example.sondra.domain.repository.RecordingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchRecordingsUseCase @Inject constructor(
    private val recordingRepository: RecordingRepository,
    private val authRepository: AuthRepository
) {
    operator fun invoke(query: String): Flow<List<Recording>> {
        val userId = authRepository.getCurrentUser()?.uid ?: ""
        return if (query.isBlank()) recordingRepository.getAllRecordings(userId)
               else recordingRepository.searchRecordings(query, userId)
    }
}
