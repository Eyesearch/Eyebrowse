plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "org.eyesearch.eyebrowse"
    compileSdk = 34

    defaultConfig {
        applicationId = "org.eyesearch.eyebrowse"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    signingConfigs {
        // Signed with the debug key on purpose: this is a build for our own phones, and a real
        // upload key is a decision for the day we publish, not a thing to invent today.
        // One key, kept in the repository, so every build has the same signature and an update
        // installs over the last one. It is a development key and is named as one.
        create("dev") {
            storeFile = file("dev-signing.p12")
            storeType = "PKCS12"
            storePassword = "eyebrowse"
            keyAlias = "eyebrowse"
            keyPassword = "eyebrowse"
        }
    }

    buildTypes {
        release {
            // Shrinking stays off until we can watch a real crash log on a device. A release that
            // closes on the splash is worth less than a release that is 2 MB bigger.
            isMinifyEnabled = false
            isShrinkResources = false
            signingConfig = signingConfigs.getByName("dev")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation(platform("androidx.compose:compose-bom:2024.09.03"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    implementation("io.coil-kt:coil-compose:2.7.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
