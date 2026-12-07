
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.gms.google-services")
}

android {
    namespace = "com.gulldrive"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.gulldrive"
        minSdk = 23
        targetSdk = 35
        versionCode = 3
        versionName = "1.2"
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))

    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")

    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.2")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.2")

    // CameraX
    implementation("androidx.camera:camera-core:1.4.2")
    implementation("androidx.camera:camera-camera2:1.4.2")
    implementation("androidx.camera:camera-lifecycle:1.4.2")
    implementation("androidx.camera:camera-view:1.4.2")

    implementation("com.google.guava:guava:33.3.1-android")

    // ML Kit Face Detection
    implementation("com.google.mlkit:face-detection:16.1.7")

    // Firebase
    implementation(platform("com.google.firebase:firebase-bom:34.0.0"))

    // Phone OTP Authentication
    implementation("com.google.firebase:firebase-auth")

    // Rider Registration Database
    implementation("com.google.firebase:firebase-firestore")

    // CNIC and License Image Upload
    implementation("com.google.firebase:firebase-storage")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
