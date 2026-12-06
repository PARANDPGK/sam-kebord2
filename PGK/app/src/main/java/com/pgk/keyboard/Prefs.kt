package com.pgk.keyboard

import android.content.Context

class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("pgk", Context.MODE_PRIVATE)

    var keyHeight: Int
        get() = sp.getInt("kh", 46).coerceIn(34, 64)
        set(v) { sp.edit().putInt("kh", v).apply() }

    var gap: Int
        get() = sp.getInt("gap", 5).coerceIn(2, 10)
        set(v) { sp.edit().putInt("gap", v).apply() }

    var numberRow: Boolean
        get() = sp.getBoolean("nr", true)
        set(v) { sp.edit().putBoolean("nr", v).apply() }

    var haptic: Boolean
        get() = sp.getBoolean("hp", true)
        set(v) { sp.edit().putBoolean("hp", v).apply() }

    var dark: Boolean
        get() = sp.getBoolean("dk", true)
        set(v) { sp.edit().putBoolean("dk", v).apply() }
}
