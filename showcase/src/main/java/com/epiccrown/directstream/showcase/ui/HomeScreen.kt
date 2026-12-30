package com.epiccrown.directstream.showcase.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.epiccrown.directstream.api.CallDirection
import com.epiccrown.directstream.api.CallOutcome
import com.epiccrown.directstream.api.Device
import com.epiccrown.directstream.api.DeviceCode
import com.epiccrown.directstream.api.StreamSessionState
import com.epiccrown.directstream.showcase.BuildConfig
import com.epiccrown.directstream.showcase.R
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
internal fun HomeScreen(
    state: ShowcaseState,
    message: String?,
    notificationsAllowed: Boolean = true,
    highPriorityIncomingChannel: Boolean = true,
    fullScreenAllowed: Boolean = true,
    onCall: () -> Unit = {},
    onRecentCall: (RecentDevice) -> Unit = {},
    onUpdate: (RecentDevice) -> Unit = {},
    onRemove: (String) -> Unit = {},
    onCopy: (String) -> Unit = {},
    onShare: (String) -> Unit = {},
    onRefresh: () -> Unit = {},
    onSettings: () -> Unit = {},
    onCallAlerts: () -> Unit = onSettings,
    onGallery: () -> Unit = {},
    onReturn: () -> Unit = {},
    onEnd: () -> Unit = {},
    onRetry: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val canCall = state.ready && state.online && !state.busy && !state.hasActiveCall
    Scaffold(
        containerColor = colors.background,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        LazyColumn(
            modifier =
                Modifier.fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .wrapContentWidth()
                    .widthIn(max = 640.dp)
                    .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    BrandHeader(state, onSettings, onGallery, notificationsAllowed)
                    if (state.hasActiveCall) OngoingCallCard(onReturn, onEnd)
                    if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                    state.error?.let { Text(it, color = colors.error) }
                    state.outcome?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
                    message?.let { Text(it, color = colors.error) }
                    state.device?.let {
                        DeviceCodeCard(
                            it,
                            state.busy,
                            onCopy,
                            onShare,
                            onRefresh,
                            canRegenerate = state.ready && state.online,
                        )
                    }
                    if (!state.hasActiveCall) {
                        Button(
                            onClick = if (state.ready) onCall else onRetry,
                            enabled = if (state.ready) canCall else !state.busy,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                        ) {
                            Icon(
                                if (state.ready) Icons.Default.Phone else Icons.Default.Refresh,
                                null,
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                stringResource(
                                    if (state.ready) R.string.ds_ui_call_a_device
                                    else R.string.ds_ui_retry_setup,
                                ),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                    if (
                        !notificationsAllowed || !highPriorityIncomingChannel || !fullScreenAllowed
                    ) {
                        AlertSettingsCard(
                            title =
                                if (!notificationsAllowed) R.string.ds_ui_alerts_off
                                else R.string.ds_ui_incoming_alert_setup,
                            explanation =
                                when {
                                    !notificationsAllowed ->
                                        R.string.ds_ui_enable_notifications_for_background_alerts
                                    !highPriorityIncomingChannel ->
                                        R.string.ds_ui_incoming_channel_silent
                                    else -> R.string.ds_ui_enable_full_screen_for_wake
                                },
                            onSettings =
                                if (!notificationsAllowed || !highPriorityIncomingChannel)
                                    onCallAlerts
                                else onSettings,
                        )
                    }
                }
            }
            item {
                Text(
                    stringResource(R.string.ds_ui_recent_calls),
                    modifier = Modifier.padding(top = 24.dp, bottom = 8.dp).semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                )
            }
            if (state.recents.isEmpty()) item { EmptyRecents() }
            items(state.recents, key = { it.id }) { row ->
                RecentDeviceRow(row, canCall, onRecentCall, onUpdate, onRemove)
            }
        }
    }
}

private val ShowcaseState.hasActiveCall: Boolean
    get() =
        session is StreamSessionState.Connected ||
            session is StreamSessionState.Negotiating ||
            session is StreamSessionState.Reconnecting

@Composable
internal fun BrandHeader(
    state: ShowcaseState,
    onSettings: () -> Unit = {},
    onGallery: () -> Unit = {},
    notificationsAllowed: Boolean = true,
) {
    Column {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(painterResource(R.drawable.ds_brand), null, Modifier.size(42.dp))
            Text(
                stringResource(R.string.ds_ui_direct_stream),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineSmall,
                letterSpacing = (-0.6).sp,
            )
            FilledTonalIconButton(onClick = onSettings) {
                Icon(Icons.Outlined.Settings, stringResource(R.string.ds_ui_settings))
            }
        }
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            ReadinessCard(state, notificationsAllowed)
            TextButton(onClick = onGallery) {
                Icon(Icons.Outlined.PlayArrow, null, Modifier.size(20.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.ds_ui_screen_gallery))
            }
        }
    }
}

