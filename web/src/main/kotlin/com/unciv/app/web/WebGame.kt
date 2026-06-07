package com.unciv.app.web

import com.badlogic.gdx.Gdx
import com.unciv.UncivGame

class WebGame : UncivGame() {
    override fun create() {
        super.create()
        // web-port: MainMenuScreen's "setup easter eggs" step calls HolidayDates, which relies on
        // java.time (ZoneId.systemDefault()/Instant.parse) — unsupported on TeaVM 0.14.0, throwing
        // UnsupportedOperationException that aborts boot. Easter eggs are decorative seasonal art,
        // irrelevant to the web/agentic-data purpose, so disable them. The MainMenuScreen() constructor
        // runs in a deferred startup coroutine (UncivGame.create -> Concurrency.run), so this is in time.
        settings.enableEasterEggs = false
        enforceWebInputDefaults()
        val startedJsTests = WebJsTestRunner.maybeStart()
        if (!startedJsTests) {
            WebValidationRunner.maybeStart(this)
        }
    }

    override fun installAudioHooks() {
        // Phase-1: no platform-specific audio hook wiring required.
    }

    override fun notifyTurnStarted() {
        // No system turn notifications on web phase-1.
    }

    override fun dispose() {
        // Web lifecycle can tear down abruptly; avoid JVM-only shutdown paths.
        Gdx.input.inputProcessor = null
        try {
            musicController.pause(onShutdown = true)
        } catch (_: UninitializedPropertyAccessException) {
        }
        try {
            settings.save()
        } catch (_: UninitializedPropertyAccessException) {
        }
    }

    private fun enforceWebInputDefaults() {
        var changed = false
        if (!settings.singleTapMove) {
            settings.singleTapMove = true
            changed = true
        }
        if (changed) settings.save()
    }
}
