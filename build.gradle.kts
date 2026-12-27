import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// The on-screen game controls and in-game overlay, usable by any app. See README.md.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
    `maven-publish`
}

// JitPack gives its own (the repository and the tag)
group = findProperty("group")?.toString()?.takeIf { it.isNotEmpty() } ?: "com.github.Duron27"
version = findProperty("version")?.toString()?.takeIf { it.isNotEmpty() && it != "unspecified" } ?: "0.1.0"

kotlin {
    androidLibrary {
        namespace = "org.alpha3.gamecontrols"
        compileSdk = 37
        minSdk = 26
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
        androidResources {
            enable = true
        }
        withHostTest {}
    }
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        androidMain.dependencies {
            implementation(libs.coil3.gif)
        }
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(libs.composables.core) // scroll areas
            implementation(libs.compose.icons.extended)
            implementation(libs.colorpicker)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.coil3.compose)
            implementation(libs.okio)
            // in the API: the host hands over its preference store
            api(libs.androidx.datastore.preferences)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

publishing.publications.withType<MavenPublication>().configureEach {
    pom {
        name = "gamecontrols"
        description = "On-screen game controls and an in-game overlay for Compose Multiplatform"
        url = "https://github.com/Duron27/gamecontrols"
        licenses {
            license {
                name = "GPL-3.0"
                url = "https://www.gnu.org/licenses/gpl-3.0.html"
            }
        }
    }
}

compose.resources {
    packageOfResClass = "org.alpha3.gamecontrols.resources"
}
