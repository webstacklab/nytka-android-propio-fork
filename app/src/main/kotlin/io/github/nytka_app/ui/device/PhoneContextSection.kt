package io.github.nytka_app.ui.device

import android.Manifest
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.nytka_app.R
import io.github.nytka_app.capture.TransitionWatcher
import io.github.nytka_app.ui.ErrorLine
import io.github.nytka_app.ui.PermissionAnswer
import io.github.nytka_app.ui.SettingsBlock
import io.github.nytka_app.ui.SettingsToggleRow
import io.github.nytka_app.ui.rememberPermissionRequest

/**
 * The Device tab's switches for phone context: times of speaker playback, calls, the screen and headphones, never
 * what played. Activity context is optional in the Play build.
 */
@Composable
internal fun PhoneContextSection(
    state: DeviceUiState,
    onSwitch: (Boolean) -> Unit,
    onActivity: (Boolean) -> Unit,
    onActivityPermission: (PermissionAnswer) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val requestActivity =
        rememberPermissionRequest(listOf(Manifest.permission.ACTIVITY_RECOGNITION), onAnswer = onActivityPermission)
    SettingsBlock(stringResource(R.string.phone_context_title)) {
        SettingsToggleRow(
            stringResource(R.string.phone_context_label),
            checked = state.phoneContext,
            onCheckedChange = onSwitch,
            supporting = stringResource(R.string.phone_context_explanation),
        )
        if (!state.phoneContext) return@SettingsBlock
        if (TransitionWatcher.AVAILABLE) {
            SettingsToggleRow(
                stringResource(R.string.activity_context_label),
                checked = state.activityContext,
                onCheckedChange = { on -> if (on) requestActivity() else onActivity(false) },
                supporting = stringResource(R.string.activity_context_explanation),
            )
            when (state.activityPermission) {
                PermissionAnswer.Denied -> ErrorLine(stringResource(R.string.activity_context_denied))

                PermissionAnswer.Blocked -> {
                    ErrorLine(stringResource(R.string.activity_context_blocked))
                    OutlinedButton(onClick = onOpenSettings) { Text(stringResource(R.string.open_settings)) }
                }

                else -> Unit
            }
        }
    }
}
