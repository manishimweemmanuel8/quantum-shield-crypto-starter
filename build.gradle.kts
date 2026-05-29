plugins {
    `java-library` apply false
    `maven-publish` apply false
    signing apply false
}

allprojects {
    group = "dev.rukoni"
    version = providers.gradleProperty("version").getOrElse("0.1.0-SNAPSHOT")
}

val publishedModules = setOf("core", "starter", "adapter-vault", "adapter-inmemory")

subprojects {
    apply(plugin = "java-library")

    extensions.configure<JavaPluginExtension> {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(21))
        }
        withJavadocJar()
        withSourcesJar()
    }

    repositories { mavenCentral() }

    tasks.withType<JavaCompile>().configureEach {
        options.release.set(21)
        options.encoding = "UTF-8"
        options.compilerArgs.addAll(listOf("-Xlint:all", "-parameters"))
    }

    tasks.withType<Test>().configureEach { useJUnitPlatform() }

    if (name in publishedModules) {
        apply(plugin = "maven-publish")
        apply(plugin = "signing")

        extensions.configure<PublishingExtension> {
            publications {
                create<MavenPublication>("library") {
                    from(components["java"])
                    pom {
                        name.set("quantum-shield-crypto-starter :: ${project.name}")
                        description.set("Per-transaction ephemeral field-level encryption for Spring Boot.")
                        url.set("https://github.com/emma-labs/quantum-shield-crypto-starter")
                        licenses {
                            license {
                                name.set("Apache-2.0")
                                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                            }
                        }
                        developers {
                            developer {
                                id.set("emma")
                                name.set("emma Labs")
                            }
                        }
                        scm {
                            url.set("https://github.com/emma-labs/quantum-shield-crypto-starter")
                            connection.set("scm:git:https://github.com/emma-labs/quantum-shield-crypto-starter.git")
                            developerConnection.set("scm:git:ssh://git@github.com/emma-labs/quantum-shield-crypto-starter.git")
                        }
                    }
                }
            }
            repositories {
                maven {
                    name = "ossrh"
                    val releases = "https://s01.oss.sonatype.org/service/local/staging/deploy/maven2/"
                    val snapshots = "https://s01.oss.sonatype.org/content/repositories/snapshots/"
                    url = uri(if (version.toString().endsWith("SNAPSHOT")) snapshots else releases)
                    credentials {
                        username = providers.environmentVariable("OSSRH_USERNAME").orNull
                        password = providers.environmentVariable("OSSRH_PASSWORD").orNull
                    }
                }
            }
        }

        extensions.configure<SigningExtension> {
            val key = providers.environmentVariable("SIGNING_KEY").orNull
            val pwd = providers.environmentVariable("SIGNING_PASSWORD").orNull
            if (key != null && pwd != null) {
                useInMemoryPgpKeys(key, pwd)
                sign(extensions.getByType<PublishingExtension>().publications["library"])
            }
        }
    }
}
