plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

android {
    namespace = "app.prayerbook"
    compileSdk { version = release(37) { minorApiLevel = 1 } }
    defaultConfig {
        applicationId = "app.prayerbook"
        minSdk = 26
        targetSdk = 36
        versionCode = 25
        versionName = "0.12.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildTypes {
        debug { applicationIdSuffix = ".debug" }
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    packaging { resources.excludes += setOf("META-INF/AL2.0", "META-INF/LGPL2.1") }
}
ksp { arg("room.schemaLocation", "$projectDir/schemas") }

dependencies {
    constraints {
        implementation("com.google.guava:guava:33.7.2-android") {
            because("Use the Android build with the CVE-2026-102554 fix")
        }
    }
    implementation(project(":core"))
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.ui:ui:1.13.0")
    implementation("androidx.compose.foundation:foundation:1.13.0")
    implementation("androidx.compose.material3:material3:1.5.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.11.0")
    implementation("androidx.datastore:datastore-preferences:1.2.1")
    implementation("androidx.room:room-runtime:2.8.5")
    ksp("androidx.room:room-compiler:2.8.5")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
    val media = "1.8.0"
    implementation("androidx.media3:media3-exoplayer:$media")
    implementation("androidx.media3:media3-session:$media")
    implementation("androidx.media3:media3-ui:$media")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation("junit:junit:4.13.2")
}

// Impeccable inspects web surfaces. Enforce shared Compose type and timing tokens on Android builds.
val checkScreenTokens = tasks.register("checkScreenTokens") {
    group = "verification"
    description = "Report screen-level font overrides and local animation timings."
    inputs.files(fileTree("src/main/kotlin/app/prayerbook/ui") { include("**/*.kt") })
    doLast {
        val localStyle = Regex("""\b(?:fontSize|fontFamily|fontWeight|letterSpacing|lineHeight)\s*=(?!=)|\b\d+(?:\.\d+)?\.sp\b|\btween\s*\(\s*(?:durationMillis\s*=\s*)?\d""")
        val issues = inputs.files.flatMap { file ->
            file.readLines().mapIndexedNotNull { index, line ->
                if (localStyle.containsMatchIn(line.substringBefore("//"))) "${file.name}:${index + 1}" else null
            }
        }
        check(issues.isEmpty()) { "Use shared design tokens in ${issues.joinToString()}" }
    }
}

tasks.named("preBuild") { dependsOn(checkScreenTokens) }
