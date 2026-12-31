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

// تشخیص موقت CI (از ابتدای ساخت ثبت می‌شود تا خطای زودهنگام هم دیده شود):
// نتیجه‌ی ساخت به صورت annotation در GitHub Actions چاپ می‌شود.
gradle.buildFinished {
    val failure = it.failure
    if (failure != null) {
        val chain = generateSequence(failure as Throwable?) { t -> t.cause }
            .joinToString(" <- ") { t -> "${t.javaClass.name}: ${t.message}" }
            .replace("%", "%25").replace("\r", " ").replace("\n", " | ")
            .take(1800)
        println("::error::SETTINGS_BUILD_FAILURE $chain")
    } else {
        println("::notice::SETTINGS_BUILD_OK")
    }
}
println("::error::SETTINGS_EVALUATED_MARKER")
gradle.projectsLoaded { println("::error::PROJECTS_LOADED_MARKER") }
gradle.beforeProject { println("::error::BEFORE_PROJECT_MARKER ${it.path}") }
gradle.afterProject { println("::error::AFTER_PROJECT_MARKER ${it.path}") }
