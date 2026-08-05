package com.example.sondra.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sondra.core.di.ApplicationScope
import com.example.sondra.domain.model.Category
import com.example.sondra.domain.model.Recording
import com.example.sondra.data.remote.UserStatsService
import com.example.sondra.domain.usecase.recording.DeleteRecordingUseCase
import com.example.sondra.domain.usecase.recording.ResumeProcessingUseCase
import com.example.sondra.domain.repository.RecordingRepository
import com.example.sondra.domain.usecase.search.SearchRecordingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val searchRecordingsUseCase: SearchRecordingsUseCase,
    private val deleteRecordingUseCase: DeleteRecordingUseCase,
    private val recordingRepository: RecordingRepository,
    private val userStatsService: UserStatsService,
    private val resumeProcessingUseCase: ResumeProcessingUseCase,
    @param:ApplicationScope private val applicationScope: CoroutineScope
) : ViewModel() {

    init {
        viewModelScope.launch { userStatsService.ensureUserDocument() }
        applicationScope.launch { resumeProcessingUseCase() }
    }

    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategoryId = MutableStateFlow<String?>(null)

    val recordings: StateFlow<List<Recording>> = _searchQuery
        .flatMapLatest { query -> searchRecordingsUseCase(query) }
        .combine(_selectedCategoryId) { recordings, categoryId ->
            if (categoryId == null) recordings
            else recordings.filter { rec -> rec.categories.any { it.id == categoryId } }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories: StateFlow<List<Category>> = recordingRepository.getAllCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    val selectedCategoryId: StateFlow<String?> = _selectedCategoryId.asStateFlow()

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(categoryId: String?) {
        _selectedCategoryId.value = if (_selectedCategoryId.value == categoryId) null else categoryId
    }

    private val _isSelectionMode = MutableStateFlow(false)
    private val _selectedIds = MutableStateFlow<Set<String>>(emptySet())

    val isSelectionMode: StateFlow<Boolean> = _isSelectionMode.asStateFlow()
    val selectedIds: StateFlow<Set<String>> = _selectedIds.asStateFlow()

    fun enterSelectionMode(recordingId: String) {
        _isSelectionMode.value = true
        _selectedIds.value = setOf(recordingId)
    }

    fun toggleSelection(recordingId: String) {
        val current = _selectedIds.value
        _selectedIds.value = if (recordingId in current) current - recordingId else current + recordingId
    }

    fun selectAll() {
        _selectedIds.value = recordings.value.map { it.id }.toSet()
    }

    fun clearSelection() {
        _isSelectionMode.value = false
        _selectedIds.value = emptySet()
    }

    fun deleteSelected() {
        val ids = _selectedIds.value
        val toDelete = recordings.value.filter { it.id in ids }
        clearSelection()
        viewModelScope.launch {
            toDelete.forEach { deleteRecordingUseCase(it.id, it.filePath) }
        }
    }

    fun deleteRecording(recording: Recording) {
        viewModelScope.launch {
            deleteRecordingUseCase(recording.id, recording.filePath)
        }
    }

    fun createCategory(name: String) {
        viewModelScope.launch {
            recordingRepository.insertCategory(Category(id = UUID.randomUUID().toString(), name = name))
        }
    }

    fun deleteCategory(categoryId: String) {
        viewModelScope.launch {
            recordingRepository.deleteCategory(categoryId)
        }
    }
}
