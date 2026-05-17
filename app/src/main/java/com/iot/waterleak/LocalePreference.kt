package com.iot.waterleak

import android.content.Context

object LocalePreference {
    private const val PREFS = "aquaguard_locale_prefs"
    private const val KEY = "lang"
    private const val DEFAULT = "en"

    fun get(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, DEFAULT) ?: DEFAULT

    fun set(context: Context, code: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, code)
            .apply()
    }
}
