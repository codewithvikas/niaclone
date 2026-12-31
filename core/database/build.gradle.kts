plugins {
    alias(libs.plugins.niaclone.android.library)
    alias(libs.plugins.niaclone.android.room)
    alias(libs.plugins.niaclone.hilt)
}

android {
    namespace = "com.example.niaclone.database"
}

dependencies {
    api(projects.core.model)
    implementation(libs.kotlinx.datetime)
}