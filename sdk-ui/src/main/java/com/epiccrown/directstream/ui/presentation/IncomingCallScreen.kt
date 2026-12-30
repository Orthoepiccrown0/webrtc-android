package com.epiccrown.directstream.ui.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.epiccrown.directstream.api.CallSnapshot
import com.epiccrown.directstream.api.PairingRequest
import com.epiccrown.directstream.api.StreamSessionState
import com.epiccrown.directstream.ui.R

@Composable
fun IncomingCallScreen(
    state: CallSnapshot,
    message: String? = null,
    canAccept: Boolean = !state.busy,
    onAccept: () -> Unit = {},
    onDecline: () -> Unit = {},
    onBack: () -> Unit = {},
) {
    val request = (state.session as? StreamSessionState.IncomingRequest)?.request
    Page(
        stringResource(
            if (state.mode == com.epiccrown.directstream.api.CallMode.Audio)
                R.string.ds_ui_incoming_audio_call
            else R.string.ds_ui_incoming_video_call,
        ),
        onBack,
        bottomBar = {
            if (request != null)
                IncomingCallActions(
                    canAccept,
                    !state.busy,
                    message ?: state.error,
                    onAccept,
                    onDecline,
                )
        },
    ) {
        if (request != null) {
            IncomingCallerCard(state, request)
            RequestCard(stringResource(R.string.ds_ui_compare_with_the_caller), request)
            Text(
                stringResource(R.string.ds_ui_only_accept_if_you_expected_this_call_a),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        }
    }
}

@Composable
internal fun IncomingCallerCard(state: CallSnapshot, request: PairingRequest) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CallEmblem(audio = state.mode == com.epiccrown.directstream.api.CallMode.Audio)
        PeerName(state, request)
    }
}

@Composable
internal fun IncomingCallActions(
    canAccept: Boolean = true,
    canDecline: Boolean = true,
    message: String? = null,
    onAccept: () -> Unit = {},
    onDecline: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.surfaceContainerLow) {
        Column(
            Modifier.fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom,
                    ),
                )
                .wrapContentWidth()
                .widthIn(max = 540.dp)
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            message?.let {
                Text(it, color = colors.error, style = MaterialTheme.typography.bodyMedium)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(
                    onClick = onDecline,
                    enabled = canDecline,
                    modifier = Modifier.weight(1f).heightIn(min = 64.dp),
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = colors.errorContainer,
                            contentColor = colors.onErrorContainer,
                        ),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Close, contentDescription = null)
                        Text(stringResource(R.string.ds_ui_decline))
                    }
                }
                Button(
                    onClick = onAccept,
                    enabled = canAccept,
                    modifier = Modifier.weight(1f).heightIn(min = 64.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Phone, contentDescription = null)
                        Text(stringResource(R.string.ds_ui_accept))
                    }
                }
            }
        }
    }
}

@ScreenPreviews
@Composable
internal fun IncomingCallPreview() = PreviewTheme { IncomingCallScreen(CallPreviewData.incoming) }

@ComponentPreviews
@Composable
internal fun IncomingCallerCardPreview() = PreviewComponent {
    IncomingCallerCard(CallPreviewData.home, CallPreviewData.request)
}

@ComponentPreviews
@Composable
internal fun IncomingCallActionsPreview() = PreviewComponent { IncomingCallActions() }

@ScreenPreviews
@Composable
internal fun IncomingAudioCallPreview() = PreviewTheme {
    IncomingCallScreen(
        CallPreviewData.incoming.copy(mode = com.epiccrown.directstream.api.CallMode.Audio),
    )
}

@ScreenPreviews
@Composable
internal fun NamedIncomingPreview() = PreviewTheme {
    IncomingCallScreen(CallPreviewData.incoming.copy(peerDisplayName = "River Otter"))
}

@androidx.compose.ui.tooling.preview.Preview(
    name = "Named incoming large text",
    fontScale = 1.8f,
    widthDp = 320,
    heightDp = 720,
)
@Composable
internal fun NamedIncomingLargeTextPreview() = PreviewTheme {
    IncomingCallScreen(CallPreviewData.incoming.copy(peerDisplayName = "River Otter"))
}
