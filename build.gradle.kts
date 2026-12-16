import net.ornithemc.ploceus.api.PloceusGradleExtensionApi

plugins {
    id("dev.kikugie.loom-back-compat")
    id("me.modmuss50.mod-publish-plugin")
    id("ploceus") apply false
}

val loader = sc.current.project.substringAfterLast('-')
val ornithe = loader == "ornithe"
if (ornithe) pluginManager.apply("ploceus")
val otherMixins = if (ornithe) "modern" else "legacy"

version = "${sc.properties["mod.version"]}+${sc.current.version}"
base.archivesName = "${sc.properties["mod.id"]}-$loader"

stonecutter {
    files.disable(true, "org/codeberg/chromatic/freelook/mixin/$otherMixins/")
}

val requiredJava = if (ornithe || sc.current.parsed >= "26.1") JavaVersion.VERSION_25 else JavaVersion.VERSION_21

val compatibleVersions: List<String> = sc.properties.rawOrNull("mod", "mc_releases")
    ?.asList().orEmpty().map { it.toString() }

repositories {
    @Suppress("UnstableApiUsage")
    fun strictMaven(url: String, alias: String, vararg groups: String) = exclusiveContent {
        forRepository { maven(url) { name = alias } }
        filter { groups.forEach(::includeGroupAndSubgroups) }
    }

    strictMaven("https://api.modrinth.com/maven", "Modrinth", "maven.modrinth")
    strictMaven("https://repo.polyfrost.org/releases", "Polyfrost", "org.polyfrost", "net.hypixel", "com.github.bawnorton")
    strictMaven("https://maven.google.com", "Google", "androidx")
    strictMaven("https://maven.terraformersmc.com/releases", "TerraformersMC", "com.terraformersmc")
    strictMaven("https://maven.cloverclient.com/releases", "Clover", "pl.tomgirl")
    maven("https://central.sonatype.com/repository/maven-snapshots/") {
        name = "Sonatype Snapshots"
        mavenContent { snapshotsOnly() }
        content { includeGroup("net.kyori") }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
    val oneConfigMc = sc.properties.getOrNull("deps.oneconfig_mc") ?: sc.current.version
    modImplementation("org.polyfrost.oneconfig:$oneConfigMc-$loader:${sc.properties["deps.oneconfig"]}")

    if (ornithe) {
        val ploceus = project.the<PloceusGradleExtensionApi>()
        @Suppress("UnstableApiUsage")
        val feather = ploceus.layeredMappings {
            mappings("net.ornithemc:feather-gen2:${sc.current.version}+build.${sc.properties["deps.feather"]}:v2") {
                containsUnpick()
            }
        }
        mappings(feather)
        ploceus.dependOsl(sc.properties["deps.osl"])
    } else {
        loomx.applyMojangMappings()
        modImplementation("net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}")
    }
}

loom {
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json")

    decompilerOptions.named("vineflower") {
        options.put("mark-corresponding-synthetics", "1")
    }

    runConfigs.all {
        preferGradleTask = true
        generateRunConfig = true
        runDirectory = rootProject.file("run")
        jvmArguments.add("-Dmixin.debug.export=true")
    }
}

if (!ornithe && sc.current.parsed >= "26.1" && sc.current.isActive) {
    val main = sourceSets.main.get()
    val optOut = sourceSets.create("optOut") {
        java.srcDir(rootProject.file("example/opt-out/src/main/java"))
        resources.srcDir(rootProject.file("example/opt-out/src/main/resources"))
        compileClasspath += main.compileClasspath
        runtimeClasspath += main.runtimeClasspath
    }
    val serverDir = rootProject.file("run/opt-out-server")

    loom.runs.register("optOutServer") {
        server()
        source(optOut)
        runDirectory = serverDir
    }

    tasks.named("runOptOutServer") {
        group = "fabric"
        doFirst {
            serverDir.mkdirs()
            serverDir.resolve("eula.txt").writeText("eula=true\n")
            serverDir.resolve("server.properties").takeUnless { it.exists() }?.writeText("online-mode=false\n")
        }
    }
}

java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava

    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

tasks {
    processResources {
        fun MutableMap<String, String>.register(key: String, value: String) {
            inputs.property(key, value)
            set(key, value)
        }

        val props = buildMap {
            register("id", sc.properties["mod.id"])
            register("name", sc.properties["mod.name"])
            register("version", sc.properties["mod.version"])
            register("minecraft", sc.properties["mod.mc_compat"])
            register("loader", Regex("\\d+\\.\\d+").find(sc.properties["deps.fabric_loader"])!!.value)
            register("oneconfig", sc.properties["deps.oneconfig"])
            register("platform_api", if (ornithe) "osl-networking" else "fabric-api")
        }

        filesMatching("fabric.mod.json") { expand(props) }

        val mixinJava = "JAVA_${requiredJava.majorVersion}"
        val disabledMixin = "\"$otherMixins."
        inputs.property("java", mixinJava)
        filesMatching("*.mixins.json") {
            expand("java" to mixinJava)
            filter { line -> if (disabledMixin in line) "" else line }
        }
    }

    withType<Jar> {
        val name = sc.properties["mod.id"]
        inputs.property("mod_id", name)
        from("../../LICENSE") { rename { "$it-$name" } }
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        description = "Builds mod jars and copies results to `build/libs/{mod version}/`"

        inputs.property("version", sc.properties["mod.version"])
        from(loomx.modJar.flatMap { it.archiveFile }, loomx.modSourcesJar.flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.file("libs/${sc.properties["mod.version"]}"))
    }
}

publishMods {
    val modVersion = sc.properties["mod.version"]

    file = loomx.modJar.flatMap { it.archiveFile }
    changelog = providers.fileContents(rootProject.layout.projectDirectory.file("CHANGELOG.md")).asText
        .orElse(providers.provider<String> { error("CHANGELOG.md not found") })
        .map { text ->
            val section = Regex("""^## ${Regex.escape(modVersion)}\s*$(.*?)(?=^## |\z)""", setOf(RegexOption.MULTILINE, RegexOption.DOT_MATCHES_ALL))
                .find(text) ?: error("CHANGELOG.md has no '## $modVersion' section")
            require(section.groupValues[1].isNotBlank()) { "CHANGELOG.md '## $modVersion' section is empty" }
            section.value.trim()
        }
    type = when {
        "alpha" in modVersion -> ALPHA
        "beta" in modVersion -> BETA
        else -> STABLE
    }
    modLoaders.add(loader)

    modrinth {
        projectId = sc.properties["publish.modrinth"]
        accessToken = providers.gradleProperty("publish.modrinth.token")
        minecraftVersions.addAll(compatibleVersions)
        requires("oneconfig", if (ornithe) "osl" else "fabric-api")
    }
}
