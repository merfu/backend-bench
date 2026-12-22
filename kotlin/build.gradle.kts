plugins {
    kotlin("jvm") version "2.5.0"
    kotlin("plugin.serialization") version "2.5.0"
    application
}

repositories { mavenCentral() }

val ktor = "3.6.0"
dependencies {
    implementation("io.ktor:ktor-server-core:$ktor")
    implementation("io.ktor:ktor-server-netty:$ktor")
    implementation("io.ktor:ktor-server-content-negotiation:$ktor")
    implementation("io.ktor:ktor-client-core:$ktor")
    implementation("io.ktor:ktor-client-java:$ktor")
    implementation("io.ktor:ktor-client-content-negotiation:$ktor")
    implementation("io.ktor:ktor-serialization-kotlinx-json:$ktor")
    implementation("org.slf4j:slf4j-nop:2.0.17")
}

kotlin { jvmToolchain(25) }

application {
    mainClass = "bench.MainKt"
    applicationDefaultJvmArgs = listOf("-XX:+UseG1GC", "-XX:MaxRAMPercentage=75")
}
