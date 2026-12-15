package io.github.nytka_app.ui

import io.github.nytka_app.capture.CaptureState
import io.github.nytka_app.capture.CaptureStatus
import io.github.nytka_app.pendant.PendantConnection
import io.github.nytka_app.pendant.PendantInfo
import io.github.nytka_app.phonemic.PhoneMicStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class StatusUiStateTest {
    @Test
    fun `the top bar reads recording from phone while Phone microphone records without a pendant`() {
        assertEquals(CaptureState.Off, StatusUiState().captureState)
        assertEquals(CaptureState.PhoneRecording, StatusUiState(phoneMic = PhoneMicStatus.Recording).captureState)
    }

    @Test
    fun `the top bar follows the pendant when Phone microphone is off`() {
        val connected = CaptureStatus(running = true, connection = PendantConnection.Connected(PendantInfo("Omi")))
        assertEquals(CaptureState.Recording, StatusUiState(capture = connected).captureState)
        assertEquals(CaptureState.Muted, StatusUiState(capture = connected, muted = true).captureState)
        assertEquals(CaptureState.Waiting, StatusUiState(capture = CaptureStatus(running = true)).captureState)
    }
}
