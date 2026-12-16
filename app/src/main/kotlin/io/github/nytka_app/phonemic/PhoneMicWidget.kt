package io.github.nytka_app.phonemic

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import io.github.nytka_app.MainActivity
import io.github.nytka_app.R

/**
 * A small home-screen widget for Phone microphone alone, apart from the pendant's
 * [io.github.nytka_app.capture.CaptureWidget]: its state and one Record or Stop button. The button goes through
 * [PhoneMicShortcutActivity], which starts the service from the foreground or opens the Device screen when something
 * is missing. Tapping elsewhere opens Device.
 */
class PhoneMicWidget : GlanceAppWidget() {
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        provideContent {
            val status by PhoneMicState.status.collectAsState()
            GlanceTheme { PhoneMicWidgetContent(status) }
        }
    }
}

/** Refreshed whenever [PhoneMicState] changes ([io.github.nytka_app.NytkaApp]): from the app, notification or tile. */
class PhoneMicWidgetProvider : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PhoneMicWidget()

    companion object {
        suspend fun refresh(context: Context) = PhoneMicWidget().updateAll(context)
    }
}

/** Capture's colour, as on the pendant widget: green only while the microphone records. */
private val CaptureGreen = ColorProvider(day = Color(0xFF2C6A3B), night = Color(0xFF8ED39C))

@Composable
fun PhoneMicWidgetContent(status: PhoneMicStatus) {
    val context = LocalContext.current
    val on = PhoneMicShortcut.isOn(status)
    val glyph = if (status == PhoneMicStatus.Recording) CaptureGreen else GlanceTheme.colors.onSurfaceVariant
    val tap =
        actionStartActivity(
            PhoneMicShortcutActivity.intent(
                context,
                if (on) PhoneMicShortcutActivity.ACTION_STOP else PhoneMicShortcutActivity.ACTION_START,
            ),
        )
    Row(
        GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(GlanceTheme.colors.widgetBackground)
            .cornerRadius(android.R.dimen.system_app_widget_background_radius)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clickable(actionStartActivity(MainActivity.openDevice(context))),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            ImageProvider(R.drawable.ic_phone_mic),
            contentDescription = null,
            modifier = GlanceModifier.size(20.dp),
            colorFilter = ColorFilter.tint(glyph),
        )
        Spacer(GlanceModifier.width(6.dp))
        Text(
            context.getString(PhoneMicTileService.wordRes(status)),
            style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold),
            maxLines = 2,
            modifier = GlanceModifier.defaultWeight(),
        )
        Spacer(GlanceModifier.width(6.dp))
        Button(
            text = context.getString(if (on) R.string.phone_mic_stop else R.string.phone_mic_record),
            onClick = tap,
        )
    }
}
