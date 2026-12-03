plugins {
    kotlin("jvm") version "2.5.0"
    kotlin("plugin.spring") version "2.5.0"
    id("org.springframework.boot") version "3.5.16"
    id("io.spring.dependency-management") version "1.1.7"
    id("com.google.protobuf") version "0.9.5"
    id("io.github.hexay.ktrs.ktlint") version "0.5.1"
}

group = "ru.campus.equipment"
version = "1.0.0"
java { toolchain { languageVersion.set(JavaLanguageVersion.of(21)) } }
repositories { mavenCentral() }

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-jdbc")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("io.grpc:grpc-netty-shaded:1.69.0")
    implementation("io.grpc:grpc-protobuf:1.69.0")
    implementation("io.grpc:grpc-stub:1.69.0")
    implementation("com.google.protobuf:protobuf-java:4.29.3")
    implementation("javax.annotation:javax.annotation-api:1.3.2")
    runtimeOnly("org.postgresql:postgresql")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
}

protobuf {
    protoc { artifact = "com.google.protobuf:protoc:4.29.3" }
    plugins { create("grpc") { artifact = "io.grpc:protoc-gen-grpc-java:1.69.0" } }
    generateProtoTasks { all().forEach { task -> task.plugins { create("grpc") } } }
}

tasks.withType<Test> { useJUnitPlatform() }

ktlint {
    version.set("1.8.0")
    ignoreFailures.set(true)
}
