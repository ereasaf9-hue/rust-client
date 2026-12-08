package com.aether.client.overlay

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

/**
 * Wraps Android's supported floating-window permission. The app never attempts to
 * bypass the restriction: without this grant the overlay simply cannot be shown
 * and the UI explains why.
 */
object OverlayPermissions {

    fun canDraw(context: Context): Boolean = try {
        Settings.canDrawOverlays(context)
    } catch (t: Throwable) {
        false
    }

    fun settingsIntent(context: Context): Intent =
        Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}
