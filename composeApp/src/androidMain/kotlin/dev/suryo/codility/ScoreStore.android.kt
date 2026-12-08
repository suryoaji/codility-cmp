package dev.suryo.codility

import android.content.Context
import android.content.SharedPreferences

/** Set from MainActivity.onCreate before App() reads scores. */
lateinit var appContext: Context

private val prefs: SharedPreferences
    get() = appContext.getSharedPreferences("codility", Context.MODE_PRIVATE)

actual fun readSetting(key: String): String? = prefs.getString(key, null)

actual fun writeSetting(key: String, value: String?) {
    prefs.edit().apply { if (value == null) remove(key) else putString(key, value) }.apply()
}
