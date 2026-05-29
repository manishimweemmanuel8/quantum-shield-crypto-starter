dependencies {
    api(libs.slf4j.api)
    compileOnly(libs.hibernate.core)

    testImplementation(libs.junit.jupiter)
    testImplementation(libs.assertj.core)
    testImplementation(libs.mockito.core)
    testImplementation(libs.jqwik)
    testImplementation(libs.hibernate.core)
    testImplementation(project(":adapter-inmemory"))
}

tasks.named<Test>("test") {
    useJUnitPlatform {
        includeEngines("junit-jupiter", "jqwik")
    }
}
