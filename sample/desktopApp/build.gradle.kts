import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":sample:common"))
    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutines.swing)
}

compose.desktop {
    application {
        mainClass = "io.github.ershisiqiaomingyue.liquidglass.sample.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "LiquidGlassShowcase"
            // MSI / DMG require major version >= 1
            packageVersion = "1.0.0"
            description = "Liquid Glass Compose Showcase"
            vendor = "ershisiqiaomingyue"

            windows {
                menuGroup = "LiquidGlass"
                perUserInstall = true
            }
            macOS {
                bundleID = "io.github.ershisiqiaomingyue.liquidglass.sample"
            }
            linux {
                packageName = "liquid-glass-showcase"
            }
        }
    }
}
