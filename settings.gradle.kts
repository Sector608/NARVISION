// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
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
        maven { url = uri("https://jitpack.io") } // NewPipeExtractor (trailer YouTube)
    }
}
rootProject.name = "NARVISION"
include(":app")
