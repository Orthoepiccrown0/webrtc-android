# Call commands and observable state

[Wiki home](Home.md) · [All methods](Methods.md) · [Client setup](Client.md) · [Compose UI](UI.md)

## Call commands

These `DirectStreamClient` methods suspend and return `CallResult`. Capture the ID from the state that produced the control, before launching the coroutine. A retained `latestAttempt` can describe an ended call.

| Method | Purpose |
| --- | --- |
| `startCall(code: String, mode: CallMode, microphone: Boolean = false)` | Request an audio or video call to another device. Requires active calling and a visible, unlocked host with required permissions. Wait for peer approval. |
| `accept(callId: String, microphone: Boolean = false)` | Approve the displayed incoming request after permission and unlock checks. Observe negotiation until connected. |
| `decline(callId: String)` | Reject the incoming request. |
| `cancel(callId: String)` | Withdraw the outgoing request. If approval raced cancellation, the SDK tries to close the approved room. If confirmation fails, it retains work for reconciliation. Show the failure. |
| `hangup(callId: String)` | End the current media session and release its resources. |
| `dismissOutcome()` | Clear retained feedback when the session is idle or failed. |

**Which button belongs on screen?** Show Accept and Decline for `IncomingRequest`, Cancel for `RequestingConnection` or `AwaitingApproval`, and End for `Negotiating`, `Connected` or `Reconnecting`. In `Idle` and `Failed` the control ID is null. A successful command acknowledges the operation. Only `Connected` indicates established media.

```kotlin
// In a Compose screen with a lifecycle-aware state collector.
val state by calls.callState.collectAsStateWithLifecycle()
val scope = rememberCoroutineScope()
val displayedId = state.callId
if (displayedId != null && state.session is StreamSessionState.Connected) {
    IconButton(onClick = {
        scope.launch {
            val result = calls.hangup(displayedId)
            if (result is CallResult.Failure) onFailure(result.error)
        }
    }) {
        Icon(endCallIcon, contentDescription = stringResource(R.string.end_call))
    }
}
```

The host supplies `onFailure`, the icon and the localized label. Use a longer-lived host scope for operations that must continue after navigation.

## Media controls

These methods also suspend and return `CallResult`. Pass the current displayed ID to each live control.

| Method | Purpose |
| --- | --- |
| `setMuted(callId: String, muted: Boolean)` | Mute or unmute the local microphone. Check `media.microphoneAvailable`, `systemMuted` and `interrupted` before offering unmute. |
| `refreshAudioOutputs(callId: String)` | Refresh the audio routes when opening the output chooser. |
| `selectAudioOutput(callId: String, output: Int)` | Select an `AudioOutput.id` from the latest `media.value.outputs`. Observe `output` for the active route. |
| `flipCamera(callId: String)` | Switch cameras during video. Audio calls reject this operation. |
| `setNextCallCodecs(preferences: CallCodecPreferences)` | Validate and stage defaults for the next outgoing or accepted call. Leaves the current session unchanged. |
| `switchCodecs(callId: String, preferences: CallCodecPreferences)` | Request negotiation during an established call. Observe `codecs` for completion, rejection or rollback. |

`microphone = false` means receive-only audio. Passing true requires actual recording permission. For camera visibility and lifecycle inputs see [custom UI](UI.md#lifecycle-inputs). For policy selection see [codecs](../CODECS.md).

## State and results

Collect state with `collectAsStateWithLifecycle()` in Compose. These properties are on `DirectStreamClient`.

| Property | Use it to render |
| --- | --- |
| `setup` | Provider validation, initialization, push and relay readiness, and pending remote cleanup. |
| `registration` | Registration phase, assigned device and registration failure. |
| `callState` | Session, mode, actionable ID, peer label and code, latest attempt and failure. |
| `media` | Microphone state, local and remote video pauses, interruption and audio routes. |
| `codecs` | Device capabilities, next-call policies, active selection and switch phase. |
| `diagnostics` | Inbound and outbound audio/video metrics, transport, round-trip time and ICE state. Unavailable samples can be null. |
| `state` | Combined `CallSnapshot` for custom screens that also need busy, online, error and terminal outcome fields. |
| `events` | Transient `SharedFlow` of session, codec, failure and outcome changes. Collect current state again after recreation. |
| `video` | The [renderer](UI.md#native-view-ownership) and its availability flows. |

For `CallResult.Failure`, display `error.message` and branch on `error.kind`. For `PERMISSION` inspect `requiredPermissions` and `requiresVisibleUnlockedUi`. For `EXPIRED` drop the old action and refresh the UI. For `BUSY` let the current operation finish. Inspect `codecReason` for `CODEC` failures. Avoid automatically repeating a command with a replacement call's ID.

`execute(command: CallCommand)` is restricted to the SDK library group. It dispatches internal commands. Application code should use the named methods above so controls stay bound to the displayed call.
