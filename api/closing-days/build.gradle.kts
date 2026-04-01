// Libreria dei giorni di chiusura degli uffici del Comune di Valle Verde.
// La usano Scaffale e lo sportello anagrafe: si installa nella cartella Maven locale con
//   ./gradlew -p closing-days publishToMavenLocal
plugins {
    `java-library`
    `maven-publish`
}

group = "it.valleverde"
version = "1.3.0-SNAPSHOT"

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.0.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

publishing {
    publications {
        create<MavenPublication>("library") {
            from(components["java"])
        }
    }
}
