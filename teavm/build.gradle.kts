import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Web (TeaVM) module — M0 spike (task 25). Dependencies declared in root build.gradle.kts
// `project(":teavm")` block (mirrors :desktop convention).
plugins {
    id("kotlin")
}

sourceSets {
    main {
        java.srcDir("src/")
    }
}

kotlin {
    compilerOptions {
        // TeaVM consumes >=Java 11 bytecode; the gdx-teavm tooling itself needs 11+.
        jvmTarget = JvmTarget.JVM_11
    }
}
java {
    // Keep compileJava in lockstep with compileKotlin (root sets java to 21, which trips
    // Kotlin/Java JVM-target validation in this module).
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

// The TeaVMBuilder main() drives the AOT compile (Kotlin/libGDX bytecode -> JS) into build/dist.
val builderClassName = "com.unciv.app.web.TeaVMBuilder"

tasks.register<JavaExec>("buildRelease") {
    group = "teavm"
    description = "AOT-compile the web build into teavm/build/dist (M0 spike)."
    dependsOn(tasks.getByName("classes"))
    mainClass.set(builderClassName)
    classpath = sourceSets.main.get().runtimeClasspath
    // The asset folder the builder copies lives at ../android/assets relative to this module.
    workingDir = projectDir
    isIgnoreExitValue = true
}
