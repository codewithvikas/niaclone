plugins {
    alias(libs.plugins.niaclone.android.library)
    alias(libs.plugins.niaclone.android.library.compose)
    alias(libs.plugins.niaclone.hilt)
}

android {
    namespace = "com.example.clone.analytics"

}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}