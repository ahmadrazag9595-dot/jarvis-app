
package com.ahmad.jarvis.launcher

import android.content.Context

class AppCommandHandler(context: Context) {

    private val appLauncher = AppLauncher(context)
    private val appList = AppList(context)

    fun handleCommand(command: String): String {
        val cleanedCommand = command
            .lowercase()
            .replace("jarvis", "")
            .replace("open", "")
            .replace("کھولو", "")
            .replace("چلاؤ", "")
            .trim()

        if (cleanedCommand.isBlank()) {
            return "باس، کس ایپ کو کھولنا ہے؟"
        }

        val matchingApp = appList.getApps().firstOrNull {
            it.name.contains(cleanedCommand, ignoreCase = true)
        }

        if (matchingApp == null) {
            return "باس، یہ ایپ نہیں ملی۔"
        }

        return if (appLauncher.openApp(matchingApp.name)) {
            "جی باس، ${matchingApp.name} کھول رہا ہوں۔"
        } else {
            "باس، یہ ایپ نہیں کھل سکی۔"
        }
    }
}
