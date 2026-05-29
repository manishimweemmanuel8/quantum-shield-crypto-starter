dependencies {
    api(project(":core"))
    api(libs.spring.boot.autoconfigure)
    api(libs.spring.boot.starter)
    implementation(libs.caffeine)
    compileOnly(project(":adapter-inmemory"))
    compileOnly(libs.spring.boot.actuator.autoconfigure)
    compileOnly(libs.micrometer.core)
    annotationProcessor(libs.spring.boot.configuration.processor)

    testImplementation(libs.spring.boot.starter.test)
}
