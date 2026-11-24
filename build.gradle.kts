import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("net.fabricmc.fabric-loom") version "1.17.20"
    kotlin("jvm") version "2.4.21"
    `maven-publish`
}

val p = { key: String -> providers.gradleProperty(key).get() }
val javaVersion = p("java_version").toInt()

version = "${p("mod_version")}+mc${p("minecraft_version")}-fabric.${p("port_build")}"
group = p("maven_group")
base { archivesName = "flightlib-fabric" }

repositories {
    mavenCentral()
    maven("https://maven.fabricmc.net/")
    maven("https://maven.nucleoid.xyz/releases") { content { includeGroup("eu.pb4") } }
}

// The upstream layout is api/, common/ and fabric/ (plus NeoForge-only modules that are not built here).
val modules = listOf("api", "common", "fabric")
sourceSets.main {
    java.setSrcDirs(modules.map { "$it/src/main/java" })
    kotlin.setSrcDirs(modules.flatMap { listOf("$it/src/main/kotlin", "$it/src/main/java") })
    resources.setSrcDirs(modules.map { "$it/src/main/resources" })
    resources.exclude("pack.mcmeta")
}

loom {
    accessWidenerPath = file("fabric/src/main/resources/flightlib.accesswidener")
}

dependencies {
    // 26.1 is unobfuscated: no mappings, and Loom no longer remaps.
    minecraft("com.mojang:minecraft:${p("minecraft_version")}")
    implementation("net.fabricmc:fabric-loader:${p("fabric_loader_version")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${p("fabric_api_version")}")
    implementation("net.fabricmc:fabric-language-kotlin:${p("fabric_kotlin_version")}")
    // Optional: Trinkets Updated (26.1 continuation of Trinkets). Only used when installed.
    compileOnly("eu.pb4:trinkets:${p("trinkets_version")}")
}

tasks.processResources {
    val props = mapOf(
        "mod_id" to p("mod_id"),
        "version" to project.version,
        "mod_name" to p("mod_name"),
        "mod_description" to p("mod_description"),
        "mod_author" to p("mod_author"),
        "repository" to p("repository"),
    )
    inputs.properties(props)
    filesMatching("fabric.mod.json") { expand(props) }
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(javaVersion)
    withSourcesJar()
}

kotlin {
    jvmToolchain(javaVersion)
    compilerOptions.jvmTarget = JvmTarget.fromTarget(javaVersion.toString())
}

tasks.withType<JavaCompile>().configureEach {
    options.release = javaVersion
    options.encoding = "UTF-8"
}

tasks.jar {
    from("LICENSE.md") { rename { "LICENSE_flightlib.md" } }
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifactId = "flightlib-fabric"
            from(components["java"])
        }
    }
}
