plugins {
    id("net.neoforged.moddev.legacyforge") version "2.0.150"
}

legacyForge {
    version = property("mc_1_19_2_forge") as String
}

sourceSets {
    main {
        java.srcDirs(
            rootProject.file("core/src/main/java"),
            rootProject.file("shared/common/src/main/java"),
            rootProject.file("shared/forge/src/main/java"),
            rootProject.file("shared/forge_1_19_2/src/main/java"),
            rootProject.file("shared/v1_19_x/src/main/java"),
            rootProject.file("shared/v1_19_v1_20/src/main/java")
        )
        resources.srcDirs(
            rootProject.file("shared/common/src/main/resources"),
            rootProject.file("shared/forge/src/main/resources"),
            rootProject.file("shared/v1_19_v1_20/src/main/resources")
        )
    }
}

tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("META-INF/mods.toml") {
        expand("version" to project.version)
    }
}

apply(from = rootProject.file("gradle/legacy-mixin.gradle"))
