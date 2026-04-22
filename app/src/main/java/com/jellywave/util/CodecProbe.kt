package com.jellywave.util

import android.media.MediaCodecList
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Probes the device's media codec capabilities to determine optimal
 * playback strategy. Critical for Rockbox/DAP devices (Innioasis Y1 etc.)
 * that may lack software decoders for FLAC, OPUS, Vorbis.
 */
@Singleton
class CodecProbe @Inject constructor() {

    data class CodecCapabilities(
        val canDirectPlayFlac: Boolean,
        val canDirectPlayOpus: Boolean,
        val canDirectPlayVorbis: Boolean,
        val canDirectPlayMp3: Boolean,
        val canDirectPlayAac: Boolean,
        val canDirectPlayAlac: Boolean,
        /** True if the device is missing key decoders and should default to transcoding. */
        val shouldDefaultToTranscode: Boolean,
        /** Recommended transcode bitrate in kbps if shouldDefaultToTranscode is true. */
        val recommendedTranscodeBitrateKbps: Int
    )

    private var cachedCapabilities: CodecCapabilities? = null

    fun probe(): CodecCapabilities {
        cachedCapabilities?.let { return it }

        val supportedMimeTypes = try {
            MediaCodecList(MediaCodecList.ALL_CODECS)
                .codecInfos
                .filter { !it.isEncoder }  // Get decoders, not encoders
                .flatMap { info -> info.supportedTypes.map { it.lowercase() } }
                .toSet()
        } catch (e: Exception) {
            Timber.d("CodecProbe: Failed to enumerate codecs: ${e.message}")
            emptySet()
        }

        Timber.d("CodecProbe: supported MIME types = $supportedMimeTypes")

        val canFlac = supportedMimeTypes.any { it.contains("flac") }
        val canOpus = supportedMimeTypes.any { it.contains("opus") }
        val canVorbis = supportedMimeTypes.any { it.contains("vorbis") }
        val canMp3 = supportedMimeTypes.any { it.contains("mpeg") || it.contains("mp3") }
        val canAac = supportedMimeTypes.any { it.contains("aac") }
        val canAlac = supportedMimeTypes.any { it.contains("alac") }

        // If key lossless/modern codecs are missing → recommend transcoding
        val shouldTranscode = !canFlac || !canOpus || !canVorbis

        val capabilities = CodecCapabilities(
            canDirectPlayFlac = canFlac,
            canDirectPlayOpus = canOpus,
            canDirectPlayVorbis = canVorbis,
            canDirectPlayMp3 = canMp3,
            canDirectPlayAac = canAac,
            canDirectPlayAlac = canAlac,
            shouldDefaultToTranscode = shouldTranscode,
            recommendedTranscodeBitrateKbps = if (shouldTranscode) 320 else 0
        )

        Timber.d("CodecProbe: $capabilities")
        cachedCapabilities = capabilities
        return capabilities
    }
}
