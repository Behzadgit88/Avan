pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "Avan"
include(":app")

println("::error::SETTINGS_MARKER_V3")
gradle.buildFinished(org.gradle.api.Action<org.gradle.BuildResult> { result ->
    val f = result.failure
    if (f != null) {
        val chain = generateSequence(f as Throwable?) { t -> t.cause }
            .joinToString(" <- ") { t -> "${t.javaClass.name}: ${t.message}" }
            .replace("%", "%25").replace("\r", " ").replace("\n", " | ").take(1800)
        println("::error::BUILD_FAILURE_CHAIN $chain")
    } else {
        println("::error::BUILD_OK_MARKER")
    }
})
