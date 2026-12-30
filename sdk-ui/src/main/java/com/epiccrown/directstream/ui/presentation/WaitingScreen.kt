package com.epiccrown.directstream.ui.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.epiccrown.directstream.api.CallSnapshot
import com.epiccrown.directstream.api.StreamSessionState
import com.epiccrown.directstream.ui.R

@Composable
fun WaitingScreen(state: CallSnapshot, onCancel: () -> Unit = {}, onBack: () -> Unit = {}) {
    Page(
        title = stringResource(R.string.ds_ui_calling),
        onBack = onBack,
        bottomBar = {
            Box(
                Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Button(
                    onClick = onCancel,
                    modifier = Modifier.widthIn(max = 400.dp).fillMaxWidth().heightIn(min = 56.dp),
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                        ),
                ) {
                    Text(stringResource(R.string.ds_ui_cancel_request))
                }
            }
        },
    ) {
        val request = (state.session as? StreamSessionState.AwaitingApproval)?.request
        if (request != null) {
            IncomingCallerCard(state, request)
            RequestCard(
                stringResource(R.string.ds_ui_waiting_for_the_other_device_to_accept),
                request,
            )
            Text(
                stringResource(
                    if (state.mode == com.epiccrown.directstream.api.CallMode.Audio)
                        R.string.ds_ui_compare_audio_value
                    else R.string.ds_ui_compare_this_verification_value_camera_and_audio_start,
                ),
            )
        } else LinearProgressIndicator(Modifier.fillMaxWidth())
    }
}

@ScreenPreviews
@Composable
internal fun WaitingPreview() = PreviewTheme { WaitingScreen(CallPreviewData.waiting) }

@ScreenPreviews
@Composable
internal fun WaitingAudioPreview() = PreviewTheme {
    WaitingScreen(
        CallPreviewData.waiting.copy(mode = com.epiccrown.directstream.api.CallMode.Audio),
    )
}
