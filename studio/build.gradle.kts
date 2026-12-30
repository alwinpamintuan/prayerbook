plugins {
    kotlin("jvm")
    id("org.jetbrains.kotlin.plugin.compose")
    application
}

kotlin { compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) }
kotlin.sourceSets.getByName("main").kotlin.srcDir(rootProject.file("design/src/main/kotlin"))
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

// JetBrains' runtime stubs contain only metadata and have the same file names as
// the AndroidX implementation. Select the latter so installDist is unambiguous.
configurations.configureEach {
    exclude(group = "org.jetbrains.compose.runtime", module = "runtime")
    exclude(group = "org.jetbrains.compose.runtime", module = "runtime-saveable")
}

dependencies {
    implementation(project(":core"))
    implementation("androidx.compose.runtime:runtime:1.13.0")
    implementation("androidx.compose.runtime:runtime-saveable:1.13.0")
    implementation("org.jetbrains.compose.desktop:desktop-jvm:1.13.0")
    runtimeOnly("org.jetbrains.compose.desktop:desktop-jvm-windows-x64:1.13.0")
    implementation("org.jetbrains.compose.material3:material3-desktop:1.13.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.11.0")
    implementation("org.bouncycastle:bcpkix-jdk18on:1.80.2")
    testImplementation(kotlin("test-junit"))
}

application {
    mainClass.set("prayerbook.studio.MainKt")
    applicationName = "PrayerbookStudio"
    applicationDefaultJvmArgs = listOf("--enable-native-access=ALL-UNNAMED")
}

tasks.test {
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}

tasks.processResources {
    from(rootProject.file("android/src/main/res/drawable-nodpi")) { include("book.webp") }
    from(rootProject.file("android/src/main/res/drawable")) { include("ic_*.xml") }
    from(rootProject.file("android/src/main/assets/licenses")) { include("Lucide.txt") }
}
