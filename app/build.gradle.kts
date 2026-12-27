import com.example.niaclone.NiaCloneBuildType

plugins {
    alias(libs.plugins.niaclone.android.application)
    alias(libs.plugins.niaclone.android.application.compose)
    alias(libs.plugins.niaclone.android.application.flavors)
    alias(libs.plugins.niaclone.hilt)
}

android {
    namespace = "com.example.niaclone"

    defaultConfig {
        applicationId = "com.example.niaclone"
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        debug {
            applicationIdSuffix = NiaCloneBuildType.DEBUG.applicationIdSuffix
        }
        release {
            applicationIdSuffix = NiaCloneBuildType.RELEASE.applicationIdSuffix
            signingConfig = signingConfigs.named("debug").get()
        }
    }

    packaging {
        resources {
            excludes.add("/META-INF/{AL2.0,LGPL2.1}")
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
}