package com.toufikhasan.bmf.store

interface KeyValueStore {
    fun read(key: String): String?
    fun write(key: String, value: String)
}
