package com.example.sondra.presentation.screens.detail

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.net.Uri
import android.os.SystemClock
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import com.example.sondra.core.constants.AppConstants
import com.example.sondra.data.remote.CloudFunctionsService
import com.example.sondra.data.service.PdfExportService
import com.example.sondra.domain.model.ActionItem
import com.example.sondra.domain.model.Category
import com.example.sondra.domain.model.Recording
import com.example.sondra.domain.model.RecordingMark
import com.example.sondra.domain.model.SubscriptionStatus
import com.example.sondra.domain.model.Summary
import com.example.sondra.domain.model.TranscriptSegment
import com.example.sondra.domain.repository.RecordingRepository
import com.example.sondra.domain.repository.SubscriptionRepository
import com.example.sondra.domain.model.RecordingStatus
import com.example.sondra.domain.usecase.recording.DeleteRecordingUseCase
import com.example.sondra.domain.usecase.recording.ResumeProcessingUseCase
import com.example.sondra.domain.usecase.transcript.GetTranscriptUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import javax.inject.Inject

data class DetailUiState(
    val recording: Recording? = null,
    val transcriptSegments: List<TranscriptSegment> = emptyList(),
    val summary: Summary? = null,
    val actionItems: List<ActionItem> = emptyList(),
    val allCategories: List<Category> = emptyList(),
    val marks: List<RecordingMark> = emptyList(),
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0L,
    val playbackSpeed: Float = 1f,
    val pdfShareUri: Uri? = null,
    val audioShareUri: Uri? = null,
    val transcriptError: Boolean = false,
    val summaryError: Boolean = false,
    val subscriptionStatus: SubscriptionStatus? = null,
    val showReportDialog: Boolean = false,
    val reportType: String = "TRANSCRIPT",
    val reportNotes: String = "",
    val reportSubmitting: Boolean = false,
    val reportSuccess: Boolean = false,
    val reportError: String? = null,
)

