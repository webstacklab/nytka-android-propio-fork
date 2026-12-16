package io.github.nytka_app.phonemic

import androidx.glance.appwidget.testing.unit.runGlanceAppWidgetUnitTest
import androidx.glance.testing.unit.hasText
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PhoneMicWidgetTest {
    private fun shows(
        status: PhoneMicStatus,
        vararg texts: String,
    ) = runTest {
        runGlanceAppWidgetUnitTest {
            setContext(ApplicationProvider.getApplicationContext())
            provideComposable { PhoneMicWidgetContent(status) }
            texts.forEach { onNode(hasText(it)).assertExists() }
        }
    }

    @Test
    fun `off offers Record`() = shows(PhoneMicStatus.Off, "Phone mic off", "Record")

    @Test
    fun `recording offers Stop`() = shows(PhoneMicStatus.Recording, "Recording from phone", "Stop")

    @Test
    fun `paused by mute still offers Stop`() = shows(PhoneMicStatus.Paused, "Phone mic paused", "Stop")

    @Test
    fun `after a failure it reads off and offers Record`() =
        shows(PhoneMicStatus.Failed("The phone microphone could not start."), "Phone mic off", "Record")
}
