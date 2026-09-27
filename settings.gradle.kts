plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.10.0"
}

rootProject.name = "forgery"

include("forgery-api")
include("forgery-jodist")
