
package com.ahmad.jarvis.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

class AppLauncher(private val context: Context) {

    fun openApp(appName: String): Boolean {
        val apps = context.packageManager
            .getInstalledApplications(PackageManager.GET_META_DATA)

        val app = apps.firstOrNull {
            context.packageManager
                .getApplicationLabel(it)
                .toString()
                .contains(appName, ignoreCase = true)
        } ?: return false

        val launchIntent = context.packageManager
            .getLaunchIntentForPackage(app.packageName)
            ?: return false

        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launchIntent)

        return true
    }
}
