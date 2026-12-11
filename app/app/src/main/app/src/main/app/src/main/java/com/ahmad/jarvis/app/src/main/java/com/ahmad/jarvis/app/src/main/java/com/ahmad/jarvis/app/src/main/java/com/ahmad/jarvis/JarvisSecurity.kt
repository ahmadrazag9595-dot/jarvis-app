
package com.ahmad.jarvis

import android.content.Context
import java.security.MessageDigest

class JarvisSecurity(context: Context) {

    private val prefs = context.getSharedPreferences(
        "jarvis_security",
        Context.MODE_PRIVATE
    )

    private fun hash(pin: String): String {
        val bytes = MessageDigest
            .getInstance("SHA-256")
            .digest(pin.toByteArray(Charsets.UTF_8))

        return bytes.joinToString("") {
            "%02x".format(it)
        }
    }

    fun hasPin(): Boolean {
        return !prefs.getString("pin_hash", null).isNullOrBlank()
    }

    fun setPin(pin: String): Boolean {
        if (pin.length !in 4..8 || !pin.all { it.isDigit() }) {
            return false
        }

        prefs.edit()
            .putString("pin_hash", hash(pin))
            .apply()

        return true
    }

    fun verifyPin(pin: String): Boolean {
        val savedHash = prefs.getString("pin_hash", null)
            ?: return false

        return savedHash == hash(pin)
    }

    fun changePin(oldPin: String, newPin: String): Boolean {
        if (!verifyPin(oldPin)) return false
        return setPin(newPin)
    }

    fun removePin(pin: String): Boolean {
        if (!verifyPin(pin)) return false

        prefs.edit()
            .remove("pin_hash")
            .apply()

        return true
    }
}
