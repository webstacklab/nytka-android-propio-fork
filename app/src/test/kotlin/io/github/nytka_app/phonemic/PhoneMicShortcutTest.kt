package io.github.nytka_app.phonemic

import io.github.nytka_app.FakePhoneMicControls
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class PhoneMicShortcutTest {
    private val controls = FakePhoneMicControls()
    private var permissions = true
    private var server = true
    private var serverAsked = 0

    private suspend fun tap(request: PhoneMicRequest) =
        PhoneMicShortcut.run(
            request,
            controls,
            permissionsGranted = { permissions },
            serverTakesPhoneMic = {
                serverAsked++
                server
            },
        )

    @Test
    fun `start starts when everything holds`() =
        runTest {
            assertEquals(PhoneMicOutcome.Started, tap(PhoneMicRequest.Start))
            assertEquals(listOf("start"), controls.calls)
            assertEquals(PhoneMicStatus.Recording, controls.status.value)
        }

    @Test
    fun `toggle stops while recording, and while paused`() =
        runTest {
            controls.status.value = PhoneMicStatus.Recording
            assertEquals(PhoneMicOutcome.Stopped, tap(PhoneMicRequest.Toggle))
            controls.status.value = PhoneMicStatus.Paused
            assertEquals(PhoneMicOutcome.Stopped, tap(PhoneMicRequest.Toggle))
            assertEquals(listOf("stop", "stop"), controls.calls)
            assertEquals(0, serverAsked)
        }

    @Test
    fun `toggle starts when off`() =
        runTest {
            assertEquals(PhoneMicOutcome.Started, tap(PhoneMicRequest.Toggle))
            assertEquals(listOf("start"), controls.calls)
        }

    @Test
    fun `stop needs no permission and never starts`() =
        runTest {
            permissions = false
            server = false
            assertEquals(PhoneMicOutcome.Unchanged, tap(PhoneMicRequest.Stop))
            controls.status.value = PhoneMicStatus.Recording
            assertEquals(PhoneMicOutcome.Stopped, tap(PhoneMicRequest.Stop))
            assertEquals(listOf("stop"), controls.calls)
        }

    @Test
    fun `start while already on changes nothing`() =
        runTest {
            controls.status.value = PhoneMicStatus.Paused
            assertEquals(PhoneMicOutcome.Unchanged, tap(PhoneMicRequest.Start))
            assertEquals(emptyList<String>(), controls.calls)
        }

    @Test
    fun `a missing permission opens Device without starting or asking the server`() =
        runTest {
            permissions = false
            assertEquals(PhoneMicOutcome.OpenDevice(PhoneMicBlocker.Permissions), tap(PhoneMicRequest.Start))
            assertEquals(emptyList<String>(), controls.calls)
            assertEquals(0, serverAsked)
        }

    @Test
    fun `a server without phone-mic opens Device`() =
        runTest {
            server = false
            assertEquals(PhoneMicOutcome.OpenDevice(PhoneMicBlocker.Server), tap(PhoneMicRequest.Toggle))
            assertEquals(emptyList<String>(), controls.calls)
        }

    @Test
    fun `no encoder opens Device`() =
        runTest {
            controls.encoder = false
            assertEquals(PhoneMicOutcome.OpenDevice(PhoneMicBlocker.NoEncoder), tap(PhoneMicRequest.Start))
            assertEquals(emptyList<String>(), controls.calls)
        }

    @Test
    fun `a service that fails at once opens Device`() =
        runTest {
            controls.startsAs = PhoneMicStatus.Failed("The phone microphone could not start.")
            assertEquals(PhoneMicOutcome.OpenDevice(PhoneMicBlocker.Failed), tap(PhoneMicRequest.Start))
        }

    @Test
    fun `a service slow to answer still counts as started`() =
        runTest {
            controls.startsAs = PhoneMicStatus.Off
            assertEquals(PhoneMicOutcome.Started, tap(PhoneMicRequest.Start))
            assertEquals(listOf("start"), controls.calls)
        }
}
