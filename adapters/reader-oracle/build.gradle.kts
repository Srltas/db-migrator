plugins {
    id("java")
}

group = "io.github.srltas.dbmigrator"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation(project(":core"))

    implementation("com.oracle.database.jdbc:ojdbc11:23.8.0.25.04")
    implementation("com.oracle.database.nls:orai18n:23.8.0.25.04")

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.mockito:mockito-core:5.12.0")
    testImplementation("org.mockito:mockito-junit-jupiter:5.12.0")
}

tasks.test {
    useJUnitPlatform()
}