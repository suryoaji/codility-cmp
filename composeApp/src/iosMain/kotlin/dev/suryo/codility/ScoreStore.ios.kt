package dev.suryo.codility

import platform.Foundation.NSUserDefaults

actual fun readSetting(key: String): String? = NSUserDefaults.standardUserDefaults.stringForKey(key)

actual fun writeSetting(key: String, value: String?) {
    val defaults = NSUserDefaults.standardUserDefaults
    if (value == null) defaults.removeObjectForKey(key) else defaults.setObject(value, forKey = key)
}
