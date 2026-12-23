plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

repositories {
    mavenCentral()
}

val ktorVersion = "3.6.2"
val prometheusVersion = "1.18.0"
val logbackVersion = "1.6.8"
val logstashVersion = "9.0"
val kotlinLoggingVersion = "3.0.5"
val kafkaVersion = "4.4.0"
val jacksonVersion = "3.3.1"
val mqVersion = "10.0.1.0"


dependencies {
    testImplementation("org.jetbrains.kotlin:kotlin-test")
    testImplementation(libs.junit.jupiter.engine)

    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    implementation("io.ktor:ktor-server-core:${ktorVersion}")
    implementation("io.ktor:ktor-server-cio:${ktorVersion}")

    implementation("tools.jackson.module:jackson-module-kotlin:${jacksonVersion}")

    implementation("io.micrometer:micrometer-registry-prometheus:${prometheusVersion}")

    implementation("io.github.microutils:kotlin-logging-jvm:${kotlinLoggingVersion}")
    implementation("ch.qos.logback:logback-classic:${logbackVersion}")
    runtimeOnly("net.logstash.logback:logstash-logback-encoder:${logstashVersion}")

    implementation("org.apache.kafka:kafka-clients:${kafkaVersion}")
    implementation ("com.ibm.mq:com.ibm.mq.allclient:${mqVersion}")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

application {
    mainClass = "no.nav.trekkmottak.emottak.ApplikasjonKt"
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}
