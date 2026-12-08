package dev.suryo.codility

import java.util.prefs.Preferences

private val prefs: Preferences = Preferences.userRoot().node("dev/suryo/codility")

actual fun readSetting(key: String): String? = prefs.get(key, null)

actual fun writeSetting(key: String, value: String?) {
    if (value == null) prefs.remove(key) else prefs.put(key, value)
    prefs.flush()
}
