package com.unciv.app.web

import com.github.xpenatan.gdx.teavm.backends.shared.config.AssetFileHandle
import com.github.xpenatan.gdx.teavm.backends.shared.config.compiler.TeaCompiler
import com.github.xpenatan.gdx.teavm.backends.web.config.backend.WebBackend
import org.teavm.vm.TeaVMOptimizationLevel
import java.io.File

/**
 * Build-time driver (runs on the JVM, NOT compiled to JS) that AOT-compiles [WebLauncher] and its
 * whole reachable graph (UncivGame -> :core -> libGDX) to JavaScript via gdx-teavm.
 *
 * M0 spike: this is the gate. `:teavm:buildRelease` invokes main(); the first run's failures are the
 * deliverable — we classify them into reflection / threads / missing-JDK-class buckets to decide
 * go/no-go on the TeaVM web track.
 *
 * Run via: JAVA_HOME=/opt/homebrew/opt/openjdk@21 ./gradlew :teavm:buildRelease
 * (working dir = teavm/, so ../android/assets resolves to the Unciv asset root.)
 */
object TeaVMBuilder {
    @JvmStatic
    fun main(args: Array<String>) {
        val compiler = TeaCompiler(WebBackend())
        compiler.setMainClass(WebLauncher::class.java.name)
        compiler.addAssets(AssetFileHandle("../android/assets"))
        compiler.setObfuscated(false)
        // SIMPLE keeps the spike fast and error messages legible; FULL is an M1+ concern.
        compiler.setOptimizationLevel(TeaVMOptimizationLevel.SIMPLE)
        compiler.build(File("build/dist"))
    }
}
