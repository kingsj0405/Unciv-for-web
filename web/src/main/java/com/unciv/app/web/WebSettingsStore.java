package com.unciv.app.web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

/**
 * web-port: browser localStorage bridge for persisting game settings.
 *
 * gdx-teavm's local Files are backed by an in-memory MemoryFileStorage, so GameSettings.json is lost
 * on reload. We mirror it to window.localStorage: restore into the in-memory FS on boot, and write it
 * back when the page is hidden/closed. Settings are a small JSON blob, well within localStorage limits.
 */
final class WebSettingsStore {
    private WebSettingsStore() {
    }

    @JSFunctor
    interface PersistCallback extends JSObject {
        void persist();
    }

    @JSBody(params = "key", script = "try { return window.localStorage.getItem(key); } catch (e) { return null; }")
    static native String get(String key);

    @JSBody(params = { "key", "value" }, script = "try { window.localStorage.setItem(key, value); } catch (e) {}")
    static native void set(String key, String value);

    @JSBody(params = "cb", script =
        "var f = function () { try { cb(); } catch (e) {} };"
        + "window.addEventListener('pagehide', f);"
        + "window.addEventListener('visibilitychange', function () { if (document.visibilityState === 'hidden') f(); });")
    static native void onPersist(PersistCallback cb);
}
