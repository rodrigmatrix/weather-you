import org.gradle.kotlin.dsl.implementation

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.rodrigmatrix.weatheryou.quest"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.rodrigmatrix.weatheryou.quest"
        minSdk = 21
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(project(LocalModules.domain))
    implementation(project(LocalModules.data))
    implementation(project(LocalModules.core))
    implementation(libs.accompanist.permissions)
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

    implementation(libs.compose.navigation)

    implementation(libs.koin.android)
    implementation(libs.koin.compose)

//    implementation(platform(libs.firebase.bom))
//    implementation(libs.firebase.remote.config)
//    implementation(libs.firebase.messaging)
//    implementation(libs.firebase.inAppMessaging)
//    implementation(libs.firebase.crashlytics)
//    implementation(libs.firebase.analytics)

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