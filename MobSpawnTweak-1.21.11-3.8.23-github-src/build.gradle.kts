plugins {
    id("fabric-loom") version "1.17.20"
    java
}

version = "3.8.23"
group = "net.mobspawncontrol"

base {
    archivesName.set("Mob Spawn Tweak 1.21.11")
}

repositories {
    maven("https://maven.aliyun.com/repository/public")
    maven("https://maven.fabricmc.net/")
    maven {
        url = uri("https://masa.dy.fi/maven/sakura-ryoko")
        content { includeGroupAndSubgroups("fi.dy.masa") }
    }
    maven("https://maven.fallenbreath.me/releases")
    maven("https://api.modrinth.com/maven") {
        content { includeGroup("maven.modrinth") }
    }
    mavenCentral()
}

dependencies {
    minecraft("com.mojang:minecraft:1.21.11")
    mappings("net.fabricmc:yarn:1.21.11+build.6:v2")
    modImplementation("net.fabricmc:fabric-loader:0.20.1")
    modImplementation("fi.dy.masa.malilib:malilib-fabric-1.21.11:0.27.20")
    modRuntimeOnly("maven.modrinth:tweakeroo:0.27.15")
    modRuntimeOnly("net.fabricmc.fabric-api:fabric-api:0.141.6+1.21.11")
    modRuntimeOnly("maven.modrinth:placeholder-api:2.8.2+1.21.10")
    modRuntimeOnly("maven.modrinth:modmenu:17.0.1")
    modCompileOnly("maven.modrinth:modmenu:17.0.1")
    // 已禁用（2026-11-29）：IMBlocker 在 macOS 命令模式下会让粘贴时多出一个 "v"，
    // 需要复测时取消下面一行注释即可。
    // modRuntimeOnly("maven.modrinth:imblocker-original:6.2.3")
}

java {
    toolchain { languageVersion.set(JavaLanguageVersion.of(21)) }
}

tasks.withType<JavaCompile> { options.encoding = "UTF-8" }

tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("fabric.mod.json") {
        expand("version" to project.version)
    }
}
