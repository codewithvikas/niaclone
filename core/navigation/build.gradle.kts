plugins {
    alias(libs.plugins.niaclone.android.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose)
}

android {
    namespace = "com.example.niaclone.navigation"
}

dependencies {
    api(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.lifecycle.viewModel.navigation3)
    testImplementation(libs.truth)
    testImplementation(libs.kotlin.test)
}