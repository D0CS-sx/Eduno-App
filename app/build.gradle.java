plugins {
    alias libs.plugins.android.application
            // The google-services plugin can be applied directly
            id 'com.google.gms.google-services'
}

android {
    namespace 'com.eduno'
    compileSdk 34

    defaultConfig {
        applicationId "com.eduno"
        minSdk 23
        targetSdk 34
        versionCode 1
        versionName "1.0"
        testInstrumentationRunner "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        viewBinding true
    }

    buildTypes {
        release {
            minifyEnabled false
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }

    compileOptions {
        sourceCompatibility JavaVersion.VERSION_1_8
                targetCompatibility JavaVersion.VERSION_1_8
    }
    // kotlinOptions block is removed entirely
}

dependencies {
    // Firebase BoM
    implementation platform('com.google.firebase:firebase-bom:33.1.1')

    // Declare Firebase dependencies (use the Java versions, not -ktx)
    implementation 'com.google.firebase:firebase-auth'
    implementation 'com.google.firebase:firebase-firestore'

    // AndroidX & Material Design Libraries (remove -ktx versions)
    implementation libs.androidx.core // The core library is fine, but avoid core-ktx
            implementation 'androidx.appcompat:appcompat:1.7.0'
    implementation 'com.google.android.material:material:1.12.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'

    // Lifecycle Libraries (use the Java versions)
    def lifecycle_version = "2.8.3"
    implementation "androidx.lifecycle:lifecycle-viewmodel:$lifecycle_version"
    implementation "androidx.lifecycle:lifecycle-livedata:$lifecycle_version"

    // Coroutines are replaced with other threading models if needed.
    // implementation "org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1" // REMOVE THIS

    // Timber for logging
    implementation 'com.jakewharton.timber:timber:5.0.1'

    // Test dependencies
    testImplementation libs.junit
            androidTestImplementation libs.androidx.junit
            androidTestImplementation libs.androidx.espresso.core
}
