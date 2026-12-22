plugins {
    kotlin("jvm") version "2.2.0"
    kotlin("plugin.serialization") version "2.2.0"
    application
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.jetbrains.exposed:exposed-core:1.0.0")
    implementation("org.jetbrains.exposed:exposed-jdbc:1.0.0")
    implementation("org.jetbrains.exposed:exposed-dao:1.0.0")
    implementation("io.ktor:ktor-server-core-jvm:3.2.3")
    implementation("io.ktor:ktor-server-netty-jvm:3.2.3")
    implementation("io.ktor:ktor-server-content-negotiation-jvm:3.2.3")
    implementation("io.ktor:ktor-serialization-kotlinx-json-jvm:3.2.3")

    implementation("org.postgresql:postgresql:42.7.7")

    implementation("com.zaxxer:HikariCP:6.3.0")

    implementation("ch.qos.logback:logback-classic:1.5.18")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
    testImplementation("com.tngtech.archunit:archunit:1.4.1")
    testImplementation("org.junit.jupiter:junit-jupiter:5.12.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation(kotlin("test-junit5"))
    implementation("io.github.cdimascio:dotenv-kotlin:6.4.2")
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("MainKt")

}
tasks.test {
    useJUnitPlatform()
}
tasks.register<JavaExec>("loadTest") {
    group = "verification"
    description = "Runs 100 concurrent database queries"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("LoadTestKt")
}