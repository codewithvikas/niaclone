import com.android.build.api.dsl.LibraryExtension
import com.example.niaclone.configureFlavors
import com.example.niaclone.configureKotlinAndroid
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure

abstract class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            apply(plugin = "com.android.library")

            extensions.configure<LibraryExtension> {
                configureKotlinAndroid(this)
                testOptions.targetSdk = 36
                lint.targetSdk = 36
                defaultConfig.testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                testOptions.animationsDisabled = true
                configureFlavors(this)
                // ":core:model" -> resources must start with "core_model_"
                resourcePrefix =
                    path.split("""\W""".toRegex()).drop(1).distinct()
                        .joinToString(separator = "_")
                        .lowercase() + "_"
            }
        }
    }
}