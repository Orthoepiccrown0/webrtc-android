# DirectStream Android SDK wiki

[Install the SDK](../../README.md#quick-start) · [Configure Firebase and the Worker](../../README.md#configure-the-services) · [Troubleshooting](../../README.md#troubleshooting) · [All guides](../README.md)

**Adding calls to an app that already uses Firebase?** Keep your existing messaging service. [Follow the shared FCM setup](Firebase.md) to forward the installation token and route incoming calls without dropping your other messages.

## Find an API by task

| I want to… | Read |
| --- | --- |
| Initialize the client, sign in, change a display name or log out | [Client and registration](Client.md) |
| Use an existing push service, refresh a token or open an incoming alert | [Firebase and push](Firebase.md) |
| Place, answer, decline, cancel or end a call | [Call commands](Calls.md#call-commands) |
| Mute, select an audio route, flip the camera or change codecs | [Media controls](Calls.md#media-controls) |
| Decide which state to collect and how to recover from failures | [State and results](Calls.md#state-and-results) |
| Embed the default UI or supply my own video surfaces | [Compose and video](UI.md) |
| Normalize codes and names, check permissions or select codecs | [API utilities](Utilities.md) |
| Implement a custom backend, signaling transport, push service or TURN provider | [Provider contracts](Providers.md) |
| Look up a method by name | [Alphabetical method index](Methods.md) |

## How the pieces fit together

1. **Process startup.** Initialize one `DirectStreamClient` in `Application.onCreate()`. This also covers a process started to receive a push.
2. **Login.** Activate when the host permits calling. Observe `registration` for the registered device. Forward the current installation token even if it has never changed.
3. **UI.** Wrap navigation in `DirectStreamHost` or implement the lifecycle and permission callbacks yourself. A successful request can still be waiting for approval.
4. **During a call.** Render `callState` and `media`. Capture the displayed `callId` before launching a command. Refresh from current state if the ID expires.
5. **Logout.** Await `deactivate()`. Keep the process client for the next account. Reserve `dispose()` for permanent teardown.

## Which artifact owns what?

| Artifact | Responsibility |
| --- | --- |
| `directstream` | Starter that brings in the UI and Firebase provider with their dependencies. No extra entry point. |
| `directstream-runtime` | `DirectStreamClient`, configuration, call orchestration and media. |
| `directstream-ui` | Compose host, call screens, actions and video presentation. |
| `directstream-firebase` | Firebase and Cloudflare Worker implementation of the provider contracts. |
| `directstream-api` | Shared models, provider interfaces, validation and codec negotiation types. |

The wiki follows the SDK source in this revision. The [publication guide](../PUBLICATION.md#reviewing-compatibility) explains how maintainers review the release declarations. For installation coordinates, use the [module selection table](../../README.md#advanced-module-selection).
