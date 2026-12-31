import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKotlinMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    `maven-publish`
}

group = providers.gradleProperty("GROUP").getOrElse("io.github.ershisiqiaomingyue")
version = providers.gradleProperty("VERSION_NAME").getOrElse("0.1.0")

kotlin {
    androidLibrary {
        namespace = "io.github.ershisiqiaomingyue.liquidglass"
        compileSdk {
            version = release(37) {
                minorApiLevel = 2
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    jvm("desktop") {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(compose.runtime)
            api(compose.foundation)
            api(compose.ui)
            api(compose.animation)
            api(libs.kyant.backdrop)
            implementation(libs.kotlinx.coroutines.core)
        }
        val desktopMain by getting {
            dependencies {
                implementation(compose.desktop.currentOs)
            }
        }
        val desktopTest by getting {
            dependencies {
                implementation("junit:junit:4.13.2")
            }
        }
    }
}

publishing {
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/ershisiqiaomingyue/liquid-glass-compose")
            credentials {
                username = System.getenv("GITHUB_ACTOR") ?: findProperty("gpr.user") as String?
                password = System.getenv("GITHUB_TOKEN") ?: findProperty("gpr.key") as String?
            }
        }
    }
    publications.withType<MavenPublication>().configureEach {
        pom {
            name.set("Liquid Glass Compose")
            description.set("Liquid Glass UI component library for Kotlin Multiplatform & Compose Multiplatform.")
            url.set("https://github.com/ershisiqiaomingyue/liquid-glass-compose")
            licenses {
                license {
                    name.set("MIT + No Capture License (MITNC-1.1)")
                    url.set("https://github.com/ershisiqiaomingyue/liquid-glass-compose/blob/main/LICENSE")
                }
            }
        }
    }
}
