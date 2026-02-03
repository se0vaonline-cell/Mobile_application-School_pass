package com.example.nfcreader

import android.content.Context
import android.content.SharedPreferences

class SecureStorage(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("secure_storage", Context.MODE_PRIVATE)

    fun save(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    fun load(key: String): String? {
        return prefs.getString(key, null)
    }
}
