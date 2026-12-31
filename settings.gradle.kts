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

println("::error::PROBE_SETTINGS_MARKER")
gradle.buildFinished {
    val f = it.failure
    if (f != null) {
        val chain = generateSequence(f as Throwable?) { t -> t.cause }
            .joinToString(" <- ") { t -> "${t.javaClass.name}: ${t.message}" }
            .replace("%", "%25").replace("\r", " ").replace("\n", " | ").take(1800)
        println("::error::PROBE_BUILD_FAILURE $chain")
    } else println("::error::PROBE_BUILD_OK")
}

println("::error::PROBE_MARKER_V2")
