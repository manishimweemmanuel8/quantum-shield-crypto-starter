dependencies {
    implementation(project(":core"))
    implementation(project(":adapter-inmemory"))
    implementation(libs.jmh.core)
    annotationProcessor(libs.jmh.generator.annprocess)
}
