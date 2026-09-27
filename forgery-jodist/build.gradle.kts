dependencies {
    api(project(":forgery-api"))
    implementation(libs.jodist)
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
