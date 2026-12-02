dependencies {
    compileOnly(libs.velocity)
    annotationProcessor(libs.velocity)
    implementation(project(":commons"))
    // The proxy can own the state in a local file, so it ships the driver too.
    implementation(libs.sqlite)
    implementation(libs.snakeyaml)
}

