package com.epiccrown.directstream.showcase.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.epiccrown.directstream.api.CallMode
import com.epiccrown.directstream.showcase.R
import com.epiccrown.directstream.ui.presentation.Page

@Composable
internal fun CallEntryScreen(
    input: String,
    onInputChange: (String) -> Unit = {},
    onSubmit: () -> Unit = {},
    onScan: () -> Unit = {},
    onBack: () -> Unit = {},
    inputError: String? = null,
    error: String? = null,
    permissionMessage: String? = null,
    busy: Boolean = false,
    requestEnabled: Boolean = input.isNotBlank() && inputError == null,
    cardModifier: Modifier = Modifier,
    inputModifier: Modifier = Modifier,
    scannerAvailable: Boolean = true,
    mode: CallMode = CallMode.Video,
    onModeChange: (CallMode) -> Unit = {},
    availableModes: Set<CallMode> = CallMode.entries.toSet(),
) {
    Page(stringResource(R.string.ds_ui_call_a_device), onBack) {
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        permissionMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            CallMode.entries.forEachIndexed { index, choice ->
                SegmentedButton(
                    shape = SegmentedButtonDefaults.itemShape(index, CallMode.entries.size),
                    selected = choice == mode,
                    onClick = { onModeChange(choice) },
                    enabled = !busy && choice in availableModes,
                    label = {
                        Text(
                            stringResource(
                                if (choice == CallMode.Audio) R.string.ds_ui_audio_call
                                else R.string.ds_ui_video_call,
                            ),
                        )
                    },
                )
            }
        }
        if (CallMode.Audio !in availableModes)
            Text(
                stringResource(R.string.ds_ui_existing_service_video_audio),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        DeviceCodeEntryCard(
            input,
            onInputChange,
            onSubmit,
            onScan,
            inputError,
            busy,
            requestEnabled,
            cardModifier,
            inputModifier,
            scannerAvailable,
        )
    }
}

@Composable
internal fun DeviceCodeEntryCard(
    input: String,
    onInputChange: (String) -> Unit = {},
    onSubmit: () -> Unit = {},
    onScan: () -> Unit = {},
    inputError: String? = null,
    busy: Boolean = false,
    requestEnabled: Boolean = input.isNotBlank() && inputError == null,
    modifier: Modifier = Modifier,
    inputModifier: Modifier = Modifier,
    scannerAvailable: Boolean = true,
) {
    OutlinedCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = input,
                onValueChange = onInputChange,
                label = { Text(stringResource(R.string.ds_ui_device_code)) },
                placeholder = { Text(stringResource(R.string.ds_ui_example_code)) },
                singleLine = true,
                isError = inputError != null,
                supportingText = inputError?.let { message -> { Text(message) } },
                keyboardOptions =
                    KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        autoCorrectEnabled = false,
                        keyboardType = KeyboardType.Ascii,
                        imeAction = ImeAction.Done,
                    ),
                keyboardActions =
                    KeyboardActions(onDone = { if (requestEnabled && !busy) onSubmit() }),
                modifier = inputModifier.fillMaxWidth().testTag("device-code-input"),
            )
            Button(
                onClick = onSubmit,
                enabled = requestEnabled && !busy,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            ) {
                Text(stringResource(R.string.ds_ui_request_connection))
            }
            if (scannerAvailable) {
                OutlinedButton(
                    onClick = onScan,
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.ds_ui_scan_qr))
                }
            }
        }
    }
}

@ScreenPreviews
@Composable
internal fun CallEntryPreview() = PreviewTheme { CallEntryScreen("DEF-567") }

@ScreenPreviews
@Composable
internal fun InvalidCallEntryPreview() = PreviewTheme {
    CallEntryScreen(
        "bad",
        inputError =
            stringResource(
                R.string.ds_ui_enter_a_valid_device_code_or_scan_a_direct_stream_pairing_qr,
            ),
    )
}

@ComponentPreviews
@Composable
internal fun DeviceCodeEntryCardPreview() = PreviewComponent { DeviceCodeEntryCard("DEF-567") }
