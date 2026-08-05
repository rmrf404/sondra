package com.example.sondra.core.utils

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder

object AudioUtils {

    fun writeWavHeader(out: FileOutputStream, sampleRate: Int, channels: Int, bitsPerSample: Int, dataSize: Long) {
        val totalSize = dataSize + 36
        val byteRate = (sampleRate * channels * bitsPerSample / 8).toLong()
        val blockAlign = (channels * bitsPerSample / 8)

        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(totalSize.toInt())
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16) // PCM chunk size
            putShort(1) // PCM format
            putShort(channels.toShort())
            putInt(sampleRate)
            putInt(byteRate.toInt())
            putShort(blockAlign.toShort())
            putShort(bitsPerSample.toShort())
            put("data".toByteArray())
            putInt(dataSize.toInt())
        }
        out.write(header.array())
    }

    fun convertPcmToWav(pcmFile: File, wavFile: File, sampleRate: Int = 16000, channels: Int = 1, bitsPerSample: Int = 16) {
        val pcmSize = pcmFile.length()
        FileOutputStream(wavFile).use { out ->
            writeWavHeader(out, sampleRate, channels, bitsPerSample, pcmSize)
            pcmFile.inputStream().buffered(65_536).use { it.copyTo(out) }
        }
    }

    fun shortToBytes(shorts: ShortArray): ByteArray {
        val bytes = ByteArray(shorts.size * 2)
        ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(shorts)
        return bytes
    }

    fun calculateAmplitude(buffer: ShortArray, size: Int): Float {
        if (size == 0) return 0f
        var sum = 0.0
        for (i in 0 until size) {
            sum += buffer[i].toLong() * buffer[i].toLong()
        }
        return Math.sqrt(sum / size).toFloat() / Short.MAX_VALUE
    }
}
