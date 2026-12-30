plugins {
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

apply(from = "gradle/sample-configuration.gradle.kts")
apply(from = "gradle/release-signing.gradle.kts")

@Suppress("UNCHECKED_CAST")
fun settingsMap(name: String) = extra[name] as Map<String, String>

val sampleSettings = settingsMap("directStreamSampleSettings")
val releaseSigning = settingsMap("directStreamReleaseSigning")
val localSdk = findProject(":sdk-starter")
val sdkVersion = if (localSdk == null) libs.versions.directStream.get()
    else providers.gradleProperty("sdkVersion").get()

fun config(key: String) = sampleSettings.getValue(key)

fun quoted(value: String): String =
    "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

fun androidVersionCode(version: String): Int {
    val component = Regex("0|[1-9][0-9]{0,3}")
    val parts = version.split('.')
    require(parts.size == 3 && parts.all(component::matches)) {
        "Use a stable X.Y.Z SDK version without a prefix, leading zeros or suffix."
    }
    val (major, minor, patch) = parts.map(String::toInt)
    require(major in 0..2099 && minor in 0..999 && patch in 0..999) {
        "SDK version components must be in range 0–2099 for major and 0–999 for minor and patch."
    }
    val code = major * 1_000_000 + minor * 1_000 + patch
    require(code > 0) { "Android versionCode must be positive." }
    return code
}

android {
    ndkVersion = libs.versions.ndk.get()
    namespace = "com.epiccrown.directstream.showcase"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "com.epiccrown.webrtctest"
        minSdk = 30
        targetSdk = 37
        versionName = sdkVersion
        versionCode = androidVersionCode(sdkVersion)

        testInstrumentationRunner =
            providers
                .gradleProperty("directStreamTestRunner")
                .getOrElse("androidx.test.runner.AndroidJUnitRunner")

        // The SDK provider and Firebase's default app must use the same client.
        val firebaseResources = mapOf(
            "APPLICATION_ID" to "google_app_id",
            "API_KEY" to "google_api_key",
            "PROJECT_ID" to "project_id",
            "DATABASE_URL" to "firebase_database_url",
            "SENDER_ID" to "gcm_defaultSenderId",
        )
        firebaseResources.forEach { (key, resource) ->
            val field = if (key == "APPLICATION_ID") "FIREBASE_APP_ID" else key
            val value = config(key)
            buildConfigField("String", field, quoted(value))
            resValue("string", resource, value)
        }
        buildConfigField("String", "WORKER_URL", quoted(config("WORKER_URL")))
        buildConfigField("boolean", "FORCE_RELAY", config("FORCE_RELAY"))
    }

    if (releaseSigning.isNotEmpty()) {
        signingConfigs.create("localRelease") {
            storeFile = project.file(releaseSigning.getValue("storeFile"))
            storePassword = releaseSigning.getValue("storePassword")
            keyAlias = releaseSigning.getValue("keyAlias")
            keyPassword = releaseSigning.getValue("keyPassword")
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("localRelease")
            isDebuggable = false
            ndk.debugSymbolLevel = "SYMBOL_TABLE"
            optimization {
                enable = true
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        buildConfig = true
        resValues = true
        compose = true
    }
}

dependencies {
    // Use the published SDK unless developing the SDK locally.
    if (localSdk != null) implementation(localSdk) else implementation(libs.direct.stream)

    implementation(libs.androidx.core.ktx)
    implementation(libs.bundles.lifecycle)
    implementation(libs.bundles.navigation)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.bundles.compose)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)
    implementation(libs.coroutines.tasks)

    implementation(libs.bundles.qr)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.timber)

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.firebase.bom))
    androidTestImplementation(libs.firebase.auth)
    androidTestImplementation(libs.webrtc)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.bundles.android.testing)
}