@Composable
internal fun ReadinessCard(state: ShowcaseState, notificationsAllowed: Boolean = true) {
    val status =
        when {
            state.session == StreamSessionState.Reconnecting -> R.string.ds_ui_reconnecting
            state.hasActiveCall -> R.string.ds_ui_call_in_progress
            !state.online -> R.string.ds_ui_network_unavailable
            state.ready && !notificationsAllowed -> R.string.ds_ui_ready_in_app
            state.ready -> R.string.ds_ui_ready_to_receive_requests
            !state.busy && state.error != null -> R.string.ds_ui_setup_incomplete
            else -> R.string.ds_ui_connecting
        }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            if (state.online && state.ready) Icons.Outlined.CheckCircle else Icons.Outlined.Info,
            null,
            Modifier.size(15.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            stringResource(status),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AlertSettingsCard(
    @StringRes title: Int,
    @StringRes explanation: Int,
    onSettings: () -> Unit,
) {
    OutlinedCard(onClick = onSettings, modifier = Modifier.fillMaxWidth()) {
        ListItem(
            leadingContent = { Icon(Icons.Outlined.Notifications, null) },
            supportingContent = { Text(stringResource(explanation)) },
            trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null) },
        ) {
            Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
internal fun OngoingCallCard(onReturn: () -> Unit = {}, onEnd: () -> Unit = {}) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.ds_ui_your_call_continues_with_audio_video_pauses_away))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onReturn) { Text(stringResource(R.string.ds_ui_return_to_call)) }
                OutlinedButton(onClick = onEnd) { Text(stringResource(R.string.ds_ui_end_call)) }
            }
        }
    }
}

@Composable
internal fun DeviceCodeCard(
    device: Device,
    busy: Boolean = false,
    onCopy: (String) -> Unit = {},
    onShare: (String) -> Unit = {},
    onRefresh: () -> Unit = {},
    canRegenerate: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    var showQr by rememberSaveable(device.code) { mutableStateOf(false) }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Column(Modifier.padding(horizontal = 18.dp)) {
            BoxWithConstraints(Modifier.fillMaxWidth().padding(vertical = 18.dp)) {
                val stacked = maxWidth < 280.dp || LocalDensity.current.fontScale > 1.15f
                if (stacked) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        DeviceCodeControls(device)
                        QrThumbnail(device.code, 144.dp) { showQr = true }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DeviceCodeControls(device, Modifier.weight(1f))
                        QrThumbnail(device.code, 108.dp) { showQr = true }
                    }
                }
            }
            HorizontalDivider()
            FlowRow(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = { onCopy(device.code) }) {
                    Icon(painterResource(R.drawable.ic_copy), null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.ds_ui_copy))
                }
                TextButton(onClick = { onShare(device.code) }) {
                    Icon(Icons.Outlined.Share, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.ds_ui_share))
                }
                RegenerateCodeCta(enabled = canRegenerate && !busy, onRegenerate = onRefresh)
            }
        }
    }
    if (showQr) {
        AlertDialog(
            onDismissRequest = { showQr = false },
            title = { Text(stringResource(R.string.ds_ui_scan_to_call)) },
            text = { QrCodeCard(device.code) },
            confirmButton = {
                TextButton(onClick = { showQr = false }) {
                    Text(stringResource(R.string.ds_ui_done))
                }
            },
        )
    }
}

