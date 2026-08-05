package com.example.sondra.presentation.screens.recording

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioRecord
import android.media.MediaRecorder
import android.media.audiofx.AutomaticGainControl
import android.media.audiofx.NoiseSuppressor
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import com.example.sondra.data.service.RecordingService
import androidx.lifecycle.viewModelScope
import com.example.sondra.core.constants.AppConstants
import com.example.sondra.core.utils.AudioUtils
import com.example.sondra.data.remote.CloudFunctionsService
import com.example.sondra.domain.model.RecordingMark
import com.example.sondra.domain.model.RecordingStatus
import com.example.sondra.domain.repository.RecordingRepository
import com.example.sondra.domain.usecase.recording.StartRecordingUseCase
import com.example.sondra.domain.usecase.recording.StopRecordingUseCase
import com.example.sondra.core.di.ApplicationScope
import com.example.sondra.domain.repository.SubscriptionRepository
import com.example.sondra.domain.usecase.summary.GenerateSummaryUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import com.example.sondra.domain.usecase.transcript.TranscribeRecordingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import javax.inject.Inject

data class RecordingUiState(
    val isRecording: Boolean = false,
    val isPaused: Boolean = false,
    val elapsedMs: Long = 0L,
    val amplitudes: List<Float> = emptyList(),
    val currentRecordingId: String? = null,
    val error: String? = null,
    val isComplete: Boolean = false,
    val showRenameDialog: Boolean = false,
    val currentTitle: String = "",
    val marks: List<RecordingMark> = emptyList(),
    val pendingMarkTimestamp: Long? = null,
    val pendingMarkId: String? = null,
    val navigateToPaywall: Boolean = false
)

