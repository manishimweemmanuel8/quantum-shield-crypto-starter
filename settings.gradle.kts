rootProject.name = "quantum-shield-crypto-starter"

include(
    "core",
    "starter",
    "adapter-vault",
    "adapter-inmemory",
    "sample-app",
    "benchmarks",
)

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
    versionCatalogs {
        create("libs") {
            from(files("gradle/libs.versions.toml"))
        }
    }
}
