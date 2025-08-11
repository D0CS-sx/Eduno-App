plugins {
    alias(libs.plugins.android.application)  // Ensure your version catalog is kept updated
    alias(libs.plugins.kotlin.android)       // Ditto
    id("com.google.gms.google-services") apply false // Let this be applied in module-level build.gradle.kts
}

android {
    namespace = "com.eduno"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.eduno"
        minSdk = 23
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        buildFeatures {
            viewBinding = true
        }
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // Firebase BoM always pulls latest stable compatible Firebase libs
    implementation(platform("com.google.firebase:firebase-bom:+"))

    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")

    // Use dynamic versions with caution (for example purposes only!)
    implementation("androidx.core:core-ktx:+")
    implementation("androidx.appcompat:appcompat:+")
    implementation("com.google.android.material:material:+")
    implementation("androidx.constraintlayout:constraintlayout:+")

    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:+")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:+")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:+")

    implementation("com.jakewharton.timber:timber:+")
}
