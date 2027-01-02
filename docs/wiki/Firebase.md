# Firebase and push

[Wiki home](Home.md) · [All methods](Methods.md) · [Service example](../../README.md#5-forward-push-messages-and-token-changes) · [Deployment](../DEPLOYMENT.md)

## Keep the app's existing messaging service

**One host service can handle both app notifications and DirectStream calls.** The DirectStream AARs declare no `FirebaseMessagingService` and no `com.google.firebase.MESSAGING_EVENT` filter. The showcase's `PairingMessagingService` belongs to the demonstration app. Do not copy it into an app that already has an FCM service.

The Firebase provider includes the Firebase Messaging dependency. In a merged manifest you may see Firebase's own `com.google.firebase.messaging.FirebaseMessagingService` with a low-priority filter. That is Firebase's fallback. DirectStream's `CallService` manages an ongoing call and does not receive FCM messages.

| Responsibility | Host app | DirectStream |
| --- | --- | --- |
| Token ownership | Read the current default-app FCM token and receive `onNewToken`. Continue updating your own backend. | Save the forwarded token and register it with the calling backend. The SDK does not rotate or delete the host's FCM token. |
| Message routing | Pass `message.data` to `handlePush` and route `Unrelated` to the existing handler. | Recognize the call envelope and validate the request before showing an alert. |
| Account changes | Control eligibility with `activate` and `deactivate`. Manage your own notification subscriptions. | Revoke the calling registration on logout and clear its token acknowledgment. Keep the installation token for the next activation. |

## Firebase project and sender ID

`FirebaseWorkerConfiguration(projectId, applicationId, apiKey, databaseUrl, senderId, workerUrl)` supplies the Firebase Android app settings and backend endpoints. Construct `FirebaseWorkerProvider(context, configuration)` and pass it as `DirectStreamConfiguration.provider`.

- **FCM uses the host's default Firebase app.** Its project ID and GCM sender ID must match `projectId` and `senderId`. A missing default app or a mismatch fails token registration with a configuration failure. This provider does not route tokens across different Firebase projects.
- **Authentication and Realtime Database use a named app** called `directstream-<projectId>`. The provider signs in anonymously there. It leaves the host's default Firebase Auth session alone.
- `FirebaseWorkerProvider.validate(): ConfigurationCheck` checks required values and HTTPS endpoint syntax locally. The default Firebase app comparison happens during `registerToken`. A valid local configuration alone cannot confirm push delivery.

## Token forwarding

1. Initialize the client in `Application.onCreate()` before a cold-start callback can arrive.
2. At startup or login, retrieve the current token and forward it. A token issued before integration may already exist.
3. In the existing `onNewToken(token)`, keep the host's upload and forward the same token to DirectStream. Handle each destination's failures independently.
4. Use a bounded callback and arrange durable retries in the host for timeouts or failed uploads. See the [complete service and manifest example](../../README.md#5-forward-push-messages-and-token-changes).

```kotlin
// In a host-owned coroutine at startup or login.
val token = FirebaseMessaging.getInstance().token.await()
when (val result = calls.updatePushToken(token)) {
    PushTokenResult.Registered -> Unit
    PushTokenResult.Queued -> Unit // Saved locally. Observe calls.setup for readiness.
    is PushTokenResult.Failure -> scheduleTokenRetry(result.failure)
}
```

`scheduleTokenRetry` represents host logic. Handle token retrieval failures too. Avoid logging tokens and payloads.

| Suspending client method | Purpose |
| --- | --- |
| `updatePushToken(token: String): PushTokenResult` | Preferred API. Accepts an installation token before activation. Returns `Queued` while registration is pending, `Registered` after acknowledgment or `Failure` with a typed reason. |
| `refreshPushToken(token: String): CallResult` | Compatibility API for active calling. Uses the same token update path. A queued update is reported as a failure because registration has yet to complete. |
| `handlePush(data: Map<String, String>): PushHandlingResult` | Classify a message and validate an incoming call. Forward the data map without modifying it. This never approves a request or starts capture. |
| `validateIncoming(requestId: String): PairingRequest?` | Perform an authenticated lookup without changing UI or history. Null means no eligible pending request. Lookup failures and timeouts can throw. |
| `reviewIncoming(requestId: String): CallResult` | Revalidate a notification tap and present an eligible incoming request for review. The user must still accept. |

`returnIntent(): Intent` is synchronous. It targets the configured return activity or the app's launch activity. Configure `returnActivity` if your package has no launch intent.

## Routing incoming messages

The default provider recognizes both `type = directstream.incoming` and `protocolVersion = 1` together. Reserve that combination for calls. A recognized message still needs a valid `requestId`. An expired `expiresAt` can be rejected locally. A custom [PushProvider](Providers.md#push-and-relay) may use a different envelope.

| `PushHandlingResult` | Host action |
| --- | --- |
| `Unrelated` | Run the app's existing message handler, including when calling is inactive. |
| `Handled` | DirectStream handled the call alert. Avoid a duplicate notification. |
| `Stale` | No new alert was shown. The request may be invalid, expired or already handled, or presentation may be blocked. |
| `Inactive` | Calling is disabled locally. Do not show the call. |
| `RetryableFailure` | Inspect `failure` and schedule a bounded retry for transient failures. Revalidate before presentation. |

If calls fail while ordinary pushes work, check `calls.setup.value.push`, the project and sender IDs, notification permissions and channel settings. If ordinary messages disappear, check the `Unrelated` branch and look for multiple app-defined messaging services in the merged manifest.

## What the runtime handles

These Android helpers are visible in source but outside the reviewed application API. Use the client methods above and [DirectStreamHost](UI.md#embed-the-host) for app integrations.

| Runtime method | Purpose |
| --- | --- |
| `IncomingCalls.install(context, options)` | Store the incoming alert label and icon, reset presentation tracking and create the notification channel. Client initialization calls it. |
| `IncomingCalls.handlePush(context, data)` | Validate a request and attempt presentation. The client adds envelope classification and typed results. |
| `IncomingCallNotifications.valid(request, now)` | Check role, pending status, local expiry and identifier format. This local check cannot establish server authorization. |
| `IncomingCallNotifications.createChannel(context)` | Create the Android incoming call notification channel. |
| `IncomingCallNotifications.fullScreenAllowed(context)` | Check the manifest declaration and applicable system permission for full-screen alerts. |
| `IncomingCallNotifications.build(context, request, name, fullScreen)` | Construct the notification for a validated incoming request. |
| `IncomingCallNotifications.show(context, request, name)` | Attempt to post the notification when settings permit it. |
| `IncomingCallNotifications.cancel(context, requestId)` | Dismiss a matching notification. Omitting the ID clears the current alert. |
| `IncomingCallPresentation.unlock(completed)` | Request keyguard dismissal and report whether the UI may continue. |
