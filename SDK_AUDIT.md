# DirectStream Android SDK audit

**Reviewed revision** `7901a3b` on `main`. This is a static review of production code. No calls, devices, builds or live services were exercised. A **code finding** follows from the listed branches when its trigger occurs. A **risk** depends on scheduling, provider behavior or build inputs. Neither label implies a measured failure rate.

Start with camera visibility, call identity and cancellation. A host should be able to hide video, act on the displayed call and trust a successful cancellation even during network changes. Those three guarantees currently have gaps.

## Review map

| Area | What matters to the integrating app | Findings |
| --- | --- | --- |
| `sdk-api` and `sdk` | Which call a command can affect, registration state and cleanup | 1–8 |
| `sdk-ui` and showcase | Screen visibility, permissions and renderer ownership | 1, 2, 6, 9, 10 |
| `sdk-firebase` and Worker contracts | Approval races, token updates and signaling | 3, 5, 7, 11 |
| WebRTC and Telecom | Media capture, teardown and reconnection | 1, 4, 8, 12 |
| `sdk-starter` and publication | What the consumer resolves and reads | 13, 14 |

## High priority

### 1. Hiding the call screen during negotiation can leave the camera running

**Code finding.** Start a video call, let capture start, then use Back to return to the host app before WebRTC connects. The activity remains visible. Compose reports a hidden call screen, but the controller applies the pause only when `established` is true. Capture can continue off screen until connection or teardown. The initial start has a visibility check. The resume path starts capture without repeating it on the media dispatcher.

**Fix.** Apply a hidden state immediately to any live or starting video session. Recheck the latest screen, unlock, permission and session state on the media dispatcher before each start or resume. Keep established audio independent of camera visibility.

