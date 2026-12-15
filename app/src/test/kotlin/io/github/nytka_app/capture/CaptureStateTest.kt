package io.github.nytka_app.capture

import io.github.nytka_app.pendant.PendantConnection
import io.github.nytka_app.pendant.PendantInfo
import io.github.nytka_app.phonemic.PhoneMicStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class CaptureStateTest {
    private val connected = PendantConnection.Connected(PendantInfo("Omi"))

    @Test
    fun `capture off reads off, whatever else holds`() {
        assertEquals(CaptureState.Off, CaptureState.of(CaptureStatus()))
        assertEquals(CaptureState.Off, CaptureState.of(CaptureStatus(connection = connected), muted = true))
    }

    @Test
    fun `the muted setting wins over a connected pendant`() {
        assertEquals(
            CaptureState.Muted,
            CaptureState.of(CaptureStatus(running = true, connection = connected), muted = true),
        )
        assertEquals(CaptureState.Muted, CaptureState.of(CaptureStatus(running = true), muted = true))
    }

    @Test
    fun `recording needs a connected pendant`() {
        assertEquals(CaptureState.Recording, CaptureState.of(CaptureStatus(running = true, connection = connected)))
        assertEquals(CaptureState.Waiting, CaptureState.of(CaptureStatus(running = true)))
        assertEquals(
            CaptureState.Waiting,
            CaptureState.of(CaptureStatus(running = true, connection = PendantConnection.Connecting)),
        )
    }

    @Test
    fun `phone microphone recording reads recording from phone, whatever the pendant does`() {
        val recording = PhoneMicStatus.Recording
        assertEquals(CaptureState.PhoneRecording, CaptureState.of(CaptureStatus(), phoneMic = recording))
        assertEquals(CaptureState.PhoneRecording, CaptureState.of(CaptureStatus(running = true), phoneMic = recording))
        assertEquals(
            CaptureState.PhoneRecording,
            CaptureState.of(CaptureStatus(running = true, connection = connected), phoneMic = recording),
        )
    }

    @Test
    fun `phone microphone off or failed leaves the pendant's state`() {
        listOf(PhoneMicStatus.Off, PhoneMicStatus.Failed("Stopped")).forEach { mic ->
            assertEquals(CaptureState.Off, CaptureState.of(CaptureStatus(), phoneMic = mic))
            assertEquals(CaptureState.Waiting, CaptureState.of(CaptureStatus(running = true), phoneMic = mic))
            assertEquals(
                CaptureState.Recording,
                CaptureState.of(CaptureStatus(running = true, connection = connected), phoneMic = mic),
            )
        }
    }

    @Test
    fun `phone microphone paused by mute reads muted while the pendant is off or waiting`() {
        val paused = PhoneMicStatus.Paused
        assertEquals(CaptureState.Muted, CaptureState.of(CaptureStatus(), phoneMic = paused))
        assertEquals(CaptureState.Muted, CaptureState.of(CaptureStatus(running = true), phoneMic = paused))
        assertEquals(
            CaptureState.Recording,
            CaptureState.of(CaptureStatus(running = true, connection = connected), phoneMic = paused),
        )
    }

    @Test
    fun `only the two recording states capture`() {
        assertEquals(
            setOf(CaptureState.Recording, CaptureState.PhoneRecording),
            CaptureState.entries.filter { it.capturing }.toSet(),
        )
    }

    @Test
    fun `each state has its own words, and each pendant state its own glyph`() {
        assertEquals(
            CaptureState.entries.size,
            CaptureState.entries
                .map { it.wordRes }
                .distinct()
                .size,
        )
        // Recording from phone shares the pendant's green disc: its words tell them apart.
        assertEquals(CaptureState.Recording.iconRes, CaptureState.PhoneRecording.iconRes)
        assertEquals(
            4,
            CaptureState.entries
                .filter { it != CaptureState.PhoneRecording }
                .map { it.iconRes }
                .distinct()
                .size,
        )
    }
}
