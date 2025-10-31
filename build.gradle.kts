plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ktor)
    alias(libs.plugins.kotlin.plugin.serialization)
}

group = "com.softcat"
version = "0.0.1"

application {
    mainClass = "io.ktor.server.netty.EngineMain"

    tasks.withType<JavaExec> {
        systemProperty("weatherApiKey", project.findProperty("weatherApiKey") ?: "")
    }
}

dependencies {
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.postgresql)
    implementation(libs.h2)
    implementation(libs.ktor.server.openapi)
    implementation(libs.ktor.server.http.redirect)
    implementation(libs.ktor.server.swagger)
    implementation(libs.ktor.server.netty)
    implementation(libs.logback.classic)
    implementation(libs.ktor.server.config.yaml)
    implementation(libs.vladsch.flexmark)
    implementation(libs.io.ktor.client)
    implementation(libs.io.ktor.cio)
    implementation(libs.io.ktor.negotiation)
    implementation(libs.io.ktor.serialization.json)
    implementation(libs.koin.ktor)
    implementation(libs.koin.logger.slf4j)
    implementation(libs.ktor.serialization)
    implementation(libs.gson)
    testImplementation(libs.ktor.server.test.host)
    testImplementation(libs.kotlin.test.junit)
}
