package com.epiccrown.directstream.showcase.ui

import android.Manifest
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.epiccrown.directstream.showcase.R
import com.epiccrown.directstream.ui.presentation.Page

internal const val IncomingChannel = "incoming-calls"

@Composable
internal fun CallAlertsRoute(
    permissions: SamplePermissions,
    onPermissionResult: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var declined by rememberSaveable { mutableStateOf(false) }
    val request =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
            declined = !allowed
            onPermissionResult()
        }
    val canRequest =
        Build.VERSION.SDK_INT >= 33 &&
            !declined &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED

    CallAlertsScreen(
        permissions = permissions,
        canRequest = canRequest,
        onManage = {
            if (Build.VERSION.SDK_INT >= 33 && canRequest) {
                request.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                val manager = context.getSystemService(NotificationManager::class.java)
                val settings =
                    if (
                        permissions.appNotificationsEnabled &&
                            manager.getNotificationChannel(IncomingChannel) != null
                    ) {
                        Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_CHANNEL_ID, IncomingChannel)
                    } else {
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    }
                context.startActivity(
                    settings.putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                )
            }
        },
        onBack = onBack,
    )
}

@Composable
internal fun CallAlertsScreen(
    permissions: SamplePermissions,
    canRequest: Boolean,
    onManage: () -> Unit,
    onBack: () -> Unit,
) {
    Page(stringResource(R.string.ds_ui_call_notifications), onBack) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Outlined.Notifications, null, Modifier.size(36.dp))
                Text(
                    stringResource(
                        when {
                            !permissions.appNotificationsEnabled ->
                                R.string.ds_ui_app_notifications_off
                            !permissions.notifications -> R.string.ds_ui_alerts_off
                            !permissions.highPriorityIncomingChannel -> R.string.ds_ui_alerts_quiet
                            else -> R.string.ds_ui_alerts_on
                        },
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(stringResource(R.string.ds_ui_alerts_optional))
            }
        }
        OutlinedCard(Modifier.fillMaxWidth()) {
            ListItem(
                leadingContent = { Icon(Icons.Outlined.Notifications, null) },
                supportingContent = { Text(stringResource(R.string.ds_ui_background_alerts_body)) },
            ) {
                Text(stringResource(R.string.ds_ui_background_alerts))
            }
            HorizontalDivider()
            ListItem(
                leadingContent = { Icon(Icons.Outlined.Phone, null) },
                supportingContent = { Text(stringResource(R.string.ds_ui_ongoing_controls_body)) },
            ) {
                Text(stringResource(R.string.ds_ui_ongoing_controls))
            }
        }
        if (!permissions.notifications || !permissions.highPriorityIncomingChannel) {
            Text(
                stringResource(
                    when {
                        !permissions.appNotificationsEnabled && !canRequest ->
                            R.string.ds_ui_restore_notifications
                        !permissions.appNotificationsEnabled -> R.string.ds_ui_no_auto_answer
                        !permissions.notifications -> R.string.ds_ui_restore_incoming_channel
                        else -> R.string.ds_ui_incoming_channel_silent
                    },
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Button(onClick = onManage, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Text(
                stringResource(
                    if (canRequest) R.string.ds_ui_enable_notifications
                    else R.string.ds_ui_open_notification_settings,
                ),
            )
        }
        TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text(
                stringResource(
                    if (permissions.notifications) R.string.ds_ui_done
                    else R.string.ds_ui_continue_without_alerts,
                ),
            )
        }
    }
}
