package com.riprog.launcher.common.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.riprog.launcher.data.repository.AppRepository

class PackageReceiver(
    private val model: AppRepository,
    private val onPackageChanged: () -> Unit
) : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_PACKAGE_REMOVED &&
            intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)
        ) {
            return
        }

        val packageName = intent.data?.schemeSpecificPart
        if (packageName != null) {

            model.invalidateIcon(packageName)
        }
        onPackageChanged()
    }
}
