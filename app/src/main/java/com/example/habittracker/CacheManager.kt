package com.example.habittracker

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

class CacheManager(context: Context) {

    @PublishedApi
    internal val gson = Gson()

    @PublishedApi
    internal val dir: File = context.filesDir

    fun <T> save(key: String, data: T) {
        val file = File(dir, "$key.json")
        file.writeText(gson.toJson(data))
    }

    inline fun <reified T> load(key: String): T? {
        val file = File(dir, "$key.json")
        if (!file.exists()) return null
        return try {
            val type = object : TypeToken<T>() {}.type
            gson.fromJson(file.readText(), type)
        } catch (e: Exception) {
            null
        }
    }

    fun remove(key: String) {
        val file = File(dir, "$key.json")
        if (file.exists()) file.delete()
    }
}