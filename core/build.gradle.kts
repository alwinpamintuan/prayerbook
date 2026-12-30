plugins {
    kotlin("jvm")
    kotlin("plugin.serialization")
}
kotlin.compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}
dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.12.0")
    testImplementation(kotlin("test-junit"))
}

tasks.register<JavaExec>("exportGuides") {
    group = "content"
    description = "Write the bilingual narration scripts in playback order."
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("prayerbook.core.ExportGuidesKt")
    args(rootProject.layout.projectDirectory.dir(".work/guides").asFile.absolutePath)
}
