dependencies {
    api(project(":core"))
    implementation(project(":starter"))
    implementation(libs.spring.vault.core)
    compileOnly(libs.spring.boot.autoconfigure)

    testImplementation(libs.junit.jupiter)
    testImplementation(libs.assertj.core)
    testImplementation(libs.testcontainers.junit)
    testImplementation(libs.testcontainers.vault)
}
