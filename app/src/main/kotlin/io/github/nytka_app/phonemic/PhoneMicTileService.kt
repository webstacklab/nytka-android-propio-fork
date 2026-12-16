package io.github.nytka_app.phonemic

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import io.github.nytka_app.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * The "Nytka" quick settings tile: active while Phone microphone records or is paused, inactive otherwise. A tap
 * stops it at once; starting goes through [PhoneMicShortcutActivity], since Android starts a microphone service only
 * from the foreground. It never starts by itself: only a tap does (CLAUDE.md, invariant 7).
 */
class PhoneMicTileService : TileService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var following: Job? = null

    override fun onTileAdded() {
        show(PhoneMicState.status.value)
    }

    override fun onStartListening() {
        following?.cancel()
        following = scope.launch { PhoneMicState.status.collect { show(it) } }
    }

    override fun onStopListening() {
        following?.cancel()
        following = null
    }

    override fun onClick() {
        if (PhoneMicShortcut.isOn(PhoneMicState.status.value)) {
            AndroidPhoneMicControls(applicationContext).stop()
            return
        }
        if (isLocked) unlockAndRun(::openShortcut) else openShortcut()
    }

    private fun openShortcut() {
        val intent = PhoneMicShortcutActivity.intent(this, PhoneMicShortcutActivity.ACTION_START)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startActivityAndCollapse(PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE))
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }

    private fun show(status: PhoneMicStatus) {
        val tile = qsTile ?: return
        val words = getString(wordRes(status))
        tile.label = getString(R.string.phone_mic_tile_label)
        tile.subtitle = words
        tile.stateDescription = words
        tile.icon = Icon.createWithResource(this, R.drawable.ic_phone_mic)
        tile.state = if (PhoneMicShortcut.isOn(status)) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.updateTile()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        /** The words the tile and the widget show for [status]. */
        fun wordRes(status: PhoneMicStatus): Int =
            when (status) {
                PhoneMicStatus.Recording -> R.string.capture_phone_recording
                PhoneMicStatus.Paused -> R.string.phone_mic_short_paused
                else -> R.string.phone_mic_short_off
            }

        /** Asks Android to show the tile again; it calls [onStartListening] if the tile is placed. */
        fun refresh(context: Context) {
            runCatching {
                requestListeningState(context, ComponentName(context, PhoneMicTileService::class.java))
            }
        }
    }
}
