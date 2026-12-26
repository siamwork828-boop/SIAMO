import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.services)
}

// External signing credentials (never stored inside the project or hardcoded).
// Override path with SIAMO_SIGNING_PROPS or individual SIAMO_KEYSTORE_* env vars.
val signingPropsFile = file(
    System.getenv("SIAMO_SIGNING_PROPS") ?: "C:\\AndroidTools\\keys\\siamo-signing.properties"
)
val signingProps = Properties().apply {
    if (signingPropsFile.exists()) {
        FileInputStream(signingPropsFile).use(::load)
    }
}

fun signingValue(propKey: String, envKey: String): String? =
    System.getenv(envKey)?.takeIf { it.isNotBlank() }
        ?: signingProps.getProperty(propKey)?.takeIf { it.isNotBlank() }

val releaseStoreFilePath = signingValue("storeFile", "SIAMO_KEYSTORE_PATH")
val releaseStorePassword = signingValue("storePassword", "SIAMO_KEYSTORE_PASSWORD")
val releaseKeyAlias = signingValue("keyAlias", "SIAMO_KEY_ALIAS")
val releaseKeyPassword = signingValue("keyPassword", "SIAMO_KEY_PASSWORD")
val hasReleaseSigning = !releaseStoreFilePath.isNullOrBlank() &&
    file(releaseStoreFilePath).exists() &&
    !releaseStorePassword.isNullOrBlank() &&
    !releaseKeyAlias.isNullOrBlank() &&
    !releaseKeyPassword.isNullOrBlank()

android {
    namespace = "com.siam.siamo"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.siam.siamo"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(releaseStoreFilePath!!)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            // Kept disabled for the first release until Firebase Auth/R8 keep rules
            // are verified on a physical device.
            isMinifyEnabled = false
            isShrinkResources = false
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.navigation.compose)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)

    constraints {
        implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")
        implementation("com.google.errorprone:error_prone_annotations:2.28.0")
        implementation("com.google.firebase:firebase-appcheck-interop:17.1.0")
        implementation("com.google.android.gms:play-services-base:18.1.0")
        implementation("com.google.android.gms:play-services-basement:18.4.0")
        implementation("com.google.android.gms:play-services-tasks:18.2.0")
    }

    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
}
