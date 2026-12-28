import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputDirectory
import java.util.Properties

plugins {
    id("com.android.application")
}

// Watch faces hold no code. Wear OS and Google Play want each of them in an app of its own.
val keystoreProperties = Properties().apply {
    rootProject.file("keystore.properties").inputStream().use { load(it) }
}

android {
    namespace = "com.rodrigmatrix.weatheryou.watchface"
    compileSdk = Sdk.compileSdk

    defaultConfig {
        // Watch Face Format 1, Wear OS 4 and newer
        minSdk = 33
        targetSdk = Sdk.targetSdk
        versionCode = System.getenv("VERSION_CODE")?.trim()?.toIntOrNull() ?: 1
        versionName = "1.0"
    }
    flavorDimensions += "face"
    productFlavors {
        listOf("sky", "cookie", "dial", "range", "bighours").forEach { face ->
            create(face) { applicationId = "${Sdk.applicationId}.watchface.$face" }
        }
    }
    signingConfigs {
        create("release") {
            keyAlias = keystoreProperties.getProperty("releaseKeyAlias")
            keyPassword = keystoreProperties.getProperty("releaseKeyPassword")
            storeFile = rootProject.file(keystoreProperties.getProperty("releaseKeyStore"))
            storePassword = keystoreProperties.getProperty("releaseStorePassword")
        }
    }
    buildTypes {
        // Minified without any code to keep, so nothing executable ends up in the app.
        debug {
            applicationIdSuffix = ".debug"
            isMinifyEnabled = true
        }
        release {
            isMinifyEnabled = true
            signingConfig = signingConfigs.getByName("release")
        }
    }
}

/** The format can't read build values, so the app that provides the weather is filled in here. */
abstract class WriteWatchFace : DefaultTask() {
    @get:InputFile
    abstract val source: RegularFileProperty

    @get:Input
    abstract val weatherAppId: Property<String>

    @get:OutputDirectory
    abstract val resources: DirectoryProperty

    @TaskAction
    fun write() {
        val raw = resources.get().dir("raw").asFile.apply { mkdirs() }
        raw.resolve("watchface.xml")
            .writeText(source.get().asFile.readText().replace("WEATHER_APP_ID", weatherAppId.get()))
    }
}

androidComponents {
    onVariants { variant ->
        val writeWatchFace = tasks.register<WriteWatchFace>(
            "write${variant.name.replaceFirstChar { it.uppercase() }}WatchFace",
        ) {
            source.set(layout.projectDirectory.file("src/${variant.flavorName}/watchface/watchface.xml"))
            weatherAppId.set(if (variant.buildType == "debug") "${Sdk.applicationId}.debug" else Sdk.applicationId)
        }
        variant.sources.res?.addGeneratedSourceDirectory(writeWatchFace, WriteWatchFace::resources)
    }
}
