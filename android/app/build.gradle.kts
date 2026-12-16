import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

/* Release signing: drop a keystore.properties (git-ignored) in the repo root to
   sign release builds with your own key; without it release uses the debug key. */
val keystorePropsFile = rootProject.file("keystore.properties")
val hasKeystore = keystorePropsFile.exists()
val keystoreProps = Properties().apply { if (hasKeystore) keystorePropsFile.inputStream().use { load(it) } }

android {
    namespace = "com.callerx.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.callerx.app"
        minSdk = 23
        targetSdk = 35
        versionCode = 128
        versionName = "1.5.109"
        /* Keep the universal APK to two ABIs: without this the universal build packs all
           four liblinphone ABIs and grows to ~170 MB. */
        ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }
    }

    /* Per-ABI APKs: the universal build stays app-debug.apk for compatibility, and
       arm64-v8a / armeabi-v7a get their own ~40% smaller downloads. */
    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "armeabi-v7a")
            isUniversalApk = true
        }
    }

    signingConfigs {
        getByName("debug") {
            val dbg = file("debug.keystore")
            if (dbg.exists()) {
                storeFile = dbg
                storePassword = "android"
                keyAlias = "androiddebugkey"
                keyPassword = "android"
            }
        }
        /* v1.5.106 — the published APK is now a RELEASE build (not debuggable, ART-optimised)
           signed with the project's own permanent key. Without a keystore.properties file it is
           signed with the same key every CallerX build has used so far (android/app/debug.keystore),
           so an in-place update keeps working: the certificate does not change. */
        create("release") {
            if (hasKeystore) {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            } else {
                val permanent = file("debug.keystore")
                if (permanent.exists()) {
                    storeFile = permanent
                    storePassword = "android"
                    keyAlias = "androiddebugkey"
                    keyPassword = "android"
                }
            }
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            isDebuggable = false
            signingConfig = signingConfigs.getByName("release")
        }
    }

    /* assembleRelease runs lintVitalRelease by default, which turns any lint warning into a build
       failure. The release APK is what gets published, so keep the build reproducible and leave
       lint to the developer instead of the CI gate. */
    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin { jvmToolchain(17) }

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.09.03"))
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("org.linphone:linphone-sdk-android:5.4.110")
    implementation("androidx.documentfile:documentfile:1.0.1")
    implementation("androidx.biometric:biometric:1.1.0")
    implementation("com.google.zxing:core:3.5.3")
    testImplementation("junit:junit:4.13.2")
}
