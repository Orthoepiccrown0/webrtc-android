# DirectStream showcase

Open this directory in Android Studio or use its Gradle wrapper. The app resolves
the published SDK from Maven Central. Its dependency and app version come from
`directStream` in [the local version catalog](gradle/libs.versions.toml).

1. Configure the Android SDK in Android Studio or set `ANDROID_HOME`.
2. Put `google-services.json` here for the Firebase client `com.epiccrown.webrtctest`.
3. Copy [the example](webrtc-configuration.properties.example) to
   `webrtc-configuration.properties` and set `WORKER_URL`. Fill in any missing
   Firebase settings. You can omit the JSON file if you supply all five fields.
4. Build with `./gradlew assembleDebug` or `.\gradlew.bat assembleDebug` on Windows.

Nonblank environment variables override the properties file, which overrides
Firebase JSON. Rebuild after changing values. The screen gallery works without
backend configuration. Calling requires a configured Worker and Firebase project.

For signed releases, copy [the signing example](signing.properties.example)
to `signing.properties`. Keep credentials and keystores private.
