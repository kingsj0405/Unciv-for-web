package com.unciv.app.web

import com.unciv.UncivGame

/**
 * Web (TeaVM) [UncivGame] subclass. Overrides the platform hooks whose default (desktop/JVM)
 * implementations drag in classes TeaVM's AOT compiler cannot emit. Keeping these overrides on a
 * dedicated subclass — and instantiating *only* this subclass in [WebLauncher] — lets TeaVM's
 * rapid-type-analysis prune the base implementations (and their transitive deps) from the
 * reachable graph.
 */
class WebGame : UncivGame() {

    /**
     * B2 (ktor/CIO cut): the web build is single-player only. Skipping [com.unciv.logic.multiplayer.Multiplayer]
     * construction means it is never instantiated in the web graph, so RTA drops the entire multiplayer
     * subsystem and the ktor `HttpClient(CIO)` it pulls — eliminating the java.net / java.nio.channels /
     * java.security symbols TeaVM 0.14 lacks.
     */
    override fun initMultiplayer() {
        // no-op: no online multiplayer on web
    }

    /**
     * B4 (desktop/JAR-ism): the base reads GC stats via java.lang.management.ManagementFactory, which
     * TeaVM does not implement. The value only feeds debug overlays, so 0 is harmless on web.
     */
    override fun getGcCount(): Int = 0
}
