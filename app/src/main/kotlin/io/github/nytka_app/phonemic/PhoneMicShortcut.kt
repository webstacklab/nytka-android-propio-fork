package io.github.nytka_app.phonemic

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

/** What a tap on the Phone microphone widget or tile asks for. */
enum class PhoneMicRequest {
    Start,
    Stop,
    Toggle,
}

/** Why a shortcut opens the Device screen instead of starting Phone microphone. */
enum class PhoneMicBlocker {
    /** No Opus encoder: the Device screen says so. */
    NoEncoder,

    /** The microphone or notification permission is missing: only the Device switch asks for them. */
    Permissions,

    /** The server does not list `phone-mic`, or it did not answer. */
    Server,

    /** The service stopped by itself; the Device screen shows why. */
    Failed,
}

sealed interface PhoneMicOutcome {
    data object Started : PhoneMicOutcome

    data object Stopped : PhoneMicOutcome

    /** It already was what the tap asked for. */
    data object Unchanged : PhoneMicOutcome

    data class OpenDevice(
        val why: PhoneMicBlocker,
    ) : PhoneMicOutcome
}

/**
 * The widget's and the tile's one rule for Phone microphone. Stopping is always allowed. Starting happens only on
 * the user's tap, and only when everything the Device switch would check holds: the encoder, the microphone and
 * notification permissions, and a server that lists `phone-mic`. Otherwise the caller opens the Device screen, where
 * the switch asks Android and shows what is missing; nothing fails silently.
 */
object PhoneMicShortcut {
    fun isOn(status: PhoneMicStatus) = status == PhoneMicStatus.Recording || status == PhoneMicStatus.Paused

    suspend fun run(
        request: PhoneMicRequest,
        controls: PhoneMicControls,
        permissionsGranted: () -> Boolean,
        serverTakesPhoneMic: suspend () -> Boolean,
        startWaitMs: Long = START_WAIT_MS,
    ): PhoneMicOutcome {
        val on = isOn(controls.status.value)
        val wantOn =
            when (request) {
                PhoneMicRequest.Start -> true
                PhoneMicRequest.Stop -> false
                PhoneMicRequest.Toggle -> !on
            }
        if (!wantOn) {
            if (!on) return PhoneMicOutcome.Unchanged
            controls.stop()
            return PhoneMicOutcome.Stopped
        }
        if (on) return PhoneMicOutcome.Unchanged
        if (!controls.available()) return PhoneMicOutcome.OpenDevice(PhoneMicBlocker.NoEncoder)
        if (!permissionsGranted()) return PhoneMicOutcome.OpenDevice(PhoneMicBlocker.Permissions)
        if (!serverTakesPhoneMic()) return PhoneMicOutcome.OpenDevice(PhoneMicBlocker.Server)
        controls.start()
        // The caller stays in the foreground until the service has answered: Android checks that when it starts.
        val answer = withTimeoutOrNull(startWaitMs) { controls.status.first { it != PhoneMicStatus.Off } }
        return if (answer is PhoneMicStatus.Failed) {
            PhoneMicOutcome.OpenDevice(PhoneMicBlocker.Failed)
        } else {
            PhoneMicOutcome.Started
        }
    }

    const val START_WAIT_MS = 3_000L
}
