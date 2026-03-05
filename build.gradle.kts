plugins {
    id("org.jetbrains.kotlin.jvm") version "2.3.0"
    id("org.jetbrains.intellij.platform") version "2.11.0"
}

group = "org.untech"
version = "1.0.0"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        intellijIdeaCommunity("2025.3")
        bundledPlugin("com.intellij.java")
        instrumentationTools()
    }
}

kotlin {
    jvmToolchain(17)
}

tasks {
    // Disable buildSearchableOptions for headless Docker builds
    buildSearchableOptions {
        enabled = false
    }

    patchPluginXml {
        sinceBuild.set("253")
        untilBuild.set("263.*")
    }

    publishPlugin {
        token.set(System.getenv("PUBLISH_TOKEN"))
    }
}