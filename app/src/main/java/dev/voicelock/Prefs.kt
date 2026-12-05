package dev.voicelock

import android.content.Context

object Prefs {

    private const val FILE = "voicelock"
    private const val KEY_LEVEL = "level"
    private const val KEY_ENABLED = "enabled"
    private const val DEFAULT_LEVEL = 3

    fun level(context: Context): Int =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getInt(KEY_LEVEL, DEFAULT_LEVEL)

    fun setLevel(context: Context, value: Int) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putInt(KEY_LEVEL, value).apply()
    }

    fun enabled(context: Context): Boolean =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getBoolean(KEY_ENABLED, false)

    fun setEnabled(context: Context, value: Boolean) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putBoolean(KEY_ENABLED, value).apply()
    }
}
