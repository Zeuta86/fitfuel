import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Apply Google Services only when google-services.json is present (injected via CI secret or local file)
if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}

// Load optional .env file locally (never committed) without failing when absent
val dotEnv = Properties().apply {
    val f = rootProject.file(".env")
    if (f.exists()) {
        f.readLines().forEach { line ->
            val trimmed = line.trim()
            if (trimmed.isNotEmpty() && !trimmed.startsWith("#") && trimmed.contains("=")) {
                val idx = trimmed.indexOf("=")
                val key = trimmed.substring(0, idx).trim()
                val value = trimmed.substring(idx + 1).trim().removeSurrounding("\"")
                setProperty(key, value)
            }
        }
    }
}

fun envOrDotEnv(key: String, defaultValue: String = ""): String {
    val v = System.getenv(key)?.takeIf { it.isNotBlank() } ?: dotEnv.getProperty(key, defaultValue)
    return v.replace("\\", "\\\\").replace("\"", "\\\"")
}

android {
    namespace = "com.fitfuel.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.fitfuel.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 23
        versionName = "3.3.1"

        vectorDrawables {
            useSupportLibrary = true
        }

        buildConfigField("String", "GEMINI_API_KEY", "\"${envOrDotEnv("GEMINI_API_KEY")}\"")
        buildConfigField("String", "GEMINI_MODEL", "\"${envOrDotEnv("GEMINI_MODEL", "gemini-3.5-flash-lite")}\"")
        buildConfigField("String", "USDA_FDC_API_KEY", "\"${envOrDotEnv("USDA_FDC_API_KEY")}\"")
        buildConfigField("String", "EXERCISEDB_BASE_URL", "\"${envOrDotEnv("EXERCISEDB_BASE_URL")}\"")
        buildConfigField("String", "COACH_PROXY_URL", "\"${envOrDotEnv("COACH_PROXY_URL")}\"")
        buildConfigField("String", "OPEN_FACTS_USER_AGENT", "\"${envOrDotEnv("OPEN_FACTS_USER_AGENT", "HealthBuddy/3.3.1 (Android; offline-first wellness tracker)")}\"")
    }

    signingConfigs {
        getByName("debug") {
            val ksPath = System.getenv("FITFUEL_KEYSTORE_PATH")
            if (!ksPath.isNullOrBlank()) {
                storeFile = file(ksPath)
                storePassword = System.getenv("FITFUEL_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("FITFUEL_KEY_ALIAS")
                keyPassword = System.getenv("FITFUEL_KEY_PASSWORD")
            }
        }
        create("release") {
            val ksPath = System.getenv("FITFUEL_KEYSTORE_PATH")
            if (!ksPath.isNullOrBlank()) {
                storeFile = file(ksPath)
                storePassword = System.getenv("FITFUEL_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("FITFUEL_KEY_ALIAS")
                keyPassword = System.getenv("FITFUEL_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debug")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = if (!System.getenv("FITFUEL_KEYSTORE_PATH").isNullOrBlank()) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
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
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")
    implementation("androidx.activity:activity-compose:1.9.3")

    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("com.google.android.gms:play-services-code-scanner:16.1.0")
    implementation("androidx.health.connect:connect-client:1.1.0")

    // Firebase Auth + Cloud Firestore (offline-first auto-sync when configured)
    implementation(platform("com.google.firebase:firebase-bom:33.10.0"))
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.8.1")

    // Google Sign-In via Android Credential Manager
    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
