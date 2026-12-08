package com.aether.client

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.aether.client.core.ConfigRepository
import com.aether.client.core.Core
import com.aether.client.overlay.OverlayService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Process-wide composition root. The overlay service and the activity share the
 * same [ConfigRepository] instance, so a toggle in the floating panel is visible
 * in the app immediately without any polling or broadcasts.
 */
class AetherApp : Application() {

    lateinit var core: Core
        private set

    lateinit var repository: ConfigRepository
        private set

    val appScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        instance = this
        core = Core()
        repository = ConfigRepository(core, appScope)
        createNotificationChannel()
        // The configuration is small (a few KiB) and must be ready before the
        // first frame so the correct start destination and language are used.
        runCatching { repository.init(filesDir) }
        if (repository.config.value.overlay.enabled && OverlayService.isRunning) {
            // Defensive: the process may have been recreated by the system.
            OverlayService.isRunning = true
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                OverlayService.CHANNEL_ID,
                getString(R.string.overlay_channel_name),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = getString(R.string.overlay_channel_description)
                setShowBadge(false)
                enableVibration(false)
            }
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        lateinit var instance: AetherApp
            private set

        fun from(context: Context): AetherApp? =
            context.applicationContext as? AetherApp
    }
}
