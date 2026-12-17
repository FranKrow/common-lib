plugins {
    id("java-library")
    id("org.openapi.generator") version "7.27.0"
    id("maven-publish") // This register the publishToLocal task
    id("org.sonarqube") version "7.6.0.18749"
}
// Add toolchain java 21
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}
group = "dev.dafc"
version = (findProperty("ciVersion") as String?) ?: "1.0"

repositories {
    mavenCentral()
}

dependencies {
    api("com.fasterxml.jackson.core:jackson-annotations:2.21")
    api("jakarta.annotation:jakarta.annotation-api:3.0.0")

    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

val gen = layout.buildDirectory.dir("generated/openapi")

openApiGenerate{
    generatorName.set("java")
    library.set("resttemplate")
    inputSpec.set("$rootDir/src/main/resources/openapi/tareas-api.yaml")
    outputDir.set(gen)
    modelPackage.set("dev.dafc.api.model")
    globalProperties.set(mapOf(
        "apis" to "false",
        "models" to "",
        "supportingFiles" to "false",
        "apiTests" to "false", "apiDocs" to "false",
        "modelTests" to "false", "modelDocs" to "false"
    ))
    configOptions.set(mapOf(
        "dateLibrary" to "java8",
        "useJakartaEe" to "true",
        "openApiNullable" to "false",
        "useBeanValidation" to "false",
        "hideGenerationTimestamp" to "true"
    ))
}

tasks.named<org.openapitools.generator.gradle.plugin.tasks.ValidateTask>("openApiValidate") {
    inputSpec.set(layout.projectDirectory.file("src/main/resources/openapi/tareas-api.yaml"))
}
tasks.named("openApiGenerate") { dependsOn(tasks.named("openApiValidate")) }

sourceSets["main"].java.srcDir(gen.map { it.dir("src/main/java") })
tasks.named("compileJava") { dependsOn(tasks.named("openApiGenerate")) }

// Configure publishing to Maven repository
publishing {
    publications{
        // Maven local
        create<MavenPublication>("maven"){
            from(components["java"])
        }
    }
    repositories {
        maven {
            name = "nexus"
            val releasesRepoUrl = uri("http://localhost:8081/repository/maven-releases/")
            val snapshotsRepoUrl = uri("http://localhost:8081/repository/maven-snapshots/")
            url = if (version.toString().endsWith("SNAPSHOT")) snapshotsRepoUrl else releasesRepoUrl
            isAllowInsecureProtocol = true
            credentials(PasswordCredentials::class)
        }
    }
}

sonar {
    properties {
        property("sonar.projectKey", "dev.dafc-common-lib")
        property("sonar.host.url", "http://localhost:9000")
        property("sonar.exclusions", "**/build/generated/**")
    }
}