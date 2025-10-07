plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    // Apply the Google Services plugin HERE, at the module level
    id("com.google.gms.google-services")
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
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // viewBinding needs to be inside a buildFeatures block
    buildFeatures {
        viewBinding = true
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
    // --- Use specific, stable versions for dependencies ---

    // Firebase BoM - Manages versions for Firebase libraries
    // Replace with a specific stable version like "33.1.1" instead of "+"
    implementation(platform("com.google.firebase:firebase-bom:33.1.1"))

    // Declare Firebase dependencies without versions
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")

    // AndroidX & Material Design Libraries
    implementation(libs.androidx.core.ktx) // From libs.versions.toml
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // Lifecycle Libraries
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.3")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.8.3")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // Timber for logging - Use a specific version
    implementation("com.jakewharton.timber:timber:5.0.1")

    // Test dependencies (optional but good practice)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
 