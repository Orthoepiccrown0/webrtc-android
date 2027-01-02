# API utilities

[Wiki home](Home.md) · [All methods](Methods.md) · [Calls](Calls.md) · [Codec guide](../CODECS.md)

These synchronous helpers are in `com.epiccrown.directstream.api`. Use them for input validation, permission planning and custom integrations.

## Input and permissions

| Method | Purpose |
| --- | --- |
| `DeviceCode.normalize(input: String): String` | Remove whitespace and hyphens, uppercase the result and require six characters from `DeviceCode.ALPHABET`. Invalid input throws `IllegalArgumentException`. |
| `DeviceCode.format(code: String): String` | Normalize and group a code for display. For example, `abc234` becomes `ABC-234`. |
| `ParticipantName.normalize(value: String?): String?` | Reject control characters, trim surrounding whitespace and convert blank names to null. The limit is 40 Unicode code points after trimming. |
| `StreamPermissions.required(sdk, role, mode = CallMode.Video): List<String>` | List required permissions for the given Android API level. Both roles require camera for video and local network access on API 37+. Request recording separately when transmitting audio. |

`StreamPermissions.CAMERA` and `StreamPermissions.LOCAL_NETWORK` are permission names. The helper does not request permissions or check whether the user already granted them. Notification and Bluetooth permissions are separate host decisions.

## Errors and ownership

| Method | Purpose |
| --- | --- |
| `Throwable.callFailure(): CallFailure` | Classify a provider, codec, permission, input or transport failure without requiring Android resources. |
| `Throwable.callFailure(resources: Resources): CallFailure` | Preserve the classification and obtain a localized message for the UI. Propagate coroutine cancellation before mapping other exceptions. |
| `DeviceOwnershipProof.toString(): String` | Return a redacted description. Only send the actual `value` to the host's trusted verification endpoint. |

## Codec selection

| Method | Purpose |
| --- | --- |
| `CodecCapabilities.find(id: CodecId): CodecCapability?` | Look up one codec. Check `canEncode`, `canDecode` and `bidirectional` to distinguish support in each direction. |
| `CodecPolicy.codecOrNull(): CodecId?` | Read the codec from `Prefer` or `Enforce`. Returns null for `Auto`. |
| `CodecSelector.validateLocal(capabilities, preferences, mode = CallMode.Video)` | Reject an enforced codec that lacks local bidirectional support with `UNSUPPORTED_LOCAL`. Audio-only mode ignores video policy. |
| `CodecSelector.select(sender, receiver): CodecSelection` | Choose compatible codecs for both endpoints. An audio call has a null video selection. Incompatible modes, formats or enforced policies can raise `CodecException`. |
| `CodecProtocol.encode(signal: CodecSignal): String` | Serialize and validate an approved-room codec signal for a custom transport. |
| `CodecProtocol.decode(value: String): CodecSignal` | Parse and validate a peer signal. Reject invalid payloads. The encoded length limit is 32,768 characters. |

Use `CodecProtocol.VERSION` for the codec envelope. Keep codec messages in the authorized room. For live changes, applications should use [switchCodecs](Calls.md#media-controls).

## Generated serializers

Each type below exposes `serializer()` returning its Kotlin serialization `KSerializer<T>`. Use these for model serialization. The codec protocol helpers above additionally enforce message limits.

| Group | Serializer owners |
| --- | --- |
| Modes and preferences | `CallMode`, `CallCodecPreferences`, `CodecPolicy`, `CodecPolicy.Auto`, `CodecPolicy.Prefer`, `CodecPolicy.Enforce` |
| Device capabilities | `CodecCapabilities`, `CodecCapability`, `CodecFormat`, `CodecId`, `CodecImplementation` |
| Negotiation | `CodecEndpoint`, `CodecFailureReason`, `CodecProposal`, `CodecSelection`, `CodecSignal`, `CodecSignalKind` |
