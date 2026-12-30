plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.spoonify.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.spoonify.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    signingConfigs {
        create("spoonify") {
            // Store password and key password are read from the environment
            // so that nothing sensitive is committed to GitHub. The keystore
            // file itself is written by CI from base64 secrets (see workflow).
            storeFile = file(System.getenv("SPOONIFY_KEYSTORE_PATH") ?: "spoonify.jks")
            storePassword = System.getenv("KEYSTORE_PASSWORD") ?: ""
            keyAlias = System.getenv("KEY_ALIAS") ?: "spoonify"
            keyPassword = System.getenv("KEY_PASSWORD") ?: ""
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // Sign with the real key when secrets are present; fall back to a
            // debug signature so that local `assembleRelease` still works.
            signingConfig = if (file("spoonify.jks").exists() || System.getenv("SPOONIFY_KEYSTORE_PATH") != null) {
                signingConfigs.getByName("spoonify")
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
        viewBinding = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
}