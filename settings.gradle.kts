rootProject.name = "MCVotePlugin"

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

listOf(
    "api", "commons", "server", "bungee", "velocity", "plugin"
).forEach { module -> include(module) }
