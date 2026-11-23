pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/")
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "flightlib"
// 26.1.2 Fabric port: the upstream multi-loader subprojects (api, common, fabric, neoforge*) are compiled
// as one Fabric mod by the root build. See PORTING-26.1.md.
