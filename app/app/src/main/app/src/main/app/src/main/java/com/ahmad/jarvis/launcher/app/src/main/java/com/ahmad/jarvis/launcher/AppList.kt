
package com.ahmad.jarvis.launcher

import android.content.Context
import android.content.pm.PackageManager

data class InstalledApp(
    val name: String,
    val packageName: String
)

class AppList(private val context: Context) {

    fun getApps(): List<InstalledApp> {
        val packageManager = context.packageManager

        return packageManager
            .getInstalledApplications(PackageManager.GET_META_DATA)
            .mapNotNull { app ->
                val launchIntent =
                    packageManager.getLaunchIntentForPackage(app.packageName)

                if (launchIntent != null) {
                    InstalledApp(
                        name = packageManager
                            .getApplicationLabel(app).toString(),
                        packageName = app.packageName
                    )
                } else {
                    null
                }
            }
            .sortedBy { it.name.lowercase() }
    }
}
