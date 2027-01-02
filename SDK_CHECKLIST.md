# DirectStream Android SDK improvement checklist

Initial review of production source at `97dee75` (SDK 1.2.0). The numbers in parentheses refer to [the earlier audit](SDK_AUDIT.md). Each checkbox describes a completion criterion. Items marked **risk** depend on timing, host behavior or release inputs. This review does not establish how often they occur.

## P0 · Protect camera privacy and call ownership

- [x] **Stop off-screen capture during negotiation** (1). When the user returns to the host app, stop the camera even before WebRTC connects. Recheck session ownership, screen visibility, unlock state and permissions immediately before [starting or resuming capture](sdk/src/main/java/com/epiccrown/directstream/internal/media/WebRtcClient.kt#L1004). Preserve connected audio. [Visibility handling](sdk/src/main/java/com/epiccrown/directstream/internal/session/StreamController.kt#L664)
- [x] **Bind controls to the live call** (2). Reviewing an expired notification for A must leave B's controls working. Keep historical attempts separate and validate the expected ID inside the controller operation that changes the session. [Client guard](sdk/src/main/java/com/epiccrown/directstream/DirectStreamClient.kt#L395) · [Compose controls](sdk-ui/src/main/java/com/epiccrown/directstream/ui/DirectStreamUi.kt#L79)
- [x] **Keep unresolved cancellations pending** (3). If approval races cancellation and the status lookup fails, retain the request for reconciliation. End any approved room before reporting success and propagate coroutine cancellation. [Cancellation handler](sdk/src/main/java/com/epiccrown/directstream/internal/session/StreamController.kt#L611)
- [x] **Reject busy calls before changing media settings** (4). Admit the request and apply its settings together. A rejected second call must leave the first call's mode and microphone preference intact. [Request dispatch](sdk/src/main/java/com/epiccrown/directstream/DirectStreamClient.kt#L789)

## P1 · Isolate accounts and sessions

- [ ] **Order logout and reactivation** (5, **risk**). Prevent an older logout from revoking a newer registration or overwriting its readiness state. [Deactivation](sdk/src/main/java/com/epiccrown/directstream/DirectStreamClient.kt#L329)
- [ ] **Clear previous account details on logout** (6). Reset peer identity, attempts, outcomes and errors. Restore foreground eligibility when the same visible activity activates again without a lifecycle transition. [Registration reset](sdk/src/main/java/com/epiccrown/directstream/internal/session/StreamController.kt#L1692)
- [ ] **Unify push-token updates** (7). Route both public methods through one ordered write path. Persist the latest desired token, scope acknowledgment to the registration and reset readiness on logout. [Update](sdk/src/main/java/com/epiccrown/directstream/DirectStreamClient.kt#L474) · [Refresh](sdk/src/main/java/com/epiccrown/directstream/DirectStreamClient.kt#L891)
- [ ] **Protect replacement calls during teardown** (8, **risk**). Block new admission until local resources are detached. Late cleanup must only clear the old room's jobs, persisted ID and state. [Session teardown](sdk/src/main/java/com/epiccrown/directstream/internal/session/StreamController.kt#L1654)

## P1 · Recover from permission and network failures

- [ ] **Show permission failures where the user answers** (9). Give the incoming screen a localized explanation and retry action. Clear the message when the request ends so it cannot appear later on the home screen. [Host error handling](sdk-ui/src/main/java/com/epiccrown/directstream/ui/DirectStreamHost.kt#L91)
- [ ] **Handle Firebase delivery failures** (11, **risk**). Handle failed sends for ICE candidates, codec events and admission updates. Distinguish a closed collector from overflow and trigger recovery when a required event cannot be delivered. [Signaling](sdk-firebase/src/main/java/com/epiccrown/directstream/firebase/internal/FirebaseSignaling.kt#L123) · [Admission](sdk-firebase/src/main/java/com/epiccrown/directstream/firebase/internal/FirebaseAdmissionEvents.kt#L47)
- [ ] **Preserve queued ICE restarts** (12). Resume pending work after codec success, rejection or timeout. If the cooldown is active, schedule the restart for its end and discard it only when superseded or the session ends. [Codec negotiation](sdk/src/main/java/com/epiccrown/directstream/internal/session/CodecNegotiator.kt#L217)

## P2 · Improve Compose integration and releases

- [ ] **Rebind video when the feed changes** (10). Switching between local and remote video in the same Compose slot must detach the old sink and render the requested feed. Include client identity in view ownership. [DirectStreamVideo](sdk-ui/src/main/java/com/epiccrown/directstream/ui/DirectStreamUi.kt#L53)
- [ ] **Keep a hidden call hidden across rotation** (**risk**). Preserve the user's return-to-app choice for the same call. Ensure the initial attempt emission after recreation cannot reopen it. A genuinely new call should still appear. [Local state](sdk-ui/src/main/java/com/epiccrown/directstream/ui/DirectStreamHost.kt#L60) · [Attempt effect](sdk-ui/src/main/java/com/epiccrown/directstream/ui/DirectStreamHost.kt#L198)
- [ ] **Localize client errors shown by the host**. Replace hard-coded English failures with resource-backed messages while preserving the public failure categories. Cover inactive calling, stale calls and registration errors. [Client failures](sdk/src/main/java/com/epiccrown/directstream/DirectStreamClient.kt#L390) · [Host display path](sdk-ui/src/main/java/com/epiccrown/directstream/ui/DirectStreamHost.kt#L76)
- [ ] **Publish matching installation examples** (13, **risk**). Generate the documentation archive from the release version before publication, including when the tag overrides the checkout version. [Archive task](build.gradle.kts#L322) · [Release workflow](.github/workflows/release-sdk.yml#L58)
- [ ] **Cover Kotlin source compatibility** (14, **risk**). Include public parameter names and newly introduced top-level declarations in API review alongside existing JVM signatures. [API baseline script](scripts/sdk_api.py#L36)
