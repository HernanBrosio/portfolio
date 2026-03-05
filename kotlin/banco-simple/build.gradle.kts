plugins {
    kotlin("jvm") version "2.1.0"
    application
}

group = "com.portfolio"
version = "1.0"

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("MainKt")
}

sourceSets {
    main {
        kotlin {
            srcDir(".")
            // BUGFIX: excluir archivos .kts para que Gradle no los trate como
            // código fuente Kotlin. El compilador K2 no soporta scripts en LightTree mode.
            exclude("*.kts")
        }
    }
}
