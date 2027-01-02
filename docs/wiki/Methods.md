# Alphabetical method index

[Wiki home](Home.md) · [Client state](Calls.md#state-and-results) · [UI callbacks](UI.md#embed-the-host) · [Generated serializers](Utilities.md#generated-serializers)

Select the owner in the right column for the purpose, prerequisites and failure behavior. **Suspend** means call from a coroutine. **Sync** includes functions that return a flow for later collection. **Compose** means call from a composable.

The index covers public functions and overloads from the Kotlin release baseline. It groups generated serializers on one page. Constructors, properties, data-class boilerplate and Android framework overrides are outside the method list. The library-only dispatcher is marked explicitly.

## A–D

| Kotlin signature | Call style | Owner and purpose |
| --- | --- | --- |
| `accept(callId: String, microphone: Boolean = false): CallResult` | Suspend | [DirectStreamClient](Calls.md#call-commands) |
| `activate(): CallResult` | Suspend | [DirectStreamClient](Client.md#registration-and-account-changes) |
| `activate(participantName: String?): CallResult` | Suspend | [DirectStreamClient](Client.md#registration-and-account-changes) |
| `approve(id: String): String` | Suspend | [AdmissionProvider](Providers.md#admissionprovider) |
| `callFailure(): CallFailure` | Sync | [Throwable](Utilities.md#errors-and-ownership) |
| `callFailure(resources: Resources): CallFailure` | Sync | [Throwable](Utilities.md#errors-and-ownership) |
| `cancel(id: String): Unit` | Suspend | [AdmissionProvider](Providers.md#admissionprovider) |
| `cancel(callId: String): CallResult` | Suspend | [DirectStreamClient](Calls.md#call-commands) |
| `candidates(id: String, role: Role): Flow<SignalCandidate>` | Sync | [SignalingProvider](Providers.md#signalingprovider) |
| `codecOrNull(): CodecId?` | Sync | [CodecPolicy](Utilities.md#codec-selection) |
| `codecSignals(id: String, role: Role): Flow<CodecSignal>` | Sync | [SignalingProvider](Providers.md#signalingprovider) |
| `configureMicrophone(allowed: Boolean): Unit` | Sync | [DirectStreamClient](UI.md#lifecycle-inputs) |
| `connectionStates(): Flow<Boolean>` | Sync | [SignalingProvider](Providers.md#signalingprovider) |
| `create(code: String, requestId: String): PairingRequest` | Suspend | [AdmissionProvider](Providers.md#admissionprovider) |
| `create(code: String, requestId: String, mode: CallMode): PairingRequest` | Suspend | [AdmissionProvider](Providers.md#admissionprovider) |
| `createView(context: Context, stream: VideoStream, mirror: Boolean): View` | Sync | [CallVideoRenderer](UI.md#native-view-ownership) |
| `current(): DirectStreamClient` | Sync | [DirectStreamClient](Client.md#process-initialization) |
| `currentOrNull(): DirectStreamClient?` | Sync | [DirectStreamClient](Client.md#process-initialization) |
| `currentToken(): String?` | Suspend | [PushProvider](Providers.md#push-and-relay) |
| `deactivate(): CallResult` | Suspend | [DirectStreamClient](Client.md#registration-and-account-changes) |
| `decline(callId: String): CallResult` | Suspend | [DirectStreamClient](Calls.md#call-commands) |
| `decode(value: String): CodecSignal` | Sync | [CodecProtocol](Utilities.md#codec-selection) |
| `descriptions(id: String, role: Role): Flow<SignalDescription>` | Sync | [SignalingProvider](Providers.md#signalingprovider) |
| `DirectStreamCallFlow(client: DirectStreamClient, onAccept: () -> Unit, onIdle: @Composable () -> Unit, onBack: (() -> Unit)? = null): Unit` | Compose | [Compose](UI.md#individual-composables) |
| `DirectStreamHost(client: DirectStreamClient, modifier: Modifier = Modifier, callContent: (@Composable (DirectStreamCallUi) -> Unit)? = null, content: @Composable (DirectStreamCallUi) -> Unit): Unit` | Compose | [Compose](UI.md#embed-the-host) |
| `DirectStreamInCall(client: DirectStreamClient, onBack: (() -> Unit)? = null): Unit` | Compose | [Compose](UI.md#individual-composables) |
| `DirectStreamIncoming(client: DirectStreamClient, onAccept: () -> Unit, onDecline: () -> Unit): Unit` | Compose | [Compose](UI.md#individual-composables) |
| `DirectStreamSampleTheme(content: @Composable () -> Unit): Unit` | Compose | [Compose](UI.md#individual-composables) |
| `DirectStreamVideo(client: DirectStreamClient, stream: VideoStream, modifier: Modifier = Modifier, mirror: Boolean = false): Unit` | Compose | [Compose](UI.md#individual-composables) |
| `DirectStreamWaiting(client: DirectStreamClient, onCancel: () -> Unit): Unit` | Compose | [Compose](UI.md#individual-composables) |
| `dismissOutcome(): CallResult` | Suspend | [DirectStreamClient](Calls.md#call-commands) |
| `dispose(): Unit` | Suspend | [CallProvider](Providers.md#provider-and-identity) |
| `dispose(): Unit` | Suspend | [DirectStreamClient](Client.md#registration-and-account-changes) |

## E–M

| Kotlin signature | Call style | Owner and purpose |
| --- | --- | --- |
| `encode(signal: CodecSignal): String` | Sync | [CodecProtocol](Utilities.md#codec-selection) |
| `end(roomId: String): Unit` | Suspend | [AdmissionProvider](Providers.md#admissionprovider) |
| `ended(id: String): Flow<Boolean>` | Sync | [SignalingProvider](Providers.md#signalingprovider) |
| `execute(command: CallCommand): CallResult` | Suspend | [DirectStreamClient (library only)](Calls.md#state-and-results) |
| `find(id: CodecId): CodecCapability?` | Sync | [CodecCapabilities](Utilities.md#codec-selection) |
| `flipCamera(callId: String): CallResult` | Suspend | [DirectStreamClient](Calls.md#media-controls) |
| `format(code: String): String` | Sync | [DeviceCode](Utilities.md#input-and-permissions) |
| `getRoom(id: String): Room` | Suspend | [SignalingProvider](Providers.md#signalingprovider) |
| `handlePush(data: Map<String, String>): PushHandlingResult` | Suspend | [DirectStreamClient](Firebase.md#token-forwarding) |
| `hangup(callId: String): CallResult` | Suspend | [DirectStreamClient](Calls.md#call-commands) |
| `iceServers(roomId: String): TurnConfiguration` | Suspend | [RelayProvider](Providers.md#push-and-relay) |
| `incoming(): PairingRequest?` | Suspend | [AdmissionProvider](Providers.md#admissionprovider) |
| `incomingEvents(): Flow<PairingRequest?>` | Sync | [AdmissionProvider](Providers.md#admissionprovider) |
| `initialize(context: Context, configuration: DirectStreamConfiguration): DirectStreamClient` | Sync | [DirectStreamClient](Client.md#process-initialization) |
| `isIncomingMessage(data: Map<String, String>): Boolean` | Sync | [PushProvider](Providers.md#push-and-relay) |

## N–R

| Kotlin signature | Call style | Owner and purpose |
| --- | --- | --- |
| `normalize(input: String): String` | Sync | [DeviceCode](Utilities.md#input-and-permissions) |
| `normalize(value: String?): String?` | Sync | [ParticipantName](Utilities.md#input-and-permissions) |
| `ownershipProof(): ValueResult<DeviceOwnershipProof>` | Suspend | [DirectStreamClient](Client.md#registration-and-account-changes) |
| `ownershipProof(): DeviceOwnershipProof` | Suspend | [IdentityProvider](Providers.md#provider-and-identity) |
| `presence(id: String, role: Role, connected: Boolean): Unit` | Suspend | [SignalingProvider](Providers.md#signalingprovider) |
| `publishCandidate(id: String, role: Role, candidate: SignalCandidate): Unit` | Suspend | [SignalingProvider](Providers.md#signalingprovider) |
| `publishCodecSignal(id: String, role: Role, signal: CodecSignal): Unit` | Suspend | [SignalingProvider](Providers.md#signalingprovider) |
| `publishDescription(id: String, role: Role, description: SignalDescription): Unit` | Suspend | [SignalingProvider](Providers.md#signalingprovider) |
| `refreshAudioOutputs(callId: String): CallResult` | Suspend | [DirectStreamClient](Calls.md#media-controls) |
| `refreshPushToken(token: String): CallResult` | Suspend | [DirectStreamClient](Firebase.md#token-forwarding) |
| `regenerateCode(): CallResult` | Suspend | [DirectStreamClient](Client.md#registration-and-account-changes) |
| `register(): Device` | Suspend | [AdmissionProvider](Providers.md#admissionprovider) |
| `register(participantName: String?): Device` | Suspend | [AdmissionProvider](Providers.md#admissionprovider) |
| `registerToken(token: String): Unit` | Suspend | [PushProvider](Providers.md#push-and-relay) |
| `reject(id: String): Unit` | Suspend | [AdmissionProvider](Providers.md#admissionprovider) |
| `releaseView(view: View): Unit` | Sync | [CallVideoRenderer](UI.md#native-view-ownership) |
| `requestEvents(id: String): Flow<PairingRequest>` | Sync | [AdmissionProvider](Providers.md#admissionprovider) |
| `required(sdk: Int, role: Role, mode: CallMode = CallMode.Video): List<String>` | Sync | [StreamPermissions](Utilities.md#input-and-permissions) |
| `reset(): Device` | Suspend | [AdmissionProvider](Providers.md#admissionprovider) |
| `returnIntent(): Intent` | Sync | [DirectStreamClient](Firebase.md#token-forwarding) |
| `reviewIncoming(requestId: String): CallResult` | Suspend | [DirectStreamClient](Firebase.md#token-forwarding) |
| `revoke(): Unit` | Suspend | [AdmissionProvider](Providers.md#admissionprovider) |

## S–Z

| Kotlin signature | Call style | Owner and purpose |
| --- | --- | --- |
| `select(sender: CodecEndpoint, receiver: CodecEndpoint): CodecSelection` | Sync | [CodecSelector](Utilities.md#codec-selection) |
| `selectAudioOutput(callId: String, output: Int): CallResult` | Suspend | [DirectStreamClient](Calls.md#media-controls) |
| `sessionActive(roomId: String): Unit` | Suspend | [AdmissionProvider](Providers.md#admissionprovider) |
| `sessionEvents(roomId: String): Flow<SessionStatus>` | Sync | [AdmissionProvider](Providers.md#admissionprovider) |
| `setCallScreenVisible(visible: Boolean): Unit` | Sync | [DirectStreamClient](UI.md#lifecycle-inputs) |
| `setMuted(callId: String, muted: Boolean): CallResult` | Suspend | [DirectStreamClient](Calls.md#media-controls) |
| `setNextCallCodecs(preferences: CallCodecPreferences): CallResult` | Suspend | [DirectStreamClient](Calls.md#media-controls) |
| `setVisible(visible: Boolean): Unit` | Sync | [DirectStreamClient](UI.md#lifecycle-inputs) |
| `signIn(): String` | Suspend | [IdentityProvider](Providers.md#provider-and-identity) |
| `start(microphone: Boolean): Unit` | Suspend | [CallServiceBridge](Providers.md#foreground-service-bridge) |
| `startCall(code: String, mode: CallMode, microphone: Boolean = false): CallResult` | Suspend | [DirectStreamClient](Calls.md#call-commands) |
| `status(id: String, timeoutSeconds: Long = 20): PairingRequest` | Suspend | [AdmissionProvider](Providers.md#admissionprovider) |
| `stop(): Unit` | Sync | [CallServiceBridge](Providers.md#foreground-service-bridge) |
| `switchCodecs(callId: String, preferences: CallCodecPreferences): CallResult` | Suspend | [DirectStreamClient](Calls.md#media-controls) |
| `toString(): String` | Sync | [DeviceOwnershipProof](Utilities.md#errors-and-ownership) |
| `updateParticipantName(participantName: String?): CallResult` | Suspend | [DirectStreamClient](Client.md#registration-and-account-changes) |
| `updatePushToken(token: String): PushTokenResult` | Suspend | [DirectStreamClient](Firebase.md#token-forwarding) |
| `updateView(view: View, mirror: Boolean): Unit` | Sync | [CallVideoRenderer](UI.md#native-view-ownership) |
| `validate(): ConfigurationCheck` | Sync | [CallProvider](Providers.md#provider-and-identity) |
| `validate(): ConfigurationCheck` | Sync | [FirebaseWorkerProvider](Firebase.md#firebase-project-and-sender-id) |
| `validateIncoming(requestId: String): PairingRequest?` | Suspend | [DirectStreamClient](Firebase.md#token-forwarding) |
| `validateLocal(capabilities: CodecCapabilities, preferences: CallCodecPreferences, mode: CallMode = CallMode.Video): Unit` | Sync | [CodecSelector](Utilities.md#codec-selection) |
