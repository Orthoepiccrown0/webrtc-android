# Provider contracts

[Wiki home](Home.md) · [All methods](Methods.md) · [Architecture](../ARCHITECTURE.md) · [Coordination](../COORDINATION.md)

These interfaces live in `com.epiccrown.directstream.api`. Implement them for a custom backend. For the bundled provider use [FirebaseWorkerProvider](Firebase.md#firebase-project-and-sender-id). Application screens should call `DirectStreamClient` so session checks and cleanup run in one place.

## Provider and identity

`CallProvider` exposes `name`, `configurationKey`, `identity`, `admission` and `signaling`. The optional `push` and `relay` properties default to null. The configuration key must distinguish different endpoints and credentials. Keep it private.

| Method | Contract |
| --- | --- |
| `CallProvider.validate(): ConfigurationCheck` | Synchronously report missing or invalid settings. `valid` requires both lists to be empty. |
| `CallProvider.dispose()` | Suspend until provider resources have been released. The default implementation does nothing. |
| `IdentityProvider.signIn(): String` | Authenticate or reuse an installation identity and return its provider UID. |
| `IdentityProvider.ownershipProof(): DeviceOwnershipProof` | Return a short-lived proof the host server can verify. The default implementation reports unsupported operation 501. |

Both identity methods suspend. Provider failures use `BackendException(status, message)` for HTTP-like status categories. Keep backend diagnostics out of user-visible text.

## AdmissionProvider

The following operations suspend. Treat the request ID and room ID as separate identifiers. A request can end before any room exists.

| Method | Contract |
| --- | --- |
| `register(): Device` | Register or recover the installation and its device code. |
| `register(participantName: String?): Device` | Apply host-owned display metadata. The default overload delegates for an empty name and rejects unsupported nonempty labels. |
| `reset(): Device` | Issue a replacement code and retire the old code and pending incoming requests. |
| `revoke()` | Revoke the installation registration on logout. The default reports unsupported operation 501. |
| `create(code, requestId): PairingRequest` | Create the compatibility video request. Treat repeated submissions with the same ID as retries. |
| `create(code, requestId, mode): PairingRequest` | Request audio or video. Override for audio support. The default delegates video to the two-argument method. |
| `incoming(): PairingRequest?` | Read the installation's current incoming request, or null. |
| `status(id, timeoutSeconds = 20): PairingRequest` | Read the authorized status for one request within the supplied timeout. |
| `approve(id): String` | Accept a pending request and return the approved room ID. |
| `reject(id)` | Decline an incoming request. |
| `cancel(id)` | Withdraw an outgoing request. Report an approval conflict so the client can reconcile the room. |
| `sessionActive(roomId)` | Check continued access to a live room. Fail if the session has ended or access was revoked. |
| `end(roomId)` | Terminate the room and release the participants. |

Event methods return flows of initial and subsequent participant-scoped state. Remove listeners when collection stops.

| Method | Emissions |
| --- | --- |
| `incomingEvents()` | `Flow<PairingRequest?>` with the current incoming request or null when cleared. |
| `requestEvents(id)` | `Flow<PairingRequest>` with changes to one request, including approval and terminal outcomes. |
| `sessionEvents(roomId)` | `Flow<SessionStatus>` describing room activity and expiry. |

## SignalingProvider

In this interface `id` identifies the approved room. Use the supplied `role` to write the local side and read the peer side. All operations except flow factories suspend.

| Method | Contract |
| --- | --- |
| `getRoom(id): Room` | Load room membership, expiry and call mode. |
| `presence(id, role, connected)` | Publish local presence for the selected participant. |
| `connectionStates(): Flow<Boolean>` | Report transport connectivity. The default flow emits nothing. Reconnection allows session checks and presence renewal. |
| `publishDescription(id, role, description)` | Publish a local SDP offer or answer with its negotiation ID. |
| `descriptions(id, role): Flow<SignalDescription>` | Observe remote descriptions. |
| `publishCandidate(id, role, candidate)` | Send a local ICE candidate. |
| `candidates(id, role): Flow<SignalCandidate>` | Observe remote ICE candidates. Preserve identifiers across replay. |
| `publishCodecSignal(id, role, signal)` | Publish a codec transaction message in the approved room. |
| `codecSignals(id, role): Flow<CodecSignal>` | Receive peer negotiation messages in order. Both codec methods default to `PEER_UNAVAILABLE`. |
| `ended(id): Flow<Boolean>` | Report room termination so media resources can be released. |

Preserve ordered events or surface a recoverable failure. The Firebase implementation conflates replaceable snapshots and reports ordered buffer overflow to collectors. See [codec negotiation](../CODECS.md).

## Push and relay

| Method | Contract |
| --- | --- |
| `PushProvider.isIncomingMessage(data): Boolean` | Synchronously classify a push envelope. The default checks the DirectStream type and protocol version. Authorization is checked separately. |
| `PushProvider.currentToken(): String?` | Return an installation token when available. The Firebase implementation returns null because the host forwards tokens. |
| `PushProvider.registerToken(token)` | Associate the installation token with the active calling registration. |
| `RelayProvider.iceServers(roomId): TurnConfiguration` | Retrieve scoped ICE servers and credential expiry for an approved room. |

Token retrieval, registration and relay lookup suspend.

## Foreground service bridge

`CallServiceBridge.start(microphone: Boolean)` suspends while starting call service support with the requested recording capability. `CallServiceBridge.stop()` synchronously requests shutdown. The Android runtime supplies this bridge. It is separate from the host's Firebase messaging service.

The runtime implementation uses `ForegroundCallBridge.acknowledge(id, error)` to complete a matching service startup request. The identifier belongs to the foreground service lifecycle and has no relationship to an FCM registration token.
