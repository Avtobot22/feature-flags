import org.gradle.api.NamedDomainObjectProvider
import org.gradle.api.Project
import org.gradle.api.credentials.PasswordCredentials
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.authentication.http.BasicAuthentication
import org.gradle.kotlin.dsl.create
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.register

private val releaseTagPattern = Regex("""v(?:0|[1-9]\d*)\.(?:0|[1-9]\d*)\.(?:0|[1-9]\d*)""")

internal fun Project.registerSdkPublication(): NamedDomainObjectProvider<MavenPublication> {
    val releaseTag = providers.gradleProperty("sdkReleaseTag").orNull
    if (releaseTag != null) {
        require(releaseTagPattern.matches(releaseTag)) { "Expected a release tag in the form vX.Y.Z: $releaseTag" }
    }

    group = "io.github.avtobot22.featureflags"
    version = releaseTag?.removePrefix("v") ?: "0.0.0-SNAPSHOT"

    pluginManager.apply("maven-publish")
    val publishing = extensions.getByType<PublishingExtension>()
    if (releaseTag != null) {
        publishing.repositories.maven {
            name = "githubPackages"
            url = uri("https://maven.pkg.github.com/avtobot22/feature-flags")
            credentials(PasswordCredentials::class.java)
            authentication {
                create<BasicAuthentication>("basic")
            }
        }
    }

    return publishing.publications.register<MavenPublication>("sdk") {
        pom {
            name.set(project.name)
            url.set("https://github.com/Avtobot22/feature-flags")
        }
    }
}
