package io.github.nytka_app.capture

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import io.github.nytka_app.R
import io.github.nytka_app.phonemic.PhoneMicStatus

/**
 * The capture states the owner sees, each with its own words and a glyph and thread pattern, so none relies on
 * colour: the top bar, the status card, the notification and the widget all show these. [PhoneRecording] shares
 * [Recording]'s disc and green and differs in its words; only the top bar and the status card show it, since the
 * notification and the widget follow the pendant alone.
 */
enum class CaptureState(
    @StringRes val wordRes: Int,
    @DrawableRes val iconRes: Int,
) {
    Recording(R.string.recording, R.drawable.ic_capture_recording),
    PhoneRecording(R.string.capture_phone_recording, R.drawable.ic_capture_recording),
    Muted(R.string.muted, R.drawable.ic_capture_muted),
    Waiting(R.string.capture_waiting, R.drawable.ic_capture_waiting),
    Off(R.string.capture_off, R.drawable.ic_capture_off),
    ;

    /** Audio is being captured now, from the pendant or the phone's microphone: the green states. */
    val capturing: Boolean get() = this == Recording || this == PhoneRecording

    companion object {
        /**
         * [muted] is the setting, which the UI shows at once; the controller's own flag follows it. While Phone
         * microphone records, that wins over the pendant's state; while it is paused by mute, a pendant that is off
         * or waiting reads [Muted].
         */
        fun of(
            status: CaptureStatus,
            muted: Boolean = status.muted,
            phoneMic: PhoneMicStatus = PhoneMicStatus.Off,
        ): CaptureState {
            if (phoneMic == PhoneMicStatus.Recording) return PhoneRecording
            val pendant =
                when {
                    !status.running -> Off
                    muted -> Muted
                    status.recording -> Recording
                    else -> Waiting
                }
            return if (phoneMic == PhoneMicStatus.Paused && (pendant == Off || pendant == Waiting)) Muted else pendant
        }
    }
}
