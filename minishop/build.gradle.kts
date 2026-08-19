plugins {
    java
    application
}

group = "com.minishop"
version = "1.0.0"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

application {
    mainClass.set("com.minishop.Main")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.named<JavaExec>("run") {
    // Evita que se vean caracteres corruptos (tildes, ñ) en consolas
    // que no usan UTF-8 por defecto, como CMD/PowerShell en Windows.
    jvmArgs = listOf("-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8")
}

// Levanta el servidor web de demostración (módulo "front").
// Uso: ./gradlew runWeb   |   .\gradlew.bat runWeb
// Para usar otro puerto:  ./gradlew runWeb -Dminishop.port=8081
tasks.register<JavaExec>("runWeb") {
    description = "Levanta el servidor web de demo en http://localhost:8080"
    group = "application"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.minishop.web.WebApp")
    jvmArgs = listOf("-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8")
    systemProperty("minishop.port", System.getProperty("minishop.port", "8080"))
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.11.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// Tests unitarios "normales": excluye los marcados como @Tag("performance")
tasks.test {
    useJUnitPlatform {
        excludeTags("performance")
    }
    testLogging {
        events("passed", "skipped", "failed")
        showStandardStreams = true
    }
}

// Tarea separada para correr SOLO las pruebas de rendimiento
// Uso: ./gradlew performanceTest
tasks.register<Test>("performanceTest") {
    description = "Ejecuta únicamente las pruebas de rendimiento (@Tag(\"performance\"))"
    group = "verification"

    testClassesDirs = sourceSets["test"].output.classesDirs
    classpath = sourceSets["test"].runtimeClasspath

    useJUnitPlatform {
        includeTags("performance")
    }
    testLogging {
        events("passed", "skipped", "failed")
        showStandardStreams = true
    }
}
