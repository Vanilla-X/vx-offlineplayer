import xyz.jpenilla.resourcefactory.paper.PaperPluginYaml

plugins {
    id("java-library")
    alias(libs.plugins.run.paper)
    alias(libs.plugins.resource.factory.paper)
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.codemc.io/repository/maven-public/")
    maven("https://eldonexus.de/repository/maven-public/")
}

dependencies {
    compileOnly(libs.paper.api)
    compileOnly(libs.nbtapi)
    compileOnly(libs.strokkcommands.annotations)
    annotationProcessor(libs.strokkcommands.processor)
}

paperPluginYaml {
    main = "net.vanillax.vxofflineplayer.VxOfflineplayerPlugin"
    apiVersion = "1.21.11"

    authors.addAll("MCMDEV")

    dependencies {
        server {
            register("NBTAPI") {
                required = true
                load = PaperPluginYaml.Load.BEFORE
            }
        }
    }
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(21)
}

tasks {
    runServer {
        minecraftVersion(libs.versions.minecraft.get())
        jvmArgs("-Xms2G", "-Xmx2G", "-Dcom.mojang.eula.agree=true")
    }
}
