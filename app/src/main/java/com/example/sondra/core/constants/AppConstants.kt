package com.example.sondra.core.constants

object AppConstants {
    const val DEEPGRAM_REST_URL = "https://api.deepgram.com/v1/listen?model=nova-3&diarize=true&punctuate=true&language=multi"

    const val AUDIO_SAMPLE_RATE = 16000
    const val AUDIO_CHANNEL_CONFIG = android.media.AudioFormat.CHANNEL_IN_MONO
    const val AUDIO_FORMAT = android.media.AudioFormat.ENCODING_PCM_16BIT
    const val AUDIO_BUFFER_SIZE = 4096

    const val RECORDINGS_DIR = "recordings"
    const val EXPORTS_DIR = "exports"

    const val PLAYBACK_POLL_INTERVAL_MS = 250L
    const val WAVEFORM_BAR_COUNT = 40
}
