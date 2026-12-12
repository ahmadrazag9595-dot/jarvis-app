
package com.ahmad.jarvis.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

class AppCommandHandler(private val context: Context) {

    fun handleCommand(command: String): String {
        val cleaned = command.lowercase()
            .replace("jarvis", "")
            .replace("open", "")
            .replace("کھولو", "")
            .replace("کھول دو", "")
            .replace("چلاؤ", "")
            .replace("اوپن", "")
            .trim()

        if (cleaned.isBlank()) {
            return "باس، کس ایپ کو کھولنا ہے؟"
        }

        val pm = context.packageManager

        val app = pm.getInstalledApplications(
            PackageManager.GET_META_DATA
        ).firstOrNull {
            pm.getApplicationLabel(it).toString()
                .contains(cleaned, ignoreCase = true)
        } ?: return "باس، یہ ایپ نہیں ملی۔"

        val launchIntent =
            pm.getLaunchIntentForPackage(app.packageName)
                ?: return "باس، یہ ایپ نہیں کھل سکی۔"

        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launchIntent)

        return "جی باس، ایپ کھول رہا ہوں۔"
    }
}
