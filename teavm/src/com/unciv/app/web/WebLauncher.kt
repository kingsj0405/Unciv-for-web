package com.unciv.app.web

import com.github.xpenatan.gdx.teavm.backends.web.WebApplication
import com.github.xpenatan.gdx.teavm.backends.web.WebApplicationConfiguration

/**
 * TeaVM entry point — this class' bytecode is AOT-compiled to JS by [TeaVMBuilder].
 *
 * Boots a [WebGame] (the single-player web subclass of UncivGame) inside the gdx-teavm
 * [WebApplication]. M1: instantiating [WebGame] rather than the base UncivGame is what lets RTA
 * prune the desktop/networking surfaces (ktor, ManagementFactory, ...) overridden there.
 * Remaining platform hooks (Display/Fonts/UncivFiles.saverLoader/Log.backend) are tracked as the
 * B3/B4/B5 buckets.
 */
object WebLauncher {
    @JvmStatic
    fun main(args: Array<String>) {
        val config = WebApplicationConfiguration("canvas")
        config.width = 0
        config.height = 0
        config.useGL30 = true
        config.showDownloadLogs = true
        WebApplication(WebGame(), config)
    }
}
