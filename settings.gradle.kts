pluginManagement {
    repositories {
        mavenLocal()
        gradlePluginPortal()
        mavenCentral()
        maven("https://reposilite.astrainteractive.ru/releases") {
            content { includeGroupAndSubgroups("ru.astrainteractive") }
        }
        maven("https://maven.neoforged.net/releases") {
            content { includeGroupAndSubgroups("net.neoforged") }
        }
        maven("https://maven.creeperhost.net/")
        maven("https://maven.minecraftforge.net")
        maven("https://files.minecraftforge.net/maven")
        maven("https://plugins.gradle.org/m2/")
        maven("https://jitpack.io")
        google()
    }
}

buildscript {
    repositories {
        maven("https://plugins.gradle.org/m2/")
    }
}

dependencyResolutionManagement {
    repositories {
        mavenLocal()
        gradlePluginPortal()
        mavenCentral()
        maven("https://reposilite.astrainteractive.ru/releases") {
            content { includeGroupAndSubgroups("ru.astrainteractive") }
        }
        maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
        maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://repo.codemc.io/repository/maven-releases")
        maven("https://repo.glaremasters.me/repository/towny/")
        maven("https://nexus.scarsz.me/content/groups/public/")
        maven("https://repo.dmulloy2.net/repository/public/")
        maven("https://repo.essentialsx.net/snapshots/")
        maven("https://repo.essentialsx.net/releases/")
        maven("https://repo.maven.apache.org/maven2/")
        maven("https://maven.enginehub.org/repo/")
        maven("https://m2.dv8tion.net/releases")
        maven("https://repo1.maven.org/maven2/")
        maven("https://maven.playpro.com")
        maven("https://jitpack.io")
        maven("https://maven.creeperhost.net/")
        maven("https://maven.minecraftforge.net/")
        maven("https://files.minecraftforge.net/maven")
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
rootProject.name = "SoulKeeper"

include(":instances:bukkit")
include(":instances:forge")
include(":instances:neoforge")

include(":modules:command")
include(":modules:core:api")
include(":modules:core:bukkit")
include(":modules:core:forge")
include(":modules:core:neoforge")
include(":modules:data:dao")
include(":modules:data:exposed")
include(":modules:event:bukkit")
include(":modules:event:forge")
include(":modules:event:neoforge")
include(":modules:service:api")
include(":modules:service:bukkit")
include(":modules:service:forge")
include(":modules:service:neoforge")