@HiltViewModel
class RecordingDetailViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val recordingRepository: RecordingRepository,
    private val getTranscriptUseCase: GetTranscriptUseCase,
    private val deleteRecordingUseCase: DeleteRecordingUseCase,
    private val resumeProcessingUseCase: ResumeProcessingUseCase,
    private val pdfExportService: PdfExportService,
    private val cloudFunctionsService: CloudFunctionsService,
    private val subscriptionRepository: SubscriptionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    private var player: ExoPlayer? = null
    private var positionPollingJob: Job? = null

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val proximitySensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)
    private var proximityListener: SensorEventListener? = null
    private var audioDeviceCallback: AudioDeviceCallback? = null

    fun load(recordingId: String) {
        viewModelScope.launch {
            recordingRepository.getRecordingById(recordingId).collect { recording ->
                val isError = recording?.status == RecordingStatus.ERROR
                _uiState.value = _uiState.value.copy(
                    recording = recording,
                    transcriptError = isError && _uiState.value.transcriptSegments.isEmpty(),
                    summaryError = isError && _uiState.value.summary == null
                )
                recording?.let { setupPlayer(it) }
            }
        }
        viewModelScope.launch {
            getTranscriptUseCase(recordingId).collect { segments ->
                _uiState.value = _uiState.value.copy(transcriptSegments = segments)
            }
        }
        viewModelScope.launch {
            recordingRepository.getSummary(recordingId).collect { summary ->
                _uiState.value = _uiState.value.copy(summary = summary)
            }
        }
        viewModelScope.launch {
            recordingRepository.getActionItems(recordingId).collect { items ->
                _uiState.value = _uiState.value.copy(actionItems = items)
            }
        }
        viewModelScope.launch {
            recordingRepository.getAllCategories().collect { categories ->
                _uiState.value = _uiState.value.copy(allCategories = categories)
            }
        }
        viewModelScope.launch {
            recordingRepository.getMarksForRecording(recordingId).collect { marks ->
                _uiState.value = _uiState.value.copy(marks = marks)
            }
        }
        viewModelScope.launch {
            subscriptionRepository.subscriptionStatus.collect { status ->
                _uiState.value = _uiState.value.copy(subscriptionStatus = status)
            }
        }
    }

    private fun setupPlayer(recording: Recording) {
        if (player != null) return
        val wavPath = recording.filePath.replace(".pcm", ".wav")
        val audioFile = if (File(wavPath).exists()) File(wavPath) else File(recording.filePath)
        if (!audioFile.exists()) return

        val mediaAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .build()

        player = ExoPlayer.Builder(context)
            .setAudioAttributes(mediaAttributes, true)
            .build()
            .also { p ->
                p.setMediaItem(MediaItem.fromUri(android.net.Uri.fromFile(audioFile)))
                p.prepare()
                p.volume = 1.0f
            }
    }

    fun togglePlayback() {
        val p = player ?: return
        if (p.isPlaying) {
            p.pause()
            positionPollingJob?.cancel()
            stopAudioRouting()
            _uiState.value = _uiState.value.copy(isPlaying = false)
        } else {
            startAudioRouting()
            p.play()
            startPositionPolling()
            _uiState.value = _uiState.value.copy(isPlaying = true)
        }
    }

    fun seekTo(positionMs: Long) {
        player?.seekTo(positionMs)
        _uiState.value = _uiState.value.copy(currentPositionMs = positionMs)
    }

    fun cycleSpeed() {
        val speeds = listOf(1f, 1.5f, 2f)
        val current = _uiState.value.playbackSpeed
        val next = speeds[(speeds.indexOf(current) + 1) % speeds.size]
        player?.setPlaybackSpeed(next)
        _uiState.value = _uiState.value.copy(playbackSpeed = next)
    }

    fun toggleActionItem(item: ActionItem) {
        viewModelScope.launch {
            recordingRepository.updateActionItem(item)
        }
    }

    fun addCategoryToRecording(categoryId: String) {
        val recordingId = _uiState.value.recording?.id ?: return
        viewModelScope.launch {
            recordingRepository.addCategoryToRecording(recordingId, categoryId)
        }
    }

    fun removeCategoryFromRecording(categoryId: String) {
        val recordingId = _uiState.value.recording?.id ?: return
        viewModelScope.launch {
            recordingRepository.removeCategoryFromRecording(recordingId, categoryId)
        }
    }

    fun createCategory(name: String) {
        viewModelScope.launch {
            recordingRepository.insertCategory(Category(id = UUID.randomUUID().toString(), name = name))
        }
    }

    fun deleteMark(markId: String) {
        viewModelScope.launch {
            recordingRepository.deleteMark(markId)
        }
    }

    fun retryProcessing() {
        val id = _uiState.value.recording?.id ?: return
        viewModelScope.launch {
            recordingRepository.updateStatus(id, RecordingStatus.PROCESSING)
            resumeProcessingUseCase()
        }
    }

    fun renameRecording(newTitle: String) {
        val recordingId = _uiState.value.recording?.id ?: return
        val trimmed = newTitle.trim().ifEmpty { return }
        viewModelScope.launch {
            recordingRepository.updateTitle(recordingId, trimmed)
        }
    }

    fun deleteRecording(onComplete: () -> Unit) {
        val rec = _uiState.value.recording ?: return
        viewModelScope.launch {
            deleteRecordingUseCase(rec.id, rec.filePath)
            onComplete()
        }
    }

    fun exportToPdf() {
        val state = _uiState.value
        val recording = state.recording ?: return
        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) {
                pdfExportService.export(
                    recording = recording,
                    segments = state.transcriptSegments,
                    summary = state.summary,
                    actionItems = state.actionItems
                )
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            _uiState.value = _uiState.value.copy(pdfShareUri = uri)
        }
    }

    fun clearPdfUri() {
        _uiState.value = _uiState.value.copy(pdfShareUri = null)
    }

    fun shareAudio() {
        val recording = _uiState.value.recording ?: return
        val wavPath = recording.filePath.replace(".pcm", ".wav")
        val audioFile = if (File(wavPath).exists()) File(wavPath) else File(recording.filePath)
        if (!audioFile.exists()) return
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            audioFile
        )
        _uiState.value = _uiState.value.copy(audioShareUri = uri)
    }

    fun clearAudioUri() {
        _uiState.value = _uiState.value.copy(audioShareUri = null)
    }

    fun showReportDialog() {
        _uiState.value = _uiState.value.copy(showReportDialog = true, reportError = null, reportSuccess = false, reportNotes = "", reportType = "TRANSCRIPT")
    }

    fun dismissReportDialog() {
        _uiState.value = _uiState.value.copy(showReportDialog = false, reportError = null, reportSuccess = false)
    }

    fun setReportType(type: String) {
        _uiState.value = _uiState.value.copy(reportType = type)
    }

    fun setReportNotes(notes: String) {
        _uiState.value = _uiState.value.copy(reportNotes = notes)
    }

    fun submitReport() {
        val recordingId = _uiState.value.recording?.id ?: return
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(reportSubmitting = true, reportError = null)
            val result = cloudFunctionsService.submitReport(recordingId, state.reportType, state.reportNotes)
            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(reportSubmitting = false, reportSuccess = true)
            } else {
                _uiState.value = _uiState.value.copy(reportSubmitting = false, reportError = result.exceptionOrNull()?.message ?: "Failed to submit report")
            }
        }
    }

    private fun startPositionPolling() {
        positionPollingJob?.cancel()
        positionPollingJob = viewModelScope.launch {
            while (true) {
                delay(AppConstants.PLAYBACK_POLL_INTERVAL_MS)
                val pos = player?.currentPosition ?: break
                _uiState.value = _uiState.value.copy(currentPositionMs = pos)
                if (player?.isPlaying == false) {
                    stopAudioRouting()
                    _uiState.value = _uiState.value.copy(isPlaying = false)
                    break
                }
            }
        }
    }

    private fun isHeadsetConnected(): Boolean =
        audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS).any {
            it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
            it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
            it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
        }

    private fun isHeadsetDevices(devices: Array<out AudioDeviceInfo>) = devices.any {
        it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
        it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
        it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
    }

    private fun startAudioRouting() {
        routeToSpeaker()
        if (!isHeadsetConnected()) {
            registerProximityListener()
        }
        registerAudioDeviceCallback()
    }

    private fun stopAudioRouting() {
        unregisterProximityListener()
        audioDeviceCallback?.let { audioManager.unregisterAudioDeviceCallback(it) }
        audioDeviceCallback = null
        routeToSpeaker()
    }

    private fun registerAudioDeviceCallback() {
        val callback = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>) {
                if (!isHeadsetDevices(addedDevices)) return
                unregisterProximityListener()
                routeToSpeaker()
            }

            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) {
                if (!isHeadsetDevices(removedDevices) || player?.isPlaying != true) return
                routeToSpeaker()
                registerProximityListener()
            }
        }
        audioDeviceCallback = callback
        audioManager.registerAudioDeviceCallback(callback, null)
    }

    private fun registerProximityListener() {
        val sensor = proximitySensor ?: return
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val ageMs = (SystemClock.elapsedRealtimeNanos() - event.timestamp) / 1_000_000L
                if (ageMs > 500) return   // stale cached value on registration
                if (isHeadsetConnected()) return
                val near = event.values[0] <= sensor.maximumRange * 0.5f
                if (near) routeToEarpiece() else routeToSpeaker()
            }
            override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {}
        }
        proximityListener = listener
        sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
    }

    private fun unregisterProximityListener() {
        proximityListener?.let { sensorManager.unregisterListener(it) }
        proximityListener = null
    }

    private fun routeToEarpiece() {
        val earpiece = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
            .firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE } ?: return
        player?.setPreferredAudioDevice(earpiece)
    }

    private fun routeToSpeaker() {
        player?.setPreferredAudioDevice(null)
    }

    override fun onCleared() {
        super.onCleared()
        stopAudioRouting()
        player?.release()
        player = null
    }
}
