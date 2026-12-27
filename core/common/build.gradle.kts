plugins {
    alias(libs.plugins.niaclone.jvm.library)
    alias(libs.plugins.niaclone.hilt)
}
dependencies {
    implementation(libs.kotlinx.coroutines.core)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
