package com.jellywave.domain.playback

import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Stub DeviceProfileBuilder (Jellyfin SDK not available).
 * In production, this would probe device codec capabilities and tell
 * the server what to DirectPlay vs. transcode.
 */
@Singleton
class DeviceProfileBuilder @Inject constructor() {

    fun buildProfile(): Any? {
        Timber.d("buildProfile: Jellyfin SDK stub - returning null")
        return null
    }
}
