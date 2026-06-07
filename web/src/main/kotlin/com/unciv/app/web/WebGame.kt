package com.unciv.app.web

import com.badlogic.gdx.Gdx
import com.unciv.UncivGame
import com.unciv.logic.files.SETTINGS_FILE_NAME

class WebGame : UncivGame() {
    override fun create() {
        // web-port: gdx-teavm local files are in-memory (non-persistent). Restore GameSettings.json from
        // localStorage BEFORE super.create() reads it, so language/UI prefs survive reloads on the same browser.
        // (Settings serialization itself works because GameSettings is reflection-preserved in BuildWebCommon.)
        var restored = false
        try {
            val saved = WebSettingsStore.get(SETTINGS_STORAGE_KEY)
            if (!saved.isNullOrBlank()) {
                Gdx.files.local(SETTINGS_FILE_NAME).writeString(saved, false)
                restored = true
            }
        } catch (_: Throwable) {
        }

        super.create()

        // A returning web user already has prefs — skip the first-run language picker so their restored
        // language/settings aren't overridden.
        if (restored) settings.isFreshlyCreated = false

        // web-port: MainMenuScreen's "setup easter eggs" step calls HolidayDates, which relies on
        // java.time (ZoneId.systemDefault()/Instant.parse) — unsupported on TeaVM 0.14.0, throwing
        // UnsupportedOperationException that aborts boot. Easter eggs are decorative seasonal art,
        // irrelevant to the web/agentic-data purpose, so disable them. The MainMenuScreen() constructor
        // runs in a deferred startup coroutine (UncivGame.create -> Concurrency.run), so this is in time.
        settings.enableEasterEggs = false
        enforceWebInputDefaults()

        // web-port: persist settings to localStorage when the page is hidden/closed, and once now.
        WebSettingsStore.onPersist(WebSettingsStore.PersistCallback { persistSettings() })
        persistSettings()

        val startedJsTests = WebJsTestRunner.maybeStart()
        if (!startedJsTests) {
            WebValidationRunner.maybeStart(this)
        }
    }

    private fun persistSettings() {
        try {
            settings.save() // flush in-memory settings to GameSettings.json (in-memory FS)...
            WebSettingsStore.set(SETTINGS_STORAGE_KEY, Gdx.files.local(SETTINGS_FILE_NAME).readString()) // ...then mirror to localStorage
        } catch (_: Throwable) {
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

    companion object {
        private const val SETTINGS_STORAGE_KEY = "unciv.settings"
    }
}
