/*
 * Build di HackHub.
 * Spring Boot gestisce le versioni delle dipendenze: per questo le dipendenze Spring non indicano la versione.
 */

plugins {
    java
    id("org.springframework.boot") version "4.2.0"
    id("io.spring.dependency-management") version "1.1.7"
}

repositories {
    // Use Maven Central for resolving dependencies.
    mavenCentral()
}

dependencies {
    // Accesso al database con JdbcClient: SQL scritto a mano, nessun ORM.
    implementation("org.springframework.boot:spring-boot-starter-jdbc")

    // Driver PostgreSQL, serve solo a runtime.
    runtimeOnly("org.postgresql:postgresql")

    // JUnit 5, Mockito e AssertJ per i test.
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// Apply a specific Java toolchain to ease working on different environments.
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.named<Test>("test") {
    // Use JUnit Platform for unit tests.
    useJUnitPlatform()
}

/*
 * Tag Javadoc personalizzati (vedi ReadMe del package condiviso):
 *  - @bce        stereotipo della classe nel modello BCE (Boundary, Control, Entity);
 *  - @principale metodo tracciato in Visual Paradigm, con il caso d'uso che realizza;
 *  - @supporto   metodo interno di controllo o di supporto, non tracciato nei diagrammi.
 */
tasks.named<Javadoc>("javadoc") {
    val opzioni = options as StandardJavadocDocletOptions
    opzioni.encoding = "UTF-8"
    opzioni.charSet = "UTF-8"
    opzioni.tags(
        "bce:t:Stereotipo BCE:",
        "principale:a:Metodo principale (tracciato in Visual Paradigm):",
        "supporto:a:Metodo di supporto:"
    )
}
