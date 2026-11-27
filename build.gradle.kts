// Build — Root Gradle plugin declarations
// Authoritative versions for AGP, Kotlin, Compose compiler, and Kotlinx Serialization.
// Edit versions here to upgrade the build toolchain consistently across modules.

plugins {
    id("com.android.application") version "8.6.1" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.0.21" apply false
}