@Composable
private fun QrThumbnail(code: String, size: Dp, onExpand: () -> Unit) {
    val label = stringResource(R.string.ds_ui_expand_qr)
    Surface(
        onClick = onExpand,
        color = Color.White,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.semantics { onClick(label = label, action = null) },
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            PairingQr(code, Modifier.size(size))
            Text(
                stringResource(R.string.ds_ui_enlarge),
                color = Color.DarkGray,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(bottom = 6.dp),
            )
        }
    }
}

@Composable
internal fun DeviceCodeControls(device: Device, modifier: Modifier = Modifier) {
    val code = DeviceCode.format(device.code)
    val codeDescription = stringResource(R.string.ds_ui_device_code_description, code)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            stringResource(R.string.ds_ui_your_device_code),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            code,
            style = MaterialTheme.typography.displaySmall,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.5.sp,
            modifier = Modifier.semantics { contentDescription = codeDescription },
        )
        Text(
            device.participantName?.let { stringResource(R.string.ds_ui_participant_name, it) }
                ?: stringResource(R.string.ds_ui_share_your_code_or_qr_to_receive_a_request),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun RegenerateCodeCta(enabled: Boolean = true, onRegenerate: () -> Unit = {}) {
    IconButton(onClick = onRegenerate, enabled = enabled) {
        Icon(Icons.Default.Refresh, stringResource(R.string.ds_ui_regenerate_code))
    }
}

@Composable
internal fun QrCodeCard(code: String) {
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(color = Color.White, shape = MaterialTheme.shapes.medium) {
            PairingQr(code, Modifier.size(256.dp))
        }
        Text(
            DeviceCode.format(code),
            style = MaterialTheme.typography.titleLarge,
            fontFamily = FontFamily.Monospace,
        )
    }
}

@Composable
private fun EmptyRecents() {
    Surface(
        Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.Phone, null)
            Text(
                stringResource(R.string.ds_ui_recent_devices_names),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun RecentDeviceRow(
    row: RecentDevice,
    canCall: Boolean = true,
    onRecentCall: (RecentDevice) -> Unit = {},
    onUpdate: (RecentDevice) -> Unit = {},
    onRemove: (String) -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val name = recentName(row)
    val locale = LocalConfiguration.current.locales[0]
    val date =
        remember(row.at, locale) {
            DateTimeFormatter.ofLocalizedDateTime(java.time.format.FormatStyle.SHORT)
                .withLocale(locale)
                .withZone(ZoneId.systemDefault())
                .format(Instant.ofEpochMilli(row.at))
        }
    val incoming = row.direction == CallDirection.INCOMING
    val missed = row.outcome == CallOutcome.MISSED || row.outcome == CallOutcome.FAILED
    var menu by remember(row.id) { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = CircleShape,
            color = if (missed) colors.errorContainer else colors.surfaceContainerHighest,
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription =
                    stringResource(
                        if (incoming) R.string.ds_ui_incoming_direction
                        else R.string.ds_ui_outgoing_direction,
                    ),
                modifier = Modifier.padding(10.dp).size(20.dp).rotate(if (incoming) -45f else 135f),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (BuildConfig.DEBUG && row.peerName != null && row.code != null) {
                Text(
                    stringResource(R.string.ds_ui_debug_device_code, DeviceCode.format(row.code)),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Text(
                stringResource(
                    R.string.ds_ui_recent_summary,
                    callOutcomeLabel(row.outcome),
                    date,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = if (missed) colors.error else colors.onSurfaceVariant,
            )
        }
        FilledTonalIconButton(
            onClick = { if (row.code == null) onUpdate(row) else onRecentCall(row) },
            enabled = canCall,
        ) {
            if (row.code == null)
                Icon(Icons.Outlined.Edit, stringResource(R.string.ds_ui_update_code))
            else Icon(Icons.Outlined.Phone, stringResource(R.string.ds_ui_call_person, name))
        }
        Box {
            IconButton(onClick = { menu = true }) {
                Icon(Icons.Default.MoreVert, stringResource(R.string.ds_ui_device_options, name))
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.ds_ui_update_code)) },
                    onClick = {
                        menu = false
                        onUpdate(row)
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.ds_ui_remove)) },
                    onClick = {
                        menu = false
                        onRemove(row.id)
                    },
                )
            }
        }
    }
}

