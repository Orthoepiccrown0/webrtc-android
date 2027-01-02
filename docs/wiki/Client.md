# Client and registration

[Wiki home](Home.md) · [All methods](Methods.md) · [Firebase and push](Firebase.md) · [Calls](Calls.md)

Import `com.epiccrown.directstream.DirectStreamClient` and `DirectStreamConfiguration`. Shared models live in `com.epiccrown.directstream.api`. The top-level constant `DIRECT_STREAM_VERSION` identifies the runtime build.

## Process initialization

| Companion method | Purpose |
| --- | --- |
| `initialize(context, configuration): DirectStreamClient` | Create the process client using the application context. Equivalent configuration returns the same instance. A conflicting configuration throws `IllegalArgumentException`. |
| `current(): DirectStreamClient` | Retrieve the initialized client. Throws `IllegalStateException` if initialization was skipped or the client was disposed. |
| `currentOrNull(): DirectStreamClient?` | Check whether a client exists when calling is optional. Avoid silently discarding a push that should have reached an initialized client. |

`DirectStreamConfiguration` requires a `provider`. See the [complete Application example](../../README.md#2-initialize-once-in-application) for a Firebase setup.

| Option | What to supply |
| --- | --- |
| `appName`, `notificationIcon` | App label and a notification drawable for the calling experience. |
| `returnActivity` | Activity to open from call notifications. Defaults to the package launch intent. |
| `relayProvider`, `forceRelay` | Optional TURN override and relay-only policy. Relay-only calls require working TURN credentials. |
| `codecPreferences` | Starting audio and video policies. See [codec controls](Calls.md#media-controls). |
| `participantName` | Initial display label. Prefer setting this at login when the account is known. |
| `showDebugIdentifiers` | Defaults to false. Enable only when device codes should be shown alongside names. |

## Registration and account changes

These are suspending instance methods. They return `CallResult` unless another return type is shown. `calls` denotes the initialized client.

| Method | When to use it |
| --- | --- |
| `activate()` | Register using the saved or staged label. A previous logout must finish revocation first. |
| `activate(participantName: String?)` | Set the host account's label and activate in one ordered operation. Passing null clears the label. |
| `updateParticipantName(participantName: String?)` | Stage a label while inactive or update the registration for future calls. Existing requests keep their original names. Blank or null clears the label. |
| `ownershipProof(): ValueResult<DeviceOwnershipProof>` | Obtain a short-lived credential for the host backend to verify the installation. Handle `Success.value` or `Failure.failure`. Keep the proof out of logs and UI. |
| `regenerateCode()` | Replace the device code and invalidate pending incoming requests. An approved call continues. Update the host directory using the confirmed replacement code. |
| `deactivate()` | Disable local calling, clear session and account details, then revoke the registration. `CleanupPending` means remote revocation still needs connectivity. Remove the host's own directory association separately. |
| `dispose(): Unit` | Release the process client, provider and media after removing all SDK video views. Deactivate first when logging out. Rotation and routine navigation do not require disposal. |

Read `calls.configuration` for initialization options and `calls.isActivated` for local eligibility. Observe `calls.registration` for actual progress through `Inactive`, `Activating`, `Active` and `CleanupPending`. Use `registration.value.device?.participantName` for the registered label.

```kotlin
suspend fun onLogin(calls: DirectStreamClient, displayName: String?) {
    when (val result = calls.activate(displayName)) {
        CallResult.Success -> Unit // Render the device from registration.
        is CallResult.Failure -> showRegistrationError(result.error)
    }
}
```

`showRegistrationError` is a host callback. Handle [typed failures](Calls.md#state-and-results) and allow a later retry. For the server-side association flow, see [device ownership](../../README.md#associate-a-device-with-your-user-securely).
