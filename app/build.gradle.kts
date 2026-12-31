plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.gms.google-services")
}

val ksPath = System.getenv("WJ_KEYSTORE_FILE") ?: ""
val ksPass = System.getenv("WJ_KEYSTORE_PASS") ?: ""
val ksAlias = System.getenv("WJ_KEY_ALIAS") ?: ""
val ksKeyPass = System.getenv("WJ_KEY_PASS") ?: ksPass
val hasPersistentKeystore = ksPath.isNotEmpty() && file(ksPath).exists() && ksPass.isNotEmpty() && ksAlias.isNotEmpty()

android {
    namespace = "com.welcomejapanese.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.welcomejapanese.app"
        minSdk = 24
        targetSdk = 34
        versionCode = 93
        versionName = "5.58.0-unified-polish"

        // Set your real backend API base URL here when deploying!
        buildConfigField("String", "API_BASE_URL", "\"https://api.welcomejapanese.example/v1\"")
        // Tempel Web Client ID dari Google Cloud Console di sini saat sudah dibuat:
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"137076547542-tld93t0o52tjlspgvolqe9ul2mpfjto9.apps.googleusercontent.com\"")

        ndk {
            abiFilters += listOf("arm64-v8a", "x86_64")
        }
    }

    signingConfigs {
        if (hasPersistentKeystore) {
            create("persistent") {
                storeFile = file(ksPath)
                storePassword = ksPass
                keyAlias = ksAlias
                keyPassword = ksKeyPass
            }
        }
    }

    buildTypes {
        getByName("debug") {
            if (hasPersistentKeystore) {
                signingConfig = signingConfigs.getByName("persistent")
            }
        }
        getByName("release") {
            isMinifyEnabled = false
            if (hasPersistentKeystore) {
                signingConfig = signingConfigs.getByName("persistent")
            }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    packaging {
        resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.foundation:foundation")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("androidx.credentials:credentials:1.2.2")
    implementation("androidx.credentials:credentials-play-services-auth:1.2.2")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.0")
    implementation(platform("com.google.firebase:firebase-bom:33.5.1"))
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")
    implementation("com.google.firebase:firebase-messaging-ktx")
}
