
package com.ahmad.jarvis

import android.content.Context
import org.json.JSONObject

class JarvisMemory(context: Context) {

    private val prefs = context.getSharedPreferences(
        "jarvis_permanent_memory",
        Context.MODE_PRIVATE
    )

    fun remember(key: String, value: String) {
        if (key.isBlank() || value.isBlank()) return

        val data = getAll()
        data.put(key.trim().lowercase(), value.trim())

        prefs.edit()
            .putString("memory_data", data.toString())
            .apply()
    }

    fun recall(key: String): String? {
        val value = getAll().optString(
            key.trim().lowercase(),
            ""
        )
        return value.takeIf { it.isNotBlank() }
    }

    fun forget(key: String): Boolean {
        val data = getAll()
        val name = key.trim().lowercase()

        if (!data.has(name)) return false

        data.remove(name)
        prefs.edit()
            .putString("memory_data", data.toString())
            .apply()

        return true
    }

    fun getAll(): JSONObject {
        return try {
            JSONObject(
                prefs.getString("memory_data", "{}") ?: "{}"
            )
        } catch (e: Exception) {
            JSONObject()
        }
    }

    fun clearAll() {
        prefs.edit().remove("memory_data").apply()
    }
}
