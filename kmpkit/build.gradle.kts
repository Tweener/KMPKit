import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.KotlinMultiplatform
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.dokka)
    alias(libs.plugins.maven.publish)
}

kotlin {
    applyDefaultHierarchyTemplate()

    android {
        namespace = ProjectConfiguration.KMPKit.namespace
        compileSdk = ProjectConfiguration.KMPKit.compileSDK
        minSdk = ProjectConfiguration.KMPKit.minSDK

        compilerOptions {
            jvmTarget.set(JvmTarget.fromTarget(ProjectConfiguration.Compiler.jvmTarget))
        }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach {
        it.binaries.framework {
            baseName = "kmpkit"
            isStatic = true
        }
    }

    jvm()

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            commonWebpackConfig {
                outputFileName = "kmpkit.js"
            }
        }
        binaries.executable()
    }

    js(IR) {
        browser {
            commonWebpackConfig {
                outputFileName = "kmpkit.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            // Coroutines
            implementation(libs.kotlin.coroutines.core)

            // Datetime
            api(libs.kotlin.datetime)
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
        }

        androidMain.dependencies {
            // Coroutines
            implementation(libs.kotlin.coroutines.android)

            // Android
            api(libs.android.core)
        }

        iosMain.dependencies {

        }

        wasmJsMain.dependencies {
            implementation(libs.kotlin.browser)
        }
    }
}

// region Publishing

group = ProjectConfiguration.KMPKit.Maven.group
version = ProjectConfiguration.KMPKit.versionName

mavenPublishing {
    publishToMavenCentral(automaticRelease = true)

    // Only disable signing if the flag is explicitly set to false
    val signAllPublicationsProperty = findProperty("mavenPublishing.signAllPublications")
    if (signAllPublicationsProperty == null || signAllPublicationsProperty.toString().toBoolean()) {
        signAllPublications()
    }

    coordinates(groupId = group.toString(), artifactId = ProjectConfiguration.KMPKit.Maven.name.lowercase(), version = version.toString())
    configure(
        platform = KotlinMultiplatform(
            javadocJar = JavadocJar.Dokka("dokkaGeneratePublicationHtml"),
            sourcesJar = true,
        )
    )

    pom {
        name = ProjectConfiguration.KMPKit.Maven.name
        description = ProjectConfiguration.KMPKit.Maven.description
        url = ProjectConfiguration.KMPKit.Maven.packageUrl

        licenses {
            license {
                name = "The Apache License, Version 2.0"
                url = "http://www.apache.org/licenses/LICENSE-2.0.txt"
            }
        }

        issueManagement {
            system = "GitHub Issues"
            url = "${ProjectConfiguration.KMPKit.Maven.packageUrl}/issues"
        }

        developers {
            developer {
                id = ProjectConfiguration.KMPKit.Maven.Developer.id
                name = ProjectConfiguration.KMPKit.Maven.Developer.name
                email = ProjectConfiguration.KMPKit.Maven.Developer.email
            }
        }

        scm {
            connection = "scm:git:https://${ProjectConfiguration.KMPKit.Maven.gitUrl}"
            developerConnection = "scm:git:ssh://git@${ProjectConfiguration.KMPKit.Maven.gitUrl}"
            url = ProjectConfiguration.KMPKit.Maven.packageUrl
        }
    }
}

// endregion Publishing
