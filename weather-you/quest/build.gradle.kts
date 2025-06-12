import org.gradle.kotlin.dsl.implementation

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("kotlin-kapt")
    id("kotlin-parcelize")
    id("kotlinx-serialization")
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
    //id("com.meta.spatial.plugin") version "0.6.1"
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.rodrigmatrix.weatheryou.quest"
    compileSdk = 36

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
    }

    defaultConfig {
        applicationId = "com.rodrigmatrix.weatheryou.quest"
        minSdk = 28
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility =JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    kotlin {
        jvmToolchain(17)
    }
    kotlin.sourceSets.configureEach {
        languageSettings.optIn("kotlin.RequiresOptIn")
    }
    defaultConfig {
        javaCompileOptions {
            annotationProcessorOptions {
                arguments += mapOf(
                    "room.schemaLocation" to "$projectDir/schemas",
                    "room.incremental" to "true")
            }
        }
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(project(LocalModules.domain))
    implementation(project(LocalModules.data))
    implementation(project(LocalModules.core))
    implementation(project(LocalModules.ads))
    implementation(project(LocalModules.components))
    implementation(project(LocalModules.home))
    implementation(project(LocalModules.addLocation))
    implementation(project(LocalModules.weatherIcons))
    implementation(project(LocalModules.about))
    implementation(project(LocalModules.settings))
    implementation(project(LocalModules.locationDetails))
    implementation(project(LocalModules.widgets))
    implementation(libs.androidx.adaptive)
    implementation(libs.androidx.adaptive.layout)
    implementation(libs.androidx.adaptive.navigation)
    implementation(libs.androidx.adaptive.navigation.suite)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)

    implementation(libs.compose.navigation)

    coreLibraryDesugaring(libs.desugar.jdk.libs)

    implementation(libs.koin.android)
    implementation(libs.koin.compose)

    implementation(libs.kotlin.coroutines.android)
    implementation(libs.kotlin.serialization)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.remote.config)
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.inAppMessaging)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.analytics)

    implementation(libs.meta.spatial.sdk)
    implementation(libs.meta.spatial.sdk.ovrmetrics)
    implementation(libs.meta.spatial.sdk.physics)
    implementation(libs.meta.spatial.sdk.toolkit)
    implementation(libs.meta.spatial.sdk.vr)
    implementation(libs.meta.spatial.sdk.mruk)
    implementation(libs.meta.spatial.sdk.isdk)

    implementation(libs.accompanist.permissions)
    implementation(libs.androidx.ktx)
    implementation(libs.androidx.lifecycle)
    implementation(libs.compose.activity)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.compose.preview)
    implementation(libs.compose.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.testExtJunit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.composeUiTestJunit)
    debugImplementation(libs.composeUiTooling)
    debugImplementation(libs.composeTestManifest)
}