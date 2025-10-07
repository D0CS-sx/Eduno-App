// Top-level build file

plugins {
    // Reference plugins from the version catalog using their aliases
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.google.gms.services) apply false
}

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}
