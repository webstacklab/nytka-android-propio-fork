package io.github.nytka_app.phonemic

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import io.github.nytka_app.MainActivity
import io.github.nytka_app.R
import io.github.nytka_app.core.api.ApiResult
import io.github.nytka_app.core.api.InfoClient
import io.github.nytka_app.core.api.ServerInfo
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

/**
 * The invisible step between a tap on the Phone microphone widget or tile and [PhoneMicService]. Android 14 and later
 * start a `microphone` foreground service only while the app is in the foreground, so the tap opens this transparent
 * activity, which starts the service while it is on screen ([PhoneMicShortcut]) and closes. When a permission, the
 * encoder or the server's `phone-mic` is missing it opens the Device screen instead, with a short notice.
 */
@AndroidEntryPoint
class PhoneMicShortcutActivity : ComponentActivity() {
    @Inject
    lateinit var controls: PhoneMicControls

    @Inject
    lateinit var info: InfoClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) {
            finish()
            return
        }
        val request =
            when (intent?.action) {
                ACTION_START -> PhoneMicRequest.Start
                ACTION_STOP -> PhoneMicRequest.Stop
                else -> PhoneMicRequest.Toggle
            }
        lifecycleScope.launch {
            val outcome =
                PhoneMicShortcut.run(
                    request,
                    controls,
                    permissionsGranted = ::permissionsGranted,
                    serverTakesPhoneMic = ::serverTakesPhoneMic,
                )
            if (outcome is PhoneMicOutcome.OpenDevice) {
                notice(outcome.why)?.let { Toast.makeText(this@PhoneMicShortcutActivity, it, Toast.LENGTH_LONG).show() }
                startActivity(MainActivity.openDevice(this@PhoneMicShortcutActivity))
            }
            finish()
        }
    }

    private fun permissionsGranted(): Boolean {
        val needed =
            buildList {
                add(Manifest.permission.RECORD_AUDIO)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
            }
        return needed.all { ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED }
    }

    private suspend fun serverTakesPhoneMic(): Boolean {
        val answer = withTimeoutOrNull(SERVER_WAIT_MS) { info.info() }
        return answer is ApiResult.Ok && answer.value.has(ServerInfo.FEATURE_PHONE_MIC)
    }

    private fun notice(why: PhoneMicBlocker): String? =
        when (why) {
            PhoneMicBlocker.NoEncoder -> getString(R.string.phone_mic_no_encoder)
            PhoneMicBlocker.Permissions -> getString(R.string.phone_mic_shortcut_permissions)
            PhoneMicBlocker.Server -> getString(R.string.phone_mic_shortcut_server)
            // The Device screen shows the reason under the switch.
            PhoneMicBlocker.Failed -> null
        }

    companion object {
        const val ACTION_START = "io.github.nytka_app.action.START_PHONE_MIC_SHORTCUT"
        const val ACTION_STOP = "io.github.nytka_app.action.STOP_PHONE_MIC_SHORTCUT"
        private const val SERVER_WAIT_MS = 5_000L

        fun intent(
            context: Context,
            action: String,
        ): Intent =
            Intent(context, PhoneMicShortcutActivity::class.java)
                .setAction(action)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
    }
}
