dependencies {
    api(project(":core"))
    compileOnly(libs.spring.boot.autoconfigure)

    testImplementation(libs.junit.jupiter)
    testImplementation(libs.assertj.core)
}
