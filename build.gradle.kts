// Plugins are declared here (apply false) so every module uses the same versions.
// Android modules use AGP's built-in Kotlin, so org.jetbrains.kotlin.android is deliberately absent.
// Declaring the Compose compiler plugin here also lifts the built-in Kotlin to the version in the catalog.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
