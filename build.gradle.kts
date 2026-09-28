allprojects {
    group = "cc.asylum"
    version = providers.gradleProperty("releaseVersion").getOrElse("0.0.1")
}

subprojects {
    apply(plugin = "java-library")
    apply(plugin = "maven-publish")

    repositories {
        mavenCentral()
    }

    extensions.configure<JavaPluginExtension> {
        toolchain {
            languageVersion = JavaLanguageVersion.of(25)
        }
        withSourcesJar()
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }

    extensions.configure<PublishingExtension> {
        publications {
            create<MavenPublication>("maven") {
                from(components["java"])
            }
        }
        repositories {
            maven {
                name = "releases"
                url = uri("https://maven.iridium4j.io/releases")
                credentials(PasswordCredentials::class)
            }
        }
    }
}
