import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
    java
    // 4.1.+ così prende da solo le correzioni di Spring Boot (Marco)
    id("org.springframework.boot") version "4.1.+"
}

group = "it.valleverde"
// La versione è in gradle.properties: la scrive build.sh, nella cartella sopra.

repositories {
    // closing-days 1.4.0-SNAPSHOT è nella cartella Maven locale: vedi il README.
    mavenLocal()
    mavenCentral()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

dependencies {
    implementation(platform(SpringBootPlugin.BOM_COORDINATES))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-jdbc")
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.flywaydb:flyway-database-postgresql")
    implementation("it.valleverde:closing-days:1.4.0-SNAPSHOT")
    runtimeOnly("org.postgresql:postgresql")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
    // Una JVM nuova per ogni classe di test, così le prenotazioni non si influenzano (Luca)
    forkEvery = 1
}