@HiltViewModel
class RecordingViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val startRecordingUseCase: StartRecordingUseCase,
    private val stopRecordingUseCase: StopRecordingUseCase,
    private val transcribeRecordingUseCase: TranscribeRecordingUseCase,
    private val generateSummaryUseCase: GenerateSummaryUseCase,
    private val cloudFunctionsService: CloudFunctionsService,
    private val recordingRepository: RecordingRepository,
    private val subscriptionRepository: SubscriptionRepository,
    @param:ApplicationScope private val applicationScope: CoroutineScope
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecordingUiState())
    val uiState: StateFlow<RecordingUiState> = _uiState.asStateFlow()

    private var audioRecord: AudioRecord? = null
    private var pcmOutputStream: FileOutputStream? = null
    private var currentPcmFile: File? = null
    private var timerJob: Job? = null
    private var recordingJob: Job? = null
    private var startTimeMs: Long = 0L
    private var accumulatedMs: Long = 0L

    fun startRecording() {
        if (!hasAudioPermission()) {
            _uiState.value = _uiState.value.copy(error = "Microphone permission required")
            return
        }

        viewModelScope.launch {
            val recordingId = UUID.randomUUID().toString()
            val recordingsDir = File(context.filesDir, AppConstants.RECORDINGS_DIR).also { it.mkdirs() }
            val pcmFile = File(recordingsDir, "$recordingId.pcm")
            currentPcmFile = pcmFile

            val recording = startRecordingUseCase(
                title = generateTitle(),
                filePath = pcmFile.absolutePath
            )

            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                AppConstants.AUDIO_SAMPLE_RATE,
                AppConstants.AUDIO_CHANNEL_CONFIG,
                AppConstants.AUDIO_FORMAT,
                AppConstants.AUDIO_BUFFER_SIZE * 2
            )
            audioRecord?.audioSessionId?.let { sessionId ->
                if (AutomaticGainControl.isAvailable()) {
                    AutomaticGainControl.create(sessionId)?.enabled = true
                }
                if (NoiseSuppressor.isAvailable()) {
                    NoiseSuppressor.create(sessionId)?.enabled = true
                }
            }
            pcmOutputStream = FileOutputStream(pcmFile)

            _uiState.value = _uiState.value.copy(
                isRecording = true,
                isPaused = false,
                currentRecordingId = recording.id,
                elapsedMs = 0L,
                error = null
            )

            context.startForegroundService(Intent(context, RecordingService::class.java))
            startTimer()
            startAudioCapture()
        }
    }

    private fun startAudioCapture() {
        recordingJob = viewModelScope.launch(Dispatchers.IO) {
            val buffer = ShortArray(AppConstants.AUDIO_BUFFER_SIZE / 2)
            audioRecord?.startRecording()
            while (_uiState.value.isRecording && !_uiState.value.isPaused) {
                val read = audioRecord?.read(buffer, 0, buffer.size) ?: break
                if (read > 0) {
                    val bytes = AudioUtils.shortToBytes(buffer.copyOf(read))
                    pcmOutputStream?.write(bytes)
                    updateAmplitudes(AudioUtils.calculateAmplitude(buffer, read))
                }
            }
        }
    }

    fun stopRecording() {
        viewModelScope.launch {
            val recordingId = _uiState.value.currentRecordingId ?: return@launch
            val durationMs = _uiState.value.elapsedMs

            timerJob?.cancel()
            recordingJob?.cancel()

            if (!_uiState.value.isPaused) {
                audioRecord?.stop()
            }
            audioRecord?.release()
            audioRecord = null
            pcmOutputStream?.close()
            pcmOutputStream = null
            context.stopService(Intent(context, RecordingService::class.java))

            val wavFile = currentPcmFile?.let { pcm ->
                val wav = File(pcm.parent, "${pcm.nameWithoutExtension}.wav")
                AudioUtils.convertPcmToWav(pcm, wav)
                wav
            }

            stopRecordingUseCase(recordingId, durationMs)
            val autoTitle = generateTitle()
            _uiState.value = _uiState.value.copy(
                isRecording = false,
                isPaused = false,
                elapsedMs = durationMs,
                showRenameDialog = true,
                currentTitle = autoTitle
            )

            applicationScope.launch {
                val canUseAi = subscriptionRepository.subscriptionStatus.first().canUseAi
                if (!canUseAi) {
                    recordingRepository.updateStatus(recordingId, RecordingStatus.DONE)
                    return@launch
                }

                val apiKey = try {
                    cloudFunctionsService.getDeepgramToken()
                } catch (e: Exception) {
                    recordingRepository.updateStatus(recordingId, RecordingStatus.ERROR)
                    return@launch
                }

                if (wavFile == null) {
                    recordingRepository.updateStatus(recordingId, RecordingStatus.ERROR)
                    return@launch
                }

                val transcribed = transcribeRecordingUseCase(wavFile, apiKey, recordingId)
                if (!transcribed) {
                    recordingRepository.updateStatus(recordingId, RecordingStatus.ERROR)
                    return@launch
                }

                generateSummaryUseCase(recordingId)
            }
        }
    }

    fun confirmRename(newTitle: String) {
        val recordingId = _uiState.value.currentRecordingId ?: return
        val title = newTitle.trim().ifEmpty { _uiState.value.currentTitle }
        viewModelScope.launch {
            recordingRepository.updateTitle(recordingId, title)
            _uiState.value = _uiState.value.copy(showRenameDialog = false, isComplete = true)
        }
    }

    fun skipRename() {
        _uiState.value = _uiState.value.copy(showRenameDialog = false, isComplete = true)
    }

    fun paywallNavigated() {
        _uiState.update { it.copy(navigateToPaywall = false) }
    }

    fun addMark() {
        if (_uiState.value.currentRecordingId == null) return
        _uiState.value = _uiState.value.copy(
            pendingMarkTimestamp = _uiState.value.elapsedMs,
            pendingMarkId = UUID.randomUUID().toString()
        )
    }

    fun confirmMark(note: String) {
        val recordingId = _uiState.value.currentRecordingId ?: return
        val id = _uiState.value.pendingMarkId ?: return
        val ts = _uiState.value.pendingMarkTimestamp ?: return
        val mark = RecordingMark(id, recordingId, ts, note.trim())
        viewModelScope.launch { recordingRepository.insertMark(mark) }
        _uiState.value = _uiState.value.copy(
            marks = _uiState.value.marks + mark,
            pendingMarkTimestamp = null,
            pendingMarkId = null
        )
    }

    fun skipMark() {
        confirmMark("")
    }

    fun pauseRecording() {
        timerJob?.cancel()
        accumulatedMs = _uiState.value.elapsedMs
        recordingJob?.cancel()
        audioRecord?.stop()
        _uiState.value = _uiState.value.copy(isPaused = true)
    }

    fun resumeRecording() {
        _uiState.value = _uiState.value.copy(isPaused = false)
        startTimer()
        startAudioCapture()
    }

    private fun startTimer() {
        startTimeMs = System.currentTimeMillis()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(100)
                _uiState.value = _uiState.value.copy(
                    elapsedMs = accumulatedMs + (System.currentTimeMillis() - startTimeMs)
                )
            }
        }
    }

    private fun updateAmplitudes(amplitude: Float) {
        val current = _uiState.value.amplitudes.toMutableList()
        current.add(amplitude)
        if (current.size > AppConstants.WAVEFORM_BAR_COUNT) current.removeAt(0)
        _uiState.value = _uiState.value.copy(amplitudes = current)
    }

    private fun generateTitle(): String {
        val sdf = java.text.SimpleDateFormat("MMM d 'at' h:mm a", java.util.Locale.getDefault())
        return "Recording — ${sdf.format(java.util.Date())}"
    }

    private fun hasAudioPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

    override fun onCleared() {
        super.onCleared()
        audioRecord?.release()
        pcmOutputStream?.close()
    }
}