[Host navigation](sdk-ui/src/main/java/com/epiccrown/directstream/ui/DirectStreamHost.kt#L198-L218) · [StreamController.kt 639–667](sdk/src/main/java/com/epiccrown/directstream/internal/session/StreamController.kt#L639-L667) · [StreamController.kt 1352–1359](sdk/src/main/java/com/epiccrown/directstream/internal/session/StreamController.kt#L1352-L1359) · [WebRtcClient.kt 489–498](sdk/src/main/java/com/epiccrown/directstream/internal/media/WebRtcClient.kt#L489-L498) · [WebRtcClient.kt 992–1008](sdk/src/main/java/com/epiccrown/directstream/internal/media/WebRtcClient.kt#L992-L1008)

### 2. A stale incoming alert can replace the ID used to control a live call

**Code finding.** While B is connected, review an older authorized request A that has already ended. The controller records A with `track = false` before checking its status or the active room. That flag protects the internal attempt, but `saveAttempt` still overwrites `latestAttempt`. The client derives both `callId` and its stale-command guard from that field. B’s original ID now fails validation, and a hangup using A’s ID can disconnect B.

**Fix.** Derive control identity from the live session. Deliver historical outcomes separately and validate the expected ID again inside the controller operation that acts on the room. Keep rejected notification reviews from changing the current attempt.

[IncomingCallActivity.kt 48–62](sdk/src/main/java/com/epiccrown/directstream/incoming/IncomingCallActivity.kt#L48-L62) · [StreamController.kt 688–726](sdk/src/main/java/com/epiccrown/directstream/internal/session/StreamController.kt#L688-L726) · [StreamController.kt 265–274](sdk/src/main/java/com/epiccrown/directstream/internal/session/StreamController.kt#L265-L274) · [DirectStreamClient.kt 181–193](sdk/src/main/java/com/epiccrown/directstream/DirectStreamClient.kt#L181-L193) · [DirectStreamClient.kt 395–416](sdk/src/main/java/com/epiccrown/directstream/DirectStreamClient.kt#L395-L416) · [DirectStreamClient.kt 677–679](sdk/src/main/java/com/epiccrown/directstream/DirectStreamClient.kt#L677-L679) · [DirectStreamHost.kt 125–145](sdk-ui/src/main/java/com/epiccrown/directstream/ui/DirectStreamHost.kt#L125-L145)

### 3. Cancellation can report success while an approved room remains open

**Code finding.** The Worker returns 409 when the peer has already approved. If the next status lookup fails, `runCatching(...).getOrNull()` treats the error as an absent request. The caller removes the entry from `discardedRequests` and returns to idle. The reconciliation loop has no entry left to end the room. The same catch can consume coroutine cancellation.

**Fix.** Preserve the request ID until the server confirms a terminal state or room closure. Propagate cancellation, distinguish transient failures from definitive expiry and make pending cleanup visible to the caller. Persist unresolved work if it must survive process death.

[Worker decision](worker/src/coordinator.ts#L248-L262) · [StreamController.kt 584–617](sdk/src/main/java/com/epiccrown/directstream/internal/session/StreamController.kt#L584-L617) · [StreamController.kt 975–992](sdk/src/main/java/com/epiccrown/directstream/internal/session/StreamController.kt#L975-L992) · [DirectStreamClient.kt 798–818](sdk/src/main/java/com/epiccrown/directstream/DirectStreamClient.kt#L798-L818)

### 4. A rejected second call can change the first call’s mode and microphone

**Code finding.** With a video request awaiting approval, submit an audio call with different microphone preferences. The client writes both values before the controller rejects the busy request. The displayed mode changes. The first call can later use the rejected command’s microphone preference, subject to OS permission. Room setup restores the mode from the server but reads the shared microphone field separately.

**Fix.** Pass immutable call options into the controller. Check admission under its mutex before updating state and bind the chosen options to that request ID. A rejected operation should leave active media choices untouched.

[DirectStreamClient.kt 789–796](sdk/src/main/java/com/epiccrown/directstream/DirectStreamClient.kt#L789-L796) · [StreamController.kt 109–114](sdk/src/main/java/com/epiccrown/directstream/internal/session/StreamController.kt#L109-L114) · [StreamController.kt 399–415](sdk/src/main/java/com/epiccrown/directstream/internal/session/StreamController.kt#L399-L415) · [StreamController.kt 1164–1167](sdk/src/main/java/com/epiccrown/directstream/internal/session/StreamController.kt#L1164-L1167) · [StreamController.kt 1246–1252](sdk/src/main/java/com/epiccrown/directstream/internal/session/StreamController.kt#L1246-L1252)

### 5. Rapid logout and login can revoke the new registration

**Risk.** Logout increments the generation and disables calling immediately. It then suspends during local teardown before taking the registration mutex. A new login can acquire the mutex in that gap, reconcile the pending revocation and register again. The older logout can then revoke the new registration and set the phase to inactive. The Worker also ends active sessions for that installation.

**Fix.** Preserve immediate local deactivation. Serialize teardown, revocation and reactivation in generation order. Recheck the generation and outstanding cleanup inside the lock before revoking or publishing completion. Apply the same ownership rule to late push-token callbacks.

[DirectStreamClient.kt 203–215](sdk/src/main/java/com/epiccrown/directstream/DirectStreamClient.kt#L203-L215) · [DirectStreamClient.kt 274–315](sdk/src/main/java/com/epiccrown/directstream/DirectStreamClient.kt#L274-L315) · [DirectStreamClient.kt 330–360](sdk/src/main/java/com/epiccrown/directstream/DirectStreamClient.kt#L330-L360) · [DirectStreamClient.kt 498–505](sdk/src/main/java/com/epiccrown/directstream/DirectStreamClient.kt#L498-L505) · [Worker revocation](worker/src/coordinator.ts#L322-L337)

### 6. Logout loses host visibility and retains the previous caller’s details

**Code finding.** In a single resumed activity, log out and activate again without leaving the screen. The controller resets `visible` on logout. The Compose host sends its next foreground signal on a lifecycle transition or remount. Until then, a new request can fail the visibility guard. The logout reset also preserves `latestAttempt`, `peerDisplayName`, `peerCode`, outcome and error fields, which are observable by the next account.

**Fix.** Track host visibility separately from registration eligibility. Clear account-specific session and presentation data on logout, including pending retry identifiers. Preserve only deliberate installation settings and work needed for remote cleanup.

[StreamController.kt 1692–1714](sdk/src/main/java/com/epiccrown/directstream/internal/session/StreamController.kt#L1692-L1714) · [StreamController.kt 410–414](sdk/src/main/java/com/epiccrown/directstream/internal/session/StreamController.kt#L410-L414) · [DirectStreamHost.kt 164–194](sdk-ui/src/main/java/com/epiccrown/directstream/ui/DirectStreamHost.kt#L164-L194) · [DirectStreamClient.kt 181–193](sdk/src/main/java/com/epiccrown/directstream/DirectStreamClient.kt#L181-L193) · [MainActivity.kt 147–166](showcase/src/main/java/com/epiccrown/directstream/showcase/MainActivity.kt#L147-L166)

### 7. Two public push-token APIs disagree about the registered token

**Code finding.** After `updatePushToken(A)`, a successful `refreshPushToken(B)` writes B to the server through a separate mutex without updating the persisted token, cache or readiness. A subsequent `updatePushToken(A)` can return Registered without sending A. On restart, the SDK can replay A instead of B. Logout also clears the in-memory token without resetting the public push readiness.

**Fix.** Route both methods through one ordered implementation, preserving their public return types. Store the latest desired token separately from the token acknowledged for the current registration. Invalidate the acknowledgment on logout and ignore stale completion callbacks.

[DirectStreamClient.kt 474–516](sdk/src/main/java/com/epiccrown/directstream/DirectStreamClient.kt#L474-L516) · [DirectStreamClient.kt 891–912](sdk/src/main/java/com/epiccrown/directstream/DirectStreamClient.kt#L891-L912) · [DirectStreamClient.kt 605–623](sdk/src/main/java/com/epiccrown/directstream/DirectStreamClient.kt#L605-L623) · [DirectStreamClient.kt 330–345](sdk/src/main/java/com/epiccrown/directstream/DirectStreamClient.kt#L330-L345) · [ClientState.kt 40–54](sdk-api/src/main/java/com/epiccrown/directstream/api/ClientState.kt#L40-L54)

### 8. Old teardown can clear resources or state for a replacement call

**Risk.** An end event launches `finishCall` outside the controller’s action mutex. Teardown clears `roomId` before suspending in Telecom cleanup and remote operations. A new outgoing request can pass the room guard while the old session is still closing. Late work accesses shared jobs, clears the persisted room key and writes idle state without confirming ownership. Cancelling a caller-owned hangup can also interrupt local cleanup.

**Fix.** Mark the session as ending until local resources are detached. Serialize that transition with admission, close only captured resources, and guard each late write by session identity. Keep remote retries outside the admission lock and remove only the matching persisted room.

[StreamController.kt 399–409](sdk/src/main/java/com/epiccrown/directstream/internal/session/StreamController.kt#L399-L409) · [StreamController.kt 1434–1448](sdk/src/main/java/com/epiccrown/directstream/internal/session/StreamController.kt#L1434-L1448) · [StreamController.kt 1605–1663](sdk/src/main/java/com/epiccrown/directstream/internal/session/StreamController.kt#L1605-L1663) · [AndroidCallPlatform.kt 162–173](sdk/src/main/java/com/epiccrown/directstream/internal/media/AndroidCallPlatform.kt#L162-L173)

## Medium priority

### 9. Permission denial can leave the incoming screen without feedback

**Code finding.** Deny a required camera or local network permission while accepting. The launcher writes a local error, but the host renders that error only in the branch where the call UI is hidden. The incoming screen reads its own message or the SDK state error. Since the command never ran, it receives neither. The stale message can appear later on the home screen.

**Fix.** Model the preflight error against the pending request ID and show a localized explanation and retry action in the active call surface. Discard it when that request ends. On recreation, discard obsolete permission callbacks without interpreting missing pending state as denial.

[DirectStreamHost.kt 91–106](sdk-ui/src/main/java/com/epiccrown/directstream/ui/DirectStreamHost.kt#L91-L106) · [DirectStreamHost.kt 220–249](sdk-ui/src/main/java/com/epiccrown/directstream/ui/DirectStreamHost.kt#L220-L249) · [DirectStreamUi.kt 95–104](sdk-ui/src/main/java/com/epiccrown/directstream/ui/DirectStreamUi.kt#L95-L104) · [IncomingCallScreen.kt 39–64](sdk-ui/src/main/java/com/epiccrown/directstream/ui/presentation/IncomingCallScreen.kt#L39-L64)

### 10. Changing the video feed in place can keep the old stream visible

**Code finding.** A custom UI can swap `LOCAL` and `REMOTE` in the same `DirectStreamVideo` slot. The [AndroidView factory](https://developer.android.com/develop/ui/compose/migrate/interoperability-apis/views-in-compose) selects a renderer once. Its update callback only changes mirroring. The existing sink remains attached to the original feed. A second view for the same feed also displaces the first sink.

**Fix.** Key the Android view by renderer owner and stream. Release through the owner that created it. Document the single-view limitation or support multiple sinks explicitly if simultaneous previews are part of the API.

[DirectStreamUi.kt 52–64](sdk-ui/src/main/java/com/epiccrown/directstream/ui/DirectStreamUi.kt#L52-L64) · [WebRtcVideoRenderer.kt 25–54](sdk/src/main/java/com/epiccrown/directstream/internal/media/WebRtcVideoRenderer.kt#L25-L54) · [WebRtcClient.kt 1087–1105](sdk/src/main/java/com/epiccrown/directstream/internal/media/WebRtcClient.kt#L1087-L1105) · [VideoRenderer.kt 12–22](sdk-api/src/main/java/com/epiccrown/directstream/api/VideoRenderer.kt#L12-L22)

### 11. Firebase can silently drop signaling events during a burst

**Risk.** Codec signals and ICE candidates arrive through child listeners. Both ignore the result of [trySend](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines.channels/-send-channel/try-send.html). When a collector falls behind and its channel is full, an event can be lost without triggering recovery. A dropped commit can time out a codec transaction. Admission snapshots have the same unchecked send pattern.

**Fix.** Distinguish cancellation from buffer exhaustion. Keep only the latest value for replaceable snapshots. For ordered messages, surface overflow and resume from a known transaction or reconnect with deduplication. Never block the Firebase callback thread.

[FirebaseSignaling.kt 111–151](sdk-firebase/src/main/java/com/epiccrown/directstream/firebase/internal/FirebaseSignaling.kt#L111-L151) · [FirebaseSignaling.kt 170–199](sdk-firebase/src/main/java/com/epiccrown/directstream/firebase/internal/FirebaseSignaling.kt#L170-L199) · [FirebaseAdmissionEvents.kt 38–62](sdk-firebase/src/main/java/com/epiccrown/directstream/firebase/internal/FirebaseAdmissionEvents.kt#L38-L62) · [CodecNegotiator.kt 127–145](sdk/src/main/java/com/epiccrown/directstream/internal/session/CodecNegotiator.kt#L127-L145)

### 12. A queued ICE restart can disappear after codec rejection

**Code finding.** A network change during a codec switch sets `restartPending`. Successful completion drains the flag. An uncommitted rejection or timeout returns to active without draining it. Even on completion, the five-second cooldown can discard the restart after clearing the flag. If no other signal arrives, the SDK can reach its 30-second reconnect deadline.

**Fix.** Use a single coalesced restart request owned by the session. Drain it on each transition back to a stable state, schedule any remaining cooldown and cancel it on teardown. Keep the existing single offer coordinator.

[StreamController.kt 1474–1489](sdk/src/main/java/com/epiccrown/directstream/internal/session/StreamController.kt#L1474-L1489) · [StreamController.kt 1554–1564](sdk/src/main/java/com/epiccrown/directstream/internal/session/StreamController.kt#L1554-L1564) · [CodecNegotiator.kt 217–234](sdk/src/main/java/com/epiccrown/directstream/internal/session/CodecNegotiator.kt#L217-L234) · [CodecNegotiator.kt 452–497](sdk/src/main/java/com/epiccrown/directstream/internal/session/CodecNegotiator.kt#L452-L497)

### 13. Published documentation can advertise the previous SDK version

**Code finding.** The tag override sets the artifact version. The Javadoc task bundles the checkout’s README and docs verbatim. When the tracked default is older, the published documentation archive contains older installation examples. Merging the follow-up PR fixes the repository only. The published archive is immutable.

**Fix.** Render the current installation examples into a generated documentation directory using the publication version. Reuse the same reference rules as the repository update and leave historical examples unchanged. Keep this packaging change separate from the release automation.

[Documentation inputs](build.gradle.kts#L315-L334) · [Version source](gradle.properties#L22) · [Starter dependency](README.md#L43)

### 14. The public API baseline can miss Kotlin source breaks

**Risk.** The baseline compares filtered public JVM declarations. A parameter rename can break host Kotlin code using named arguments while the JVM descriptor stays identical. The allowlist also omits new top-level facade owners by default. The starter re-exports UI and Firebase, so the impact spans downstream apps even when the starter has no classes of its own.

**Fix.** Review public Kotlin names, default arguments and nullability alongside JVM signatures. Include newly supported facade owners explicitly. Preserve the existing checks for transitive metadata, JNI classes, native ABIs and effective R8 rules. Those checks cover different failure modes.

[API selection](scripts/sdk_api.py#L8-L39) · [Starter exports](sdk-starter/build.gradle.kts#L10-L13) · [Consumer packaging](scripts/verify_sdk_publication.py#L120-L137)

## Suggested order of work

1. Close the camera and call identity gaps first. Keep request options immutable and ensure that only the session that acquired a resource can release it.
2. Make cancellation, logout and push registration recoverable across lost responses and account changes. Preserve the public SDK method signatures.
3. Address the Compose, signaling and reconnection findings. Then improve generated documentation and Kotlin compatibility review.

The release workflow changes are independent of these findings. No SDK runtime, host, backend or public API code changed in this review.
