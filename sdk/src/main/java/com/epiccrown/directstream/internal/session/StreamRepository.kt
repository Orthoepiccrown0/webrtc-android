package com.epiccrown.directstream.internal.session

import com.epiccrown.directstream.api.CallSnapshot
import kotlinx.coroutines.flow.StateFlow

interface StreamRepository {
    val state: StateFlow<CallSnapshot>

    fun reportFailure(failure: com.epiccrown.directstream.api.CallFailure) {}

    suspend fun dispose() {}

    suspend fun discoverCodecs() {}

    suspend fun setNextCallCodecs(
        preferences: com.epiccrown.directstream.api.CallCodecPreferences,
    ) {}

    suspend fun switchCodecs(
        preferences: com.epiccrown.directstream.api.CallCodecPreferences,
        expectedId: String? = null,
    ) {
        throw com.epiccrown.directstream.api.CodecException(
            com.epiccrown.directstream.api.CodecFailureReason.NO_ACTIVE_CALL,
        )
    }

    suspend fun updateParticipantName(participantName: String?, publish: Boolean) {
        throw UnsupportedOperationException("Participant metadata updates are unsupported.")
    }

    suspend fun initialize()

    suspend fun resetCode()

    fun configureMode(mode: com.epiccrown.directstream.api.CallMode) {}

    suspend fun suspendRegistration() {}

    suspend fun requestConnection(
        code: String,
        mode: com.epiccrown.directstream.api.CallMode,
        microphone: Boolean,
    )

    suspend fun approveConnection(expectedId: String? = null, microphone: Boolean = false)

    suspend fun rejectRequest(requestId: String?) = rejectConnection()

    suspend fun rejectConnection()

    suspend fun cancelRequest(requestId: String?) = cancelConnection()

    suspend fun cancelConnection()

    suspend fun dismissOutcome() {}

    suspend fun disconnect(expectedId: String? = null)

    suspend fun switchCamera(expectedId: String? = null)

    suspend fun removeRecent(id: String) {}

    suspend fun clearRecents() {}

    fun setCallScreenVisible(visible: Boolean) {}

    fun configureMicrophone(allowed: Boolean) {}

    suspend fun setMuted(muted: Boolean, expectedId: String? = null) {}

    suspend fun selectAudioOutput(id: Int, expectedId: String? = null) {}

    suspend fun refreshAudioOutputs(expectedId: String? = null) {}

    suspend fun reviewNotification(requestId: String) {}

    fun onCallServiceStopped() {}

    fun setVisible(visible: Boolean)

    fun refreshPushToken(token: String)
}
