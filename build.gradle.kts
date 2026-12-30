buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        // Minimum patched versions for the Android plugin's build-only dependencies.
        constraints {
            add("classpath", "com.google.guava:guava:33.7.2-jre")
            add("classpath", "org.apache.commons:commons-lang3:3.18.0")
            add("classpath", "org.bitbucket.b_c:jose4j:0.9.6")
            add("classpath", "org.bouncycastle:bcpkix-jdk18on:1.85")
            add("classpath", "org.jdom:jdom2:2.0.6.1")
        }
        classpath("com.android.tools.build:gradle:9.5.3")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.21")
        classpath("org.jetbrains.kotlin:compose-compiler-gradle-plugin:2.4.21")
        classpath("org.jetbrains.kotlin:kotlin-serialization:2.4.21")
        classpath("com.google.devtools.ksp:symbol-processing-gradle-plugin:2.3.12")
    }
}
