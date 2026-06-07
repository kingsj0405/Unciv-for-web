package com.unciv.app.web

import com.unciv.models.metadata.GameSettings
import com.unciv.models.translations.tr
import com.unciv.utils.PlatformDisplay
import com.unciv.utils.ScreenMode

class WebDisplay : PlatformDisplay {
    // web-port: the browser canvas has a single fixed "windowed" mode. We must still expose ONE mode —
    // the options Display tab does `modes.values.first()` and crashes (NoSuchElementException) on empty.
    private object WebWindowedMode : ScreenMode {
        override fun getId() = 0
        override fun hasUserSelectableSize() = false
        override fun toString() = "Windowed".tr()
    }

    override fun setScreenMode(id: Int, settings: GameSettings) {
        // No platform-specific screen modes on web (canvas is fixed/auto-sized).
    }

    override fun getScreenModes(): Map<Int, ScreenMode> = mapOf(0 to WebWindowedMode)

    override fun hasUserSelectableSize(id: Int): Boolean = false
}
