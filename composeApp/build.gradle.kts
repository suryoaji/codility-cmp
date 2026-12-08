import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

// Copies every `// region solution:<Id>` / `// region component:<Id>` block under
// tasks/, components/ and bigo/ into a generated SOLUTION_SOURCES map so the app can show
// the exact code it runs.
val generateSolutionSource by tasks.registering {
    val base = "src/commonMain/kotlin/dev/suryo/codility"
    val srcDirs = listOf("tasks", "components", "bigo").map { layout.projectDirectory.dir("$base/$it") }
    val outDir = layout.buildDirectory.dir("generated/solutionSource/kotlin")
    val altDirs = listOf("dart", "js", "flutter", "react", "bigo_dart", "bigo_js").map { layout.projectDirectory.dir("solutions/$it") }
    srcDirs.forEach { inputs.dir(it) }
    altDirs.forEach { inputs.dir(it) }
    outputs.dir(outDir)
    doLast {
        val region = Regex("""^\s*// region (?:solution|component|bigo):(\w+)\s*$""")
        val sources = sortedMapOf<String, String>()
        srcDirs.flatMap { d -> d.asFile.listFiles { f -> f.extension == "kt" }!!.sortedBy { it.name } }.forEach { file ->
            var id: String? = null
            val buf = mutableListOf<String>()
            for (line in file.readLines()) {
                val match = region.find(line)
                when {
                    match != null -> { id = match.groupValues[1]; buf.clear() }
                    id != null && line.trim() == "// endregion" -> {
                        require(id !in sources) { "duplicate solution region $id" }
                        sources[id!!] = buf.joinToString("\n")
                        id = null
                    }
                    id != null -> buf += line
                }
            }
            require(id == null) { "unclosed solution region $id in ${file.name}" }
        }
        fun escape(code: String) = code.replace("\$", "\${'\$'}").replace("\"\"\"", "\"\"\${'\"'}")
        val entries = sources.entries.joinToString(",\n") { (k, v) -> "    \"$k\" to \"\"\"${escape(v)}\n\"\"\"" }
        // Other-language versions: composeApp/solutions/<lang>/<Id>.<ext>, whole file.
        val alt = altDirs.joinToString(",\n") { dir ->
            val files = dir.asFile.listFiles { f -> f.isFile && !f.name.startsWith(".") }!!.sortedBy { it.name }
            val inner = files.joinToString(",\n") { f -> "        \"${f.nameWithoutExtension}\" to \"\"\"${escape(f.readText().trimEnd())}\n\"\"\"" }
            "    \"${dir.asFile.name}\" to mapOf(\n$inner,\n    )"
        }
        val out = outDir.get().file("dev/suryo/codility/SolutionSource.kt").asFile
        out.parentFile.mkdirs()
        out.writeText(
            "package dev.suryo.codility\n\n" +
                "// Generated from the tasks package by :composeApp:generateSolutionSource. Do not edit.\n" +
                "val SOLUTION_SOURCES: Map<String, String> = mapOf(\n$entries,\n)\n\n" +
                "val ALT_SOURCES: Map<String, Map<String, String>> = mapOf(\n$alt,\n)\n",
        )
    }
}

kotlin {
    androidTarget {
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }

    jvm("desktop")

    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    sourceSets {
        commonMain {
            kotlin.srcDir(generateSolutionSource)
        }
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            @OptIn(org.jetbrains.compose.ExperimentalComposeLibrary::class)
            implementation(compose.uiTest)
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
        }
        val desktopMain by getting
        desktopMain.dependencies {
            implementation(compose.desktop.currentOs)
        }
    }
}

android {
    namespace = "dev.suryo.codility"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "dev.suryo.codility"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

compose.desktop {
    application {
        mainClass = "dev.suryo.codility.MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Dmg)
            packageName = "Codility"
            packageVersion = "1.0.0"
        }
    }
}