@ScreenPreviews
@Composable
internal fun HomePreview() = PreviewTheme { HomeScreen(ShowcaseData.home, null) }

@ScreenPreviews
@Composable
internal fun EmptyHomePreview() = PreviewTheme {
    HomeScreen(ShowcaseData.home.copy(recents = emptyList()), null)
}

@ScreenPreviews
@Composable
internal fun OfflineHomePreview() = PreviewTheme {
    HomeScreen(ShowcaseData.home.copy(online = false), null, notificationsAllowed = false)
}

@ScreenPreviews
@Composable
internal fun OngoingCallHomePreview() = PreviewTheme { HomeScreen(ShowcaseData.call, null) }

@androidx.compose.ui.tooling.preview.Preview(
    name = "Narrow / large text",
    widthDp = 320,
    heightDp = 850,
    fontScale = 1.5f,
)
@Composable
internal fun NarrowHomePreview() = PreviewTheme { HomeScreen(ShowcaseData.home, null) }

@ComponentPreviews
@Composable
internal fun BrandHeaderPreview() = PreviewComponent { BrandHeader(ShowcaseData.home) }

@ComponentPreviews
@Composable
internal fun ReadinessCardPreview() = PreviewComponent { ReadinessCard(ShowcaseData.home) }

@ComponentPreviews
@Composable
internal fun OngoingCallCardPreview() = PreviewComponent { OngoingCallCard() }

@ComponentPreviews
@Composable
internal fun DeviceCodeCardPreview() = PreviewComponent { DeviceCodeCard(Device("ABC234")) }

@ComponentPreviews
@Composable
internal fun DeviceCodeControlsPreview() = PreviewComponent { DeviceCodeControls(Device("ABC234")) }

@ComponentPreviews
@Composable
internal fun QrCodeCardPreview() = PreviewComponent { QrCodeCard("ABC234") }

@ComponentPreviews
@Composable
internal fun RecentCallsCardPreview() = PreviewComponent {
    Column { ShowcaseData.home.recents.forEach { RecentDeviceRow(it) } }
}

@ComponentPreviews
@Composable
internal fun EmptyRecentCallsCardPreview() = PreviewComponent { EmptyRecents() }

@ComponentPreviews
@Composable
internal fun RecentDeviceRowPreview() = PreviewComponent { RecentDeviceRow(ShowcaseData.recent) }

@ComponentPreviews
@Composable
internal fun FailedRecentDeviceRowPreview() = PreviewComponent {
    RecentDeviceRow(ShowcaseData.recent.copy(outcome = CallOutcome.FAILED))
}

@Composable
private fun callOutcomeLabel(outcome: CallOutcome): String =
    stringResource(
        when (outcome) {
            CallOutcome.INCOMING -> R.string.ds_ui_outcome_incoming
            CallOutcome.CALLING -> R.string.ds_ui_outcome_calling
            CallOutcome.ACCEPTED -> R.string.ds_ui_outcome_accepted
            CallOutcome.CONNECTED -> R.string.ds_ui_outcome_connected
            CallOutcome.COMPLETED -> R.string.ds_ui_outcome_completed
            CallOutcome.DECLINED -> R.string.ds_ui_outcome_declined
            CallOutcome.CANCELLED -> R.string.ds_ui_outcome_cancelled
            CallOutcome.MISSED -> R.string.ds_ui_outcome_missed
            CallOutcome.FAILED -> R.string.ds_ui_outcome_failed
        },
    )

@Composable
internal fun recentName(row: RecentDevice): String =
    row.peerName
        ?: row.code?.let(DeviceCode::format)
        ?: stringResource(R.string.ds_ui_unknown_device)

@ComponentPreviews
@Composable
internal fun RegenerateCodeCtaPreview() = PreviewComponent { RegenerateCodeCta() }

@androidx.compose.ui.tooling.preview.Preview(
    name = "Call alert access missing",
    showBackground = true,
)
@androidx.compose.ui.tooling.preview.Preview(
    name = "Call alert access missing dark",
    showBackground = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
)
@Composable
internal fun CallAlertAccessHomePreview() = PreviewTheme {
    HomeScreen(ShowcaseData.home, null, notificationsAllowed = false, fullScreenAllowed = false)
}
