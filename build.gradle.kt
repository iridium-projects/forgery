plugins {
    `java-library`
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(libs.junit)
    api(libs.jodist)
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}
