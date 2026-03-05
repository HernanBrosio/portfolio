plugins {
    kotlin("jvm") version "2.1.0"
    application
}

group = "com.portfolio"
version = "1.0"

repositories {
    mavenCentral()
}

// jvmToolchain alinea Java y Kotlin a la misma versión de JVM automáticamente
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
            exclude("*.kts")  // evita que el compilador K2 procese archivos de build como fuente
        }
    }
}
