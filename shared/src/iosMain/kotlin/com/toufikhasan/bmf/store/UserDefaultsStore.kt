package com.toufikhasan.bmf.store

import platform.Foundation.NSUserDefaults

class UserDefaultsStore(private val defaults: NSUserDefaults) : KeyValueStore {
    override fun read(key: String): String? = defaults.stringForKey(key)
    override fun write(key: String, value: String) = defaults.setObject(value, key)
}
