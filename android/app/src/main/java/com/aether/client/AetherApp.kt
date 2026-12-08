package com.aether.client

import android.app.Application
import android.content.Context
import com.aether.client.core.ConfigRepository
import com.aether.client.core.Core
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Process-wide composition root for the app-local Rust core and configuration store. */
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
        // Load local language and appearance preferences before the first frame.
        runCatching { repository.init(filesDir) }
    }

    companion object {
        lateinit var instance: AetherApp
            private set

        fun from(context: Context): AetherApp? =
            context.applicationContext as? AetherApp
    }
}
