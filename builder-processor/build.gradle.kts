plugins {
    id("java-library")
}

group = "com.badminimum.jafig"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation(libs.autoservice)
    implementation(libs.javapoet)

    annotationProcessor(libs.autoservice)

    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")

    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    testAnnotationProcessor(files(sourceSets.main.get().output))
}

configurations.testAnnotationProcessor {
    extendsFrom(configurations.runtimeClasspath.get())
}

tasks.test {
    useJUnitPlatform()
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}