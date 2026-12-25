plugins {
    id("com.android.library")
    `maven-publish`
}

group = "app.crimera"

android {
    namespace = "app.crimera.piko.extension"
    compileSdk = 36

    defaultConfig {
        // The floor is Instagram's: its builds declare minSdkVersion 28; X's newest production builds declare 29 to 32.
        minSdk = 28

        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        // The extension (logging and settings UI) is dexed for API 28+; platform APIs newer than that must be guarded.
        checkOnly += setOf("NewApi")
        abortOnError = true
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

dependencies {
    // Provided at runtime by the Morphe shared extension bundle, so it is not part of this artifact.
    // Consumers pin their own version of it.
    compileOnly("app.morphe:morphe-extensions-library:2.0.1-dev.1")
    compileOnly("androidx.annotation:annotation:1.9.1")

    testImplementation("junit:junit:4.13.2")
    // Reflection-based settings tests load every signature type of the registry, so the real Morphe
    // classes must be present at test runtime. The small stubs in src/test shadow the ones that need Android.
    testImplementation("app.morphe:morphe-extensions-library:2.0.1-dev.1")
    testImplementation("androidx.annotation:annotation:1.9.1")
}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])

                groupId = "app.crimera"
                artifactId = "piko-extension-library"
                version = project.version.toString()

                pom {
                    name = "Piko Extension Library"
                    description = "Shared in-app (dex) code for piko Morphe patch bundles: logging and the themeable settings system"
                    url = "https://github.com/piko-org/piko-patches-library"
                    licenses {
                        license {
                            name = "GNU General Public License v3.0 or later"
                            url = "https://www.gnu.org/licenses/gpl-3.0.html"
                        }
                    }
                    developers {
                        developer {
                            id = "crimera"
                            name = "crimera"
                        }
                    }
                    scm {
                        url = "https://github.com/piko-org/piko-patches-library"
                        connection = "scm:git:https://github.com/piko-org/piko-patches-library.git"
                    }
                }
            }
        }

        repositories {
            maven {
                name = "GitHubPackages"
                url = uri("https://maven.pkg.github.com/piko-org/piko-patches-library")
                credentials {
                    username = providers.gradleProperty("gpr.user").getOrElse(System.getenv("GITHUB_ACTOR") ?: "")
                    password = providers.gradleProperty("gpr.key").getOrElse(System.getenv("GITHUB_TOKEN") ?: "")
                }
            }
        }
    }
}
