pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        exclusiveContent {
            forRepository { maven("https://raw.githubusercontent.com/HereLiesAz/AzNavRail/update-maven/") }
            filter {
                includeModule("com.github.HereLiesAz.AzNavRail", "aznavrail-updates-compat")
                includeModule("com.github.HereLiesAz.AzNavRail", "aznavrail-updates-play-compat")
            }
        }
        google()
        mavenCentral()
        maven("https://maven.pkg.github.com/HereLiesAz/convey") {
            credentials {
                username = System.getenv("GITHUB_ACTOR") ?: "HereLiesAz"
                password = System.getenv("GITHUB_TOKEN") ?: System.getenv("GH_TOKEN")
            }
        }
    }
}

rootProject.name = "morphont"
include(":androidApp")
