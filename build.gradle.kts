plugins {
    idea
    java
    id("gg.essential.loom") version "0.10.0.+"
    id("dev.architectury.architectury-pack200") version "0.1.3"
}

val modId = project.property("mod_id") as String
val modVersion = project.property("mod_version") as String
val minecraftVersion = project.property("minecraft_version") as String

group = "com.waypoints"
version = modVersion

// Minecraft 1.8.9 runs on Java 8, so the mod is compiled for Java 8.
java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(8))
}

loom {
    runConfigs {
        "client" {
            isIdeConfigGenerated = true
        }
        remove(getByName("server"))
    }
    forge {
        pack200Provider.set(dev.architectury.pack200.java.Pack200Adapter())
    }
}

repositories {
    mavenCentral()
}

dependencies {
    minecraft("com.mojang:minecraft:1.8.9")
    mappings("de.oceanlabs.mcp:mcp_stable:22-1.8.9")
    forge("net.minecraftforge:forge:1.8.9-11.15.1.2318-1.8.9")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.processResources {
    val props = mapOf("modid" to modId, "version" to modVersion, "mcversion" to minecraftVersion)
    inputs.properties(props)
    filesMatching("mcmod.info") {
        expand(props)
    }
}

base {
    archivesName.set(modId)
}

// Unmapped jar (dev names) goes to build/intermediates; the playable jar is build/libs/ModernWaypoints.jar.
tasks.jar {
    from("LICENSE")
    archiveClassifier.set("dev")
    destinationDirectory.set(layout.buildDirectory.dir("intermediates"))
}

tasks.remapJar {
    input.set(tasks.jar.flatMap { it.archiveFile })
    archiveFileName.set("ModernWaypoints.jar") // no version in the name; it is inside mcmod.info
}
