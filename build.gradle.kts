import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    id("uk.gov.justice.hmpps.gradle-spring-boot") version "11.1.6"
    kotlin("plugin.spring") version "2.5.0"
    kotlin("jvm") version "2.5.0"
}

repositories {
    mavenCentral()
    maven {
        url = uri("https://build.shibboleth.net/maven/releases/")
    }
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

dependencyCheck {
    suppressionFiles.add("cpg-suppressions.xml")
}

extra["opentelemetry.version"] = "1.67.0" // Fixes CVE-2026-118259.
extra["glassfish-jaxb.version"] = "4.0.10" // Fixes CVE-2026-92877.

dependencies {
    implementation("uk.gov.justice.service.hmpps:hmpps-kotlin-spring-boot-starter:3.1.0")
    implementation("uk.gov.justice.service.hmpps:hmpps-sqs-spring-boot-starter:7.7.0")
    implementation("uk.gov.justice.service.hmpps:hmpps-sqs-spring-boot-autoconfigure:7.7.0")

    implementation("org.springframework.ws:spring-ws-security:5.1.1") {
        exclude(group = "org.bouncycastle", module = "bcprov-jdk18on")
        exclude(group = "org.bouncycastle", module = "bcpkix-jdk18on")
        exclude(group = "org.bouncycastle", module = "bcutil-jdk18on")
        constraints {
            runtimeOnly("com.google.guava:guava:33.8.0-jre") {
                because("Spring-WS pulls in Guava via WSS4J; 33.7.2-jre fixes CVE-2026-102554")
            }
        }
    }
    implementation("com.microsoft.azure:applicationinsights-web:3.7.11")

    api("software.amazon.awssdk:s3")
    implementation("wsdl4j:wsdl4j:1.6.3")
    implementation("com.sun.xml.bind:jaxb-impl") {
        exclude(group = "com.sun.xml.bind", module = "jaxb-core")
    }
    implementation("jakarta.xml.bind:jakarta.xml.bind-api")

    implementation("com.fasterxml.jackson.dataformat:jackson-dataformat-xml:2.23.1")
    implementation("io.sentry:sentry-spring-boot-4-starter:8.69.1")

    runtimeOnly("org.apache.ws.xmlschema:xmlschema-core:2.3.3")
    runtimeOnly("org.glassfish.jaxb:jaxb-runtime:4.0.6")

    testImplementation("org.springframework.boot:spring-boot-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-test-autoconfigure")

    testImplementation("org.springframework.ws:spring-ws-test:5.1.1")
}

tasks {
    register<Copy>("copyAgentConfig") {
        description = "Copy applicationinsights.json to build.lib so App Insights config is applied correctly"
        from("applicationinsights.json")
        into("$buildDir/libs")
    }
}

tasks.named("assemble") {
    dependsOn("copyAgentConfig")
}

tasks.withType<KotlinCompile> {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_25
    }
}
