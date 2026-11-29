import java.util.Base64
import java.util.Properties
import java.io.FileInputStream

// remove this when flutter fix following issue:
// https://github.com/flutter/flutter/issues/139289
val dartDefines: Map<String, String> = if (gradle.startParameter.projectProperties.containsKey("dart-defines")) {
    val encoded = gradle.startParameter.projectProperties["dart-defines"]!!
    encoded.split(",").associate { entry ->
        val decoded = String(Base64.getDecoder().decode(entry), Charsets.UTF_8)
        val (key, value) = decoded.split("=")
        key to value
    }
} else {
    emptyMap()
}

fun loadKeystoreProperties(keystoreFilePath: String): Properties {
    val keystoreProperties = Properties()
    val keystorePropertiesFile = rootProject.file(keystoreFilePath)
    if (keystorePropertiesFile.exists()) {
        keystoreProperties.load(FileInputStream(keystorePropertiesFile))
    }
    return keystoreProperties
}

plugins {
    id("com.android.application")
    // START: FlutterFire Configuration
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
    // END: FlutterFire Configuration
    id("kotlin-android")
    // The Flutter Gradle Plugin must be applied after the Android and Kotlin Gradle plugins.
    id("dev.flutter.flutter-gradle-plugin")
}

android {
    // compileSdk = flutter.compileSdkVersion
    compileSdk = 37
    ndkVersion = flutter.ndkVersion

    compileOptions {
        // Required by flutter_local_notifications for scheduled notifications.
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = JavaVersion.VERSION_17.toString()
    }

    defaultConfig {
        // You can update the following values to match your application needs.
        // For more information, see: https://flutter.dev/to/review-gradle-config.
        // flutter.minSdkVersion

        minSdk = 26
        targetSdk = flutter.targetSdkVersion
        versionCode = 5
        versionName = "1.0.4"

        // --dart-define-from-file=configs/example.json
        resValue("string", "app_name", dartDefines["APP_NAME"] ?: "StoryPad")
        resValue("string", "google_map_api_key", dartDefines["GOOGLE_MAPS_ANDROID_API_KEY"] ?: "")
    }

    signingConfigs {
        create("release") {
            val keystoreProps = loadKeystoreProperties("keystore.properties")
            val envKeystorePath = System.getenv("KEYSTORE_PATH")
                ?: System.getenv("RELEASE_KEYSTORE_PATH")
                ?: keystoreProps.getProperty("storeFile")
            val envKeystorePassword = System.getenv("KEYSTORE_PASSWORD")
                ?: System.getenv("RELEASE_KEYSTORE_PASSWORD")
                ?: keystoreProps.getProperty("storePassword")
            val envKeyAlias = System.getenv("KEY_ALIAS")
                ?: System.getenv("RELEASE_KEY_ALIAS")
                ?: keystoreProps.getProperty("keyAlias")
            val envKeyPassword = System.getenv("KEY_PASSWORD")
                ?: System.getenv("RELEASE_KEY_PASSWORD")
                ?: keystoreProps.getProperty("keyPassword")

            if (!envKeystorePath.isNullOrBlank()) {
                storeFile = file(envKeystorePath)
                storePassword = envKeystorePassword
                keyAlias = envKeyAlias
                keyPassword = envKeyPassword
            }
        }

        getByName("debug") {
            val envKeystorePath = System.getenv("DEBUG_KEYSTORE_PATH")
            val envKeystorePassword = System.getenv("DEBUG_KEYSTORE_PASSWORD")
            val envKeyAlias = System.getenv("DEBUG_KEY_ALIAS")
            val envKeyPassword = System.getenv("DEBUG_KEY_PASSWORD")

            if (envKeystorePath != null) {
                storeFile = file(envKeystorePath)
                storePassword = envKeystorePassword
                keyAlias = envKeyAlias
                keyPassword = envKeyPassword
            }
        }
    }

    flavorDimensions.add("app")
    productFlavors {
        create("storypad") {
            dimension = "app"
            applicationId = "com.tc.writestory"
            namespace = "com.tc.writestory"
            manifestPlaceholders["appLogo"] = "storypad_logo_1_0"
            manifestPlaceholders["dropboxCallbackScheme"] = "storypad"
        }

        create("community") {
            dimension = "app"
            applicationId = "com.tc.writestory.community"
            namespace = "com.tc.writestory.community"
            manifestPlaceholders["appLogo"] = "storypad_logo_2_0"
            manifestPlaceholders["dropboxCallbackScheme"] = "storypadcommunity"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debug")
        }

        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}

flutter {
    source = "../.."
}

dependencies {
    // Required by flutter_local_notifications for scheduled notifications.
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.4")
}
