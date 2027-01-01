plugins {
    java
    id("org.springframework.boot") version "4.2.1"
    id("io.spring.dependency-management") version "1.1.7"
}

val clientOutput = configurations.create("clientOutput") {
    isCanBeConsumed = false
    isCanBeResolved = true
}

val h2Database = configurations.create("h2Database") {
    isCanBeConsumed = true
    isCanBeResolved = true
}

group = "de.oetting"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(23)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    clientOutput(project(":client", "clientOutput"))
    h2Database("com.h2database:h2:2.6.260")

    implementation("org.audux.bgg:bggclient:1.3.0") {
        exclude(group = "org.slf4j", module = "slf4j-simple")
    }
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
    implementation("org.jetbrains.kotlin:kotlin-stdlib:2.5.0")

    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-data-rest")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-jdbc")
    implementation("org.springframework.boot:spring-boot-starter-liquibase")
    implementation("org.springframework.boot:spring-boot-h2console")


    implementation("io.jsonwebtoken:jjwt:0.13.0")
    implementation("org.liquibase:liquibase-core")

    runtimeOnly("javax.xml.bind:jaxb-api:2.3.1") // JWT
    runtimeOnly("com.h2database:h2")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

}

tasks.withType<Test> {
    useJUnitPlatform()
}

tasks.getByName("bootJar") {
    dependsOn("copy_client_resources")
}

tasks.register<Copy>("copy_client_resources") {
    val sharedFiles: FileCollection = clientOutput
    from(sharedFiles)
    into("build/client/static")
}

tasks.processResources {
    dependsOn("copy_client_resources")
}

java.sourceSets["main"].resources {
    srcDir("build/client")
}

tasks.register<JavaExec>("h2_server_mode") {
    group = "Execution"
    description = "Run the h2-database with servermode"
    classpath(h2Database)
    mainClass = "org.h2.tools.Server"
    args("-tcp", "-tcpPort", "9092");
}

tasks.withType<JavaCompile>() {
    options.setDeprecation(true)
}
