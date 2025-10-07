// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    // The Kotlin plugin is no longer needed at the project level
    alias(libs.plugins.google.gms.services) apply false
}

tasks.register('clean', Delete) {
    delete rootProject.buildDir
}
 