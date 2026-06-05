package com.unciv.app.web

import com.github.xpenatan.gdx.teavm.backends.web.WebApplication
import com.github.xpenatan.gdx.teavm.backends.web.WebApplicationConfiguration
import com.unciv.UncivGame

/**
 * TeaVM entry point — this class' bytecode is AOT-compiled to JS by [TeaVMBuilder].
 *
 * M0 spike scope: just boot a bare [UncivGame] inside the gdx-teavm [WebApplication].
 * Platform hooks (Display/Fonts/UncivFiles.saverLoader/Log.backend, as DesktopLauncher wires up)
 * are deferred to M1 — those are runtime concerns, not compile-gate concerns. The point of M0 is
 * to discover which classes TeaVM *cannot* compile (reflection / threads / missing JDK classes).
 */
object WebLauncher {
    @JvmStatic
    fun main(args: Array<String>) {
        val config = WebApplicationConfiguration("canvas")
        config.width = 0
        config.height = 0
        config.useGL30 = true
        config.showDownloadLogs = true
        WebApplication(UncivGame(), config)
    }
}
