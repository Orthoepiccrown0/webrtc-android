import groovy.json.JsonSlurper
import java.util.Properties

// Configuration belongs to the showcase; SDK hosts supply their own configuration.
// Keep the registered Firebase Android client/application ID for installed-demo compatibility.
val samplePackage = "com.epiccrown.webrtctest"
val propertiesFile = project.file("webrtc-configuration.properties")
val settings = Properties().apply {
    if (propertiesFile.isFile) propertiesFile.reader(Charsets.UTF_8).use { load(it) }
}

fun Map<*, *>.objectValue(name: String): Map<*, *> =
    this[name] as? Map<*, *> ?: emptyMap<Any, Any>()

fun Map<*, *>.objects(name: String) =
    (this[name] as? List<*>)?.filterIsInstance<Map<*, *>>().orEmpty()

fun firebaseDefaults(): Map<String, String> {
    val file = project.file("google-services.json")
    if (!file.isFile) return emptyMap()

    val json = JsonSlurper().parse(file) as Map<*, *>
    val projectInfo = json.objectValue("project_info")
    val client = json.objects("client").firstOrNull {
        it.objectValue("client_info").objectValue("android_client_info")["package_name"] == samplePackage
    } ?: error("google-services.json has no client for $samplePackage")

    return mapOf(
        "PROJECT_ID" to projectInfo["project_id"],
        "APPLICATION_ID" to client.objectValue("client_info")["mobilesdk_app_id"],
        "API_KEY" to client.objects("api_key").firstOrNull()?.get("current_key"),
        "DATABASE_URL" to projectInfo["firebase_url"],
        "SENDER_ID" to projectInfo["project_number"],
    ).mapValues { it.value?.toString().orEmpty() }
}

val defaults = firebaseDefaults()

// Java properties keep surrounding quotes. Normalize before resolving blank overrides.
fun String?.normalized(): String? =
    this?.trim()?.removeSurrounding("\"")?.removeSurrounding("'")?.trim()?.ifEmpty { null }

fun setting(key: String, fallback: String = ""): String =
    providers.environmentVariable(key).orNull.normalized()
        ?: settings.getProperty(key).normalized()
        ?: defaults[key].normalized()
        ?: fallback

val forceRelay = setting("FORCE_RELAY", "false").lowercase()
require(forceRelay == "true" || forceRelay == "false") { "FORCE_RELAY must be true or false." }

extra["directStreamSampleSettings"] = mapOf(
    "PROJECT_ID" to setting("PROJECT_ID"),
    "APPLICATION_ID" to setting("APPLICATION_ID"),
    "API_KEY" to setting("API_KEY"),
    "SENDER_ID" to setting("SENDER_ID"),
    "DATABASE_URL" to setting("DATABASE_URL").trimEnd('/'),
    "WORKER_URL" to setting("WORKER_URL").trimEnd('/'),
    "FORCE_RELAY" to forceRelay,
)
