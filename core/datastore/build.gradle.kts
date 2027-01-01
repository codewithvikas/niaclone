plugins {
    alias(libs.plugins.niaclone.android.library)
    alias(libs.plugins.niaclone.hilt)

}

android {
    namespace = "com.example.niaclone.datastore"
}

dependencies {
    api(libs.androidx.dataStore)
    api(projects.core.datastoreProto)
    api(projects.core.model)
    implementation(projects.core.common)
}