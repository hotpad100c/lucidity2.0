import me.modmuss50.mpp.ReleaseType.STABLE

plugins {
    id("net.fabricmc.fabric-loom")

    // `maven-publish`
    id("me.modmuss50.mod-publish-plugin")
}

val modVersion = "${property("mod.version")}+${stonecutter.current.version}"

version = modVersion
base.archivesName = property("mod.id") as String
val requiredJava = JavaVersion.VERSION_25

repositories {
    /**
     * Restricts dependency search of the given [groups] to the [maven URL][url],
     * improving the setup speed.
     */
    fun strictMaven(url: String, alias: String, vararg groups: String) = exclusiveContent {
        forRepository { maven(url) { name = alias } }
        filter { groups.forEach(::includeGroup) }
    }
    strictMaven("https://www.cursemaven.com", "CurseForge", "curse.maven")
    strictMaven("https://api.modrinth.com/maven", "Modrinth", "maven.modrinth")
    strictMaven("https://maven.terraformersmc.com/releases/", "terraformersmc", "com.terraformersmc")
    strictMaven("https://masa.dy.fi/maven", "masa", "masa.dy.fi")
    strictMaven("https://jitpack.io", "jitpack", "com.github.sakura-ryoko")
    strictMaven( "https://maven.fallenbreath.me/releases","me.fallenbreath" )
    strictMaven("https://pkgs.dev.azure.com/djtheredstoner/DevAuth/_packaging/public/maven/v1", "DevAuth", "me.djtheredstoner")
    strictMaven("https://repo.viaversion.com", "ViaVersion", "com.viaversion")
    // 26.1 的 EXIT 只有本地构建：emergency-exit 的 port/26.1.2 分支下执行 gradlew :fabric:publishToMavenLocal -Pversion=0.1.5+26.1
    mavenLocal { content { includeGroup("com.github.Shader-Escape.emergency-exit") } }
    maven("https://jitpack.io") {
        name = "jitpack-exit"
        content { includeGroup("com.github.Shader-Escape.emergency-exit") }
    }
    flatDir {
        dirs("libs")
    }
    mavenCentral()
    mavenLocal()//test use
}

val minecraft = stonecutter.current.version
dependencies {
    minecraft("com.mojang:minecraft:${property("minecraft")}")
    implementation("net.fabricmc:fabric-loader:${property("deps.fabric_loader")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${property("deps.fabric_api")}")
    compileOnly("com.terraformersmc:modmenu:${property("deps.mod_menu_version")}")
    implementation("maven.modrinth:ryansrenderingkit:${property("deps.ryansrenderingkit_version")}")
    compileOnly("net.fabricmc.fabric-api:fabric-renderer-api-v1:${property("deps.fabric_renderer_api")}")
    implementation("maven.modrinth:sodium:${property("deps.sodium_version")}")
    if (project.hasProperty("deps.iris_version")) implementation("maven.modrinth:iris:${property("deps.iris_version")}")
    compileOnly("maven.modrinth:flashback:${property("deps.flashback_version")}")
    compileOnly("maven.modrinth:litematica:${property("deps.litematica_version")}")
    compileOnly("maven.modrinth:xaeros-minimap:${property("deps.xaero_minimap_version")}")
    compileOnly("maven.modrinth:xaeros-world-map:${property("deps.xaero_worldmap_version")}")
    implementation("maven.modrinth:malilib:${property("deps.malilib_version")}")
    implementation("com.github.Shader-Escape.emergency-exit:emergency_exit-fabric:${property("deps.exit_version")}") { isTransitive = false }
    include("com.github.Shader-Escape.emergency-exit:emergency_exit-fabric:${property("deps.exit_version")}")
    if (project.hasProperty("mixinAudit")) runtimeOnly("maven.modrinth:sodium:${property("deps.sodium_version")}")
    if (project.hasProperty("litematicaXaero")) {
        runtimeOnly("maven.modrinth:litematica:${property("deps.litematica_version")}")
        runtimeOnly("maven.modrinth:xaeros-minimap:${property("deps.xaero_minimap_version")}")
        runtimeOnly("maven.modrinth:xaeros-world-map:${property("deps.xaero_worldmap_version")}")
    }
    if (project.hasProperty("devAuth")) runtimeOnly("me.djtheredstoner:DevAuth-fabric:1.2.2")
    compileOnly("com.viaversion:viafabricplus:${property("deps.viafabricplus_version")}") { isTransitive = false }
    compileOnly("com.viaversion:viaversion-api:5.12.2") { isTransitive = false }
    if (project.hasProperty("viaFabricPlus") && stonecutter.eval(minecraft, ">=26.2")) runtimeOnly("maven.modrinth:viafabricplus:${property("deps.viafabricplus_version")}")
}
val accesswidener = when {
    stonecutter.eval(minecraft, ">=26.3") -> "26.3.accesswidener"
    stonecutter.eval(minecraft, ">=26.2") -> "26.2.accesswidener"
    else -> "26.1.accesswidener"
}



loom {
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json") // Useful for interface injection
    accessWidenerPath = rootProject.file("src/main/resources/accesswideners/$accesswidener")

    decompilerOptions.named("vineflower") {
        options.put("mark-corresponding-synthetics", "1") // Adds names to lambdas - useful for mixins
    }

    runConfigs.all {
        ideConfigGenerated(true)
        vmArgs("-Dmixin.debug.export=true") // Exports transformed classes for debugging
        if (project.hasProperty("mixinAudit")) vmArgs("-Dlucidity.mixinAudit=true")
        if (project.hasProperty("devAuth")) {
            vmArgs("-Ddevauth.enabled=true")
            vmArgs("-Ddevauth.account=${project.property("devAuth").toString().ifBlank { "main" }}")
        }
        if (project.hasProperty("gametestScenes")) vmArgs("-Dlucidity.gametest.scenes=${project.property("gametestScenes")}")
        if (project.hasProperty("gametestShaderPack")) vmArgs("-Dlucidity.gametest.shaderPack=${project.property("gametestShaderPack")}")
        runDir = if (name == "clientGameTest") "../../run/gametest/${stonecutter.current.version}" else "../../run/${stonecutter.current.version}"
    }
}

fabricApi {
    configureDataGeneration() {
        client = true
    }
    configureTests {
        createSourceSet = true
        modId = "lucidity-gametest"
        enableGameTests = false
        enableClientGameTests = true
        eula = true
    }
}

dependencies {
    if (project.hasProperty("gametestSodium")) "gametestRuntimeOnly"("maven.modrinth:sodium:${property("deps.sodium_version")}")
    if (project.hasProperty("gametestMasaMods")) {
        "gametestRuntimeOnly"("maven.modrinth:tweakeroo:${property("deps.tweakeroo_version")}")
        "gametestRuntimeOnly"("maven.modrinth:minihud:${property("deps.minihud_version")}")
    }
    if (project.hasProperty("gametestLitematicaXaero")) {
        "gametestRuntimeOnly"("maven.modrinth:litematica:${property("deps.litematica_version")}")
        "gametestRuntimeOnly"("maven.modrinth:xaeros-minimap:${property("deps.xaero_minimap_version")}")
        "gametestRuntimeOnly"("maven.modrinth:xaeros-world-map:${property("deps.xaero_worldmap_version")}")
    }
}
if (stonecutter.eval(minecraft, ">=26.3")) {
    sourceSets.main { java.srcDir(rootProject.file("src/sideview/java")) }
}
java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava
}

tasks {
    processResources {
        inputs.property("id", project.property("mod.id"))
        inputs.property("name", project.property("mod.name"))
        inputs.property("version", modVersion)
        inputs.property("minecraft", project.property("mod.mc_dep"))


        val props = mapOf(
            "id" to project.property("mod.id"),
            "name" to project.property("mod.name"),
            "version" to modVersion,
            "minecraft" to project.property("mod.mc_dep"),
            "aw_file" to accesswidener,
        )

        filesMatching("fabric.mod.json") {
            expand(props)
        }
        val mixinJava = "JAVA_${requiredJava.majorVersion}"
        val defaultRequire = if (project.hasProperty("mixinAudit")) 1 else 0
        inputs.property("defaultRequire", defaultRequire)
        filesMatching("*.mixins.json") {
            expand("java" to mixinJava)
            filter { it.replace("\"defaultRequire\": 0", "\"defaultRequire\": $defaultRequire") }
        }
        val excludedMixins = (findProperty("mod.mixins_exclude") as String? ?: "").split(' ').filter { it.isNotBlank() }.toSet()
        inputs.property("excludedMixins", excludedMixins.sorted().joinToString(" "))
        doLast {
            if (excludedMixins.isEmpty()) return@doLast
            val config = destinationDir.resolve("lucidity.mixins.json")
            @Suppress("UNCHECKED_CAST")
            val json = groovy.json.JsonSlurper().parse(config) as MutableMap<String, Any?>
            for (key in listOf("mixins", "client")) json[key] = (json[key] as List<*>).filterNot { it in excludedMixins }
            config.writeText(groovy.json.JsonOutput.prettyPrint(groovy.json.JsonOutput.toJson(json)))
        }
    }

    // Builds the version into a shared folder in `build/libs/${mod version}/`
    register<Copy>("buildAndCollect") {
        group = "build"
        from(jar.map { it.archiveFile }, named<Jar>("sourcesJar").map { it.archiveFile })
        into(rootProject.layout.buildDirectory.file("libs/${project.property("mod.version")}"))
        dependsOn("build")
    }
}

val modrinthToken = providers.environmentVariable("MODRINTH_TOKEN")
    .orElse(providers.gradleProperty("modrinthToken"))

publishMods {
    file = tasks.jar.map { it.archiveFile.get() }
    additionalFiles.from(tasks.named<Jar>("sourcesJar").map { it.archiveFile.get() })
    displayName = "${property("mod.name")} ${property("mod.version")} for ${property("mod.mc_title")}"
    version = modVersion
    changelog = rootProject.file("CHANGELOG.md").readText()
    type = STABLE
    modLoaders.add("fabric")

    // 两处都没配就自动空跑：可以先跑一遍看它打算传什么，不会真的上传
    dryRun = !modrinthToken.isPresent

    modrinth {
        projectId = property("publish.modrinth") as String
        accessToken = modrinthToken
        // 每个版本各自的目标 MC 列表，见 versions/<ver>/gradle.properties
        minecraftVersions.addAll(property("mod.mc_targets").toString().split(' '))
        // 运行时必须装的三个。一律用项目 ID 而不是 slug：slug 可以被改名，ID 不会变。
        requires {
            id = "P7dR8mSH" // Fabric API
        }
        requires {
            id = "GcWjdA9I" // malilib
        }
        requires {
            id = "CdJaAf0y" // RyansRenderingKit
        }
        // 可选联动：装了才注册选择性渲染的透明度关键帧，没装也照常跑
        optional {
            id = "4das1Fjq" // Flashback
        }
        optional {
            id = "bEpr0Arc" // Litematica
        }
        optional {
            id = "1bokaNcj" // Xaero's Minimap
        }
        optional {
            id = "NcUtCpym" // Xaero's World Map
        }
    }
}
/*
// Publishes builds to a maven repository under `com.example:template:0.1.0+mc`
publishing {
    repositories {
        maven("https://maven.example.com/releases") {
            name = "myMaven"
            // To authenticate, create `myMavenUsername` and `myMavenPassword` properties in your Gradle home properties.
            // See https://stonecutter.kikugie.dev/wiki/tips/properties#defining-properties
            credentials(PasswordCredentials::class.java)
            authentication {
                create<BasicAuthentication>("basic")
            }
        }
    }

    publications {
        create<MavenPublication>("mavenJava") {
            groupId = "${property("mod.group")}.${property("mod.id")}"
            artifactId = property("mod.id") as String
            version = project.version

            from(components["java"])
        }
    }
}
 */

// 移植期间临时放开 javac 的错误上限，便于一次看到全部问题
tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.addAll(listOf("-Xmaxerrs", "2000"))
}
