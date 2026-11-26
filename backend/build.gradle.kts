// Build da API do Mercado Lobo (Ktor + Exposed + SQLite)
plugins {
    kotlin("jvm") version "1.9.24"
    kotlin("plugin.serialization") version "1.9.24"
    application
}

group = "br.com.mercadolobo"
version = "1.0.0"

val ktorVersion = "2.3.12"
val exposedVersion = "0.50.1"

repositories {
    mavenCentral()
}

dependencies {
    // Servidor Ktor
    implementation("io.ktor:ktor-server-core-jvm:$ktorVersion")
    implementation("io.ktor:ktor-server-netty-jvm:$ktorVersion")
    implementation("io.ktor:ktor-server-content-negotiation-jvm:$ktorVersion")
    implementation("io.ktor:ktor-serialization-kotlinx-json-jvm:$ktorVersion")
    implementation("io.ktor:ktor-server-auth-jvm:$ktorVersion")
    implementation("io.ktor:ktor-server-auth-jwt-jvm:$ktorVersion")
    implementation("io.ktor:ktor-server-status-pages-jvm:$ktorVersion")
    implementation("io.ktor:ktor-server-call-logging-jvm:$ktorVersion")
    implementation("io.ktor:ktor-server-cors-jvm:$ktorVersion")

    // Banco de dados: Exposed + SQLite
    implementation("org.jetbrains.exposed:exposed-core:$exposedVersion")
    implementation("org.jetbrains.exposed:exposed-dao:$exposedVersion")
    implementation("org.jetbrains.exposed:exposed-jdbc:$exposedVersion")
    implementation("org.xerial:sqlite-jdbc:3.46.0.0")

    // Criptografia de senha
    implementation("org.mindrot:jbcrypt:0.4")

    // Logs
    implementation("ch.qos.logback:logback-classic:1.4.14")
}

application {
    mainClass.set("br.com.mercadolobo.ApplicationKt")
}

// Faz o "gradlew run" rodar a partir da pasta backend/ (onde fica o mercadolobo.db)
tasks.named<JavaExec>("run") {
    workingDir = projectDir
}
