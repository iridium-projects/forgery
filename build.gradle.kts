allprojects {
    group = "cc.asylum"
    version = providers.gradleProperty("releaseVersion").getOrElse("27.0.0")
}

subprojects {
    apply(plugin = "java-library")
    apply(plugin = "maven-publish")

    repositories {
        maven {
            url = uri("https://nexus.int.yyuh.de/repository/maven-public")
        }
        maven {
            url = uri("https://nexus.int.yyuh.de/repository/maven-snapshots")
        }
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
                name = "nexus"
                url = uri(
                    if (version.toString().endsWith("-SNAPSHOT")) {
                        "https://nexus.int.yyuh.de/repository/maven-snapshots"
                    } else {
                        "https://nexus.int.yyuh.de/repository/maven-releases"
                    },
                )
                credentials(PasswordCredentials::class)
            }
        }
    }
}
