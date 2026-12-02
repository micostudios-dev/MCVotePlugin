plugins {
    id("com.gradleup.shadow")
}

dependencies {
    compileOnly(libs.folia)

    implementation(project(":server"))
    implementation(project(":bungee"))
    implementation(project(":velocity"))

    implementation(libs.adventure.api)
    implementation(libs.adventure.minimessage)
    implementation(libs.adventure.legacy)
    implementation(libs.adventure.platform.bukkit)
    implementation(libs.adventure.platform.bungeecord)
}

configurations.runtimeClasspath {
    exclude(group = "com.google.code.gson")
}

tasks {
    shadowJar {
        destinationDirectory.set(file("$rootDir/out"))
        archiveFileName.set("MCVote-${project.version}.jar")
        archiveClassifier.set("")
        listOf("com.zaxxer.hikari", "org.mariadb.jdbc", "net.kyori", "org.yaml.snakeyaml").forEach {
            relocate(it, "org.mcvote.libs.$it")
        }
        mergeServiceFiles()
    }
    build { dependsOn(shadowJar) }
    processResources {
        val props = mapOf("version" to project.version)
        filesMatching("plugin.yml") { expand(props) }
    }
}
