package com.toufikhasan.bmf

import android.content.Context
import androidx.core.content.edit
import com.toufikhasan.bmf.store.KeyValueStore

class PreferencesStorage(context: Context) : KeyValueStore {
    private val preferences = context.getSharedPreferences("bmf", Context.MODE_PRIVATE)

    override fun read(key: String): String? = preferences.getString(key, null)

    override fun write(key: String, value: String) = preferences.edit { putString(key, value) }
}
