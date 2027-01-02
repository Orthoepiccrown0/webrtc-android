# Compose and video

[Wiki home](Home.md) · [All methods](Methods.md) · [Call commands](Calls.md) · [Permissions](Utilities.md#input-and-permissions)

The `com.epiccrown.directstream.ui` package provides seven composables. Choose the host for automatic lifecycle and permission handling. Choose an individual screen if the app already owns that behavior.

## Embed the host

`DirectStreamHost(client, modifier = Modifier, callContent = null, content)` wraps the host app's navigation once in a `ComponentActivity`. Both content slots receive a `DirectStreamCallUi`. The optional `callContent` replaces the built-in call screens while keeping the host's permission, unlock, notification intent and lifecycle handling.

```kotlin
DirectStreamHost(client = calls) { ui ->
    ContactsScreen(
        onAudioCall = { code -> ui.startCall(code, CallMode.Audio) },
        onVideoCall = { code -> ui.startCall(code, CallMode.Video) },
    )
}
```

`ContactsScreen` represents your app's own UI. The host app still handles login and [FCM forwarding](Firebase.md).

| `DirectStreamCallUi` callback | Effect |
| --- | --- |
| `startCall(code, mode)` | Validate the recipient and mode, then run permission and unlock checks before requesting the call. |
| `accept()` | Run the same preflight for the displayed incoming request. |
| `decline()` | Decline the incoming request. |
| `cancel()` | Withdraw the outgoing request. |
| `end()` | Hang up the displayed session. |
| `backToApp()` | Hide the call UI and pause camera capture. This choice survives rotation for the same call. |
| `returnToCall()` | Show the current call again. Camera capture still requires permission and an unlocked, visible screen. |
| `requestIncomingAlerts()` | Request notification permission on API 33 and above. This does not grant full-screen intent access. |

## Individual composables

| Composable | Purpose |
| --- | --- |
| `DirectStreamCallFlow(client, onAccept, onIdle, onBack = null)` | Pick a screen from the session state. Supply idle content and perform unlock and permission checks in `onAccept`. |
| `DirectStreamIncoming(client, onAccept, onDecline)` | Show an incoming caller. Back invokes `onDecline`. |
| `DirectStreamWaiting(client, onCancel)` | Show pending approval. Back invokes `onCancel`. |
| `DirectStreamInCall(client, onBack = null)` | Show the active call, wire media controls and report call screen visibility while mounted. |
| `DirectStreamVideo(client, stream, modifier = Modifier, mirror = false)` | Render `VideoStream.LOCAL` or `REMOTE`. Switching client or stream rebinds the surface. Mirroring changes local presentation only. |
| `DirectStreamSampleTheme(content)` | Apply the optional sample palette. Hosts may use their own Material theme. |

## Lifecycle inputs

For integrations without `DirectStreamHost`, the following synchronous methods belong to `DirectStreamClient`. Avoid duplicate visibility owners when a supplied screen already reports its own visibility.

| Method | When to call |
| --- | --- |
| `setVisible(visible: Boolean)` | Report the host activity entering or leaving the foreground. Treat configuration changes separately from leaving the app. |
| `setCallScreenVisible(visible: Boolean)` | Report the actual call surface independently of the activity. Send false when navigating away, even while negotiating. |
| `configureMicrophone(allowed: Boolean)` | Set the recording permission input for a custom adapter. Pass the intended microphone setting directly to `startCall` and `accept` because those commands supply their own option. |

A hidden call can continue established audio. A process restart never restores live capture. See [navigation behavior](../../README.md#navigation-and-camera-visibility).

## Native view ownership

Use `calls.video`, a `CallVideoRenderer`, when embedding Android views directly. Observe `localAvailable`, `remoteAvailable` and `frontCamera`. Only one sink per stream per client is supported. A second view of a stream can displace the first.

| Method | Responsibility |
| --- | --- |
| `createView(context, stream, mirror): View` | Create and attach a renderer for one stream. |
| `updateView(view, mirror)` | Change mirroring on that view. To change the stream, release and recreate the view. |
| `releaseView(view)` | Detach the sink and release native resources through the renderer that created the view. Remove all surfaces before disposing the client. |
