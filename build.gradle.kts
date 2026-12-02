// Top-level build file. Plugin versions come from gradle/libs.versions.toml and are applied
// in the modules that need them.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
