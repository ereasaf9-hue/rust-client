package com.aether.client.overlay

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.aether.client.AetherApp
import com.aether.client.MainActivity
import com.aether.client.R
import com.aether.client.core.DeviceProbe
import com.aether.client.core.FrameMonitor
import com.aether.client.core.Localization
import com.aether.client.core.NativeCpsCounter
import com.aether.client.core.Strings
import com.aether.client.ui.components.RustClientLogo
import com.aether.client.ui.components.AetherSwitch
import com.aether.client.ui.components.PrimaryButton
import com.aether.client.ui.theme.AetherPalette
import com.aether.client.ui.theme.AetherTheme
import com.aether.client.ui.theme.LocalDesign
import com.aether.client.ui.theme.parseAccent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Hosts the floating button and the compact control panel.
 *
 * Android does not grant a companion app access to another app's rendering or
 * game state, so the panel exposes Aether's own settings and statistics. It
 * never pretends to be an in-game overlay of Minecraft's HUD.
 */
class OverlayService : Service(), FloatingButtonView.Listener {

    companion object {
        const val CHANNEL_ID = "aether_overlay"
        const val ACTION_START = "com.aether.client.overlay.START"
        const val ACTION_STOP = "com.aether.client.overlay.STOP"
        private const val NOTIFICATION_ID = 4271

        @Volatile
        var isRunning: Boolean = false
            internal set

        fun start(context: Context) {
            ContextCompat.startForegroundService(
                context,
                Intent(context, OverlayService::class.java).setAction(ACTION_START),
            )
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, OverlayService::class.java))
        }
    }

    private lateinit var windowManager: WindowManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val frameMonitor = FrameMonitor()
    private val cpsCounter = NativeCpsCounter(1000)

    private var buttonView: FloatingButtonView? = null
    private var buttonParams: WindowManager.LayoutParams? = null
    private var panelView: ComposeView? = null
    private var scrimView: View? = null
    private var panelOwner: PanelLifecycleOwner? = null
    private var panelOpen = false

    private val repository get() = AetherApp.instance.repository
    private val core get() = AetherApp.instance.core

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        isRunning = true
        observeConfig()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (!startForegroundSafely()) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (!OverlayPermissions.canDraw(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        showButton()
        return START_NOT_STICKY
    }

    private fun startForegroundSafely(): Boolean {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, OverlayService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_rust_client_mark)
            .setContentTitle(getString(R.string.overlay_notification_title))
            .setContentText(getString(R.string.overlay_notification_text))
            .setContentIntent(openIntent)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .addAction(0, getString(R.string.overlay_action_stop), stopIntent)
            .build()

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ServiceCompat.startForeground(
                    this,
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
            return true
        } catch (t: Throwable) {
            // Never keep a non-foreground overlay service alive after Android
            // rejects the required foreground-service start.
            return false
        }
    }

    // ------------------------------------------------------------------ button

    private fun showButton() {
        val overlay = repository.config.value.overlay
        if (overlay.hidden) return
        if (buttonView != null) return

        val density = resources.displayMetrics.density
        val sizePx = (overlay.buttonSizeDp * density).toInt().coerceAtLeast(1)
        val view = FloatingButtonView(this, parseAccent(repository.config.value.appearance.accent).toArgb(), overlay.haptics)
        view.alpha = overlay.opacity
        view.listener = this

        val metrics = resources.displayMetrics
        val maxX = metrics.widthPixels - sizePx
        val maxY = metrics.heightPixels - sizePx
        val startX = (overlay.positionX * maxX).toInt().coerceIn(0, maxX)
        val startY = (overlay.positionY * maxY).toInt().coerceIn(0, maxY)

        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = startX
            y = startY
        }

        view.windowOffset = { (buttonParams?.x ?: 0) to (buttonParams?.y ?: 0) }
        view.dragCallback = { x, y ->
            val p = buttonParams ?: params
            p.x = x.coerceIn(0, maxX)
            p.y = y.coerceIn(0, maxY)
            runCatching { windowManager.updateViewLayout(view, p) }
        }

        try {
            windowManager.addView(view, params)
            buttonView = view
            buttonParams = params
        } catch (t: Throwable) {
            stopSelf()
        }
    }

    private fun removeButton() {
        buttonView?.let { runCatching { windowManager.removeView(it) } }
        buttonView = null
        buttonParams = null
    }

    override fun onTap() {
        if (panelOpen) closePanel() else openPanel()
    }

    override fun onDragEnd(x: Int, y: Int) {
        val params = buttonParams ?: return
        val metrics = resources.displayMetrics
        val maxX = (metrics.widthPixels - params.width).coerceAtLeast(1)
        val maxY = (metrics.heightPixels - params.height).coerceAtLeast(1)
        repository.update {
            it.copy(
                overlay = it.overlay.copy(
                    positionX = (params.x.toFloat() / maxX).coerceIn(0f, 1f),
                    positionY = (params.y.toFloat() / maxY).coerceIn(0f, 1f),
                ),
            )
        }
    }

    override fun onLongPress() {
        // Long press hides the button without stopping the service, mirroring
        // the "hide overlay" control in settings.
        repository.update { it.copy(overlay = it.overlay.copy(hidden = true)) }
        removeButton()
        closePanel()
    }

    // ------------------------------------------------------------------- panel

    private fun openPanel() {
        if (panelOpen) return
        panelOpen = true
        frameMonitor.start()

        val metrics = resources.displayMetrics
        val scrim = View(this).apply {
            setBackgroundColor(Color.argb(150, 4, 2, 8))
            setOnClickListener { closePanel() }
        }
        val scrimParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            dimAmount = 0.25f
        }

        val owner = PanelLifecycleOwner()
        val compose = ComposeView(this).apply {
            setViewTreeLifecycleOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            isFocusableInTouchMode = true
            setContent {
                val config by repository.config.collectAsState()
                val strings = remember(config.general.language) {
                    runCatching {
                        Localization.load(this@OverlayService, core, config.general.language, Locale.getDefault().toLanguageTag())
                    }.getOrDefault(Strings.EMPTY)
                }
                AetherTheme(config, strings) {
                    OverlayPanel(
                        strings = strings,
                        fps = frameMonitor,
                        cps = cpsCounter,
                        onClose = { closePanel() },
                        onOpenApp = { route -> openApp(route); closePanel() },
                        onToggleHud = {
                            repository.update { c ->
                                val visible = c.hud.elements.any { it.visible }
                                c.copy(hud = c.hud.copy(elements = c.hud.elements.map { it.copy(visible = !visible) }))
                            }
                        },
                        onToggleGyro = {
                            repository.update { c ->
                                c.copy(controls = c.controls.copy(gyroEnabled = !c.controls.gyroEnabled))
                            }
                        },
                    )
                }
            }
            setOnKeyListener { _, keyCode, event ->
                if (keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP) {
                    closePanel()
                    true
                } else {
                    false
                }
            }
        }

        val widthPx = (304 * metrics.density).toInt().coerceAtMost(metrics.widthPixels - (24 * metrics.density).toInt())
        val panelParams = WindowManager.LayoutParams(
            widthPx,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            0,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.CENTER
            windowAnimations = android.R.style.Animation_Dialog
        }

        try {
            windowManager.addView(scrim, scrimParams)
            windowManager.addView(compose, panelParams)
            scrimView = scrim
            panelView = compose
            panelOwner = owner
            compose.requestFocus()
        } catch (t: Throwable) {
            closePanel()
        }
    }

    private fun closePanel() {
        if (!panelOpen && panelView == null) return
        panelOpen = false
        frameMonitor.stop()
        panelView?.let { runCatching { windowManager.removeView(it) } }
        scrimView?.let { runCatching { windowManager.removeView(it) } }
        panelView = null
        scrimView = null
        panelOwner?.destroy()
        panelOwner = null
    }

    private fun openApp(route: String?) {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            if (route != null) putExtra(MainActivity.EXTRA_ROUTE, route)
        }
        startActivity(intent)
    }

    // ---------------------------------------------------------------- config

    private fun observeConfig() {
        scope.launch {
            repository.config.collectLatest { config ->
                val overlay = config.overlay
                if (!overlay.enabled) {
                    stopSelf()
                    return@collectLatest
                }
                if (overlay.hidden) {
                    removeButton()
                } else if (buttonView == null) {
                    showButton()
                } else {
                    val view = buttonView ?: return@collectLatest
                    view.alpha = overlay.opacity
                    val density = resources.displayMetrics.density
                    val sizePx = (overlay.buttonSizeDp * density).toInt()
                    val params = buttonParams
                    if (params != null && params.width != sizePx) {
                        params.width = sizePx
                        params.height = sizePx
                        runCatching { windowManager.updateViewLayout(view, params) }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        closePanel()
        removeButton()
        frameMonitor.close()
        cpsCounter.close()
        scope.cancel()
        isRunning = false
        runCatching {
            repository.update { it.copy(overlay = it.overlay.copy(enabled = false)) }
        }
    }
}

/** Minimal LifecycleOwner so a ComposeView can live inside a Service window. */
private class PanelLifecycleOwner : LifecycleOwner, SavedStateRegistryOwner {
    private val registry = LifecycleRegistry(this)
    private val savedStateController = SavedStateRegistryController.create(this)

    init {
        savedStateController.performRestore(null)
        registry.currentState = Lifecycle.State.RESUMED
    }

    override val lifecycle: Lifecycle get() = registry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    fun destroy() {
        registry.currentState = Lifecycle.State.DESTROYED
    }
}

// ---------------------------------------------------------------------------
// Panel UI
// ---------------------------------------------------------------------------

@Composable
private fun OverlayPanel(
    strings: Strings,
    fps: FrameMonitor,
    cps: NativeCpsCounter,
    onClose: () -> Unit,
    onOpenApp: (String?) -> Unit,
    onToggleHud: () -> Unit,
    onToggleGyro: () -> Unit,
) {
    val design = LocalDesign.current
    val config = com.aether.client.ui.theme.LocalConfig.current

    var fpsValue by remember { mutableStateOf(0) }
    var cpsValue by remember { mutableStateOf(0) }
    var ramValue by remember { mutableStateOf(0) }
    var hudVisible by remember { mutableStateOf(config.hud.elements.any { it.visible }) }
    var gyro by remember { mutableStateOf(config.controls.gyroEnabled) }

    val context = androidx.compose.ui.platform.LocalContext.current.applicationContext
    LaunchedEffect(Unit) {
        while (true) {
            fpsValue = fps.snapshot().instant.toInt()
            val now = SystemClock.elapsedRealtime()
            cpsValue = cps.snapshot(now).cps
            ramValue = (DeviceProbe.snapshot(context).ramUsedRatio * 100).toInt()
            delay(700)
        }
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(AetherPalette.Surface)
            .border(1.dp, design.accent.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
            .padding(16.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RustClientLogo(size = 24.dp)
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "RUST CLIENT",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp,
                        color = AetherPalette.TextPrimary,
                    )
                    Text(
                        config.activeProfile,
                        fontSize = 10.sp,
                        color = AetherPalette.TextMuted,
                    )
                }
                IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.t("action.close"), tint = AetherPalette.TextMuted, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatPill(strings.t("overlay.fps"), fpsValue.toString(), Modifier.weight(1f))
                StatPill(strings.t("overlay.cps"), cpsValue.toString(), Modifier.weight(1f)) {
                    cps.push(SystemClock.elapsedRealtime())
                }
                StatPill(strings.t("overlay.ram"), "$ramValue%", Modifier.weight(1f))
            }

            Spacer(Modifier.height(16.dp))
            Text(
                strings.t("overlay.quick").uppercase(),
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp,
                color = AetherPalette.TextMuted,
            )
            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QuickTile(Icons.Rounded.Home, strings.t("nav.home"), Modifier.weight(1f)) { onOpenApp("home") }
                QuickTile(Icons.Rounded.Dashboard, strings.t("nav.hud"), Modifier.weight(1f)) { onOpenApp("hud") }
                QuickTile(Icons.Rounded.Layers, strings.t("nav.modules"), Modifier.weight(1f)) { onOpenApp("modules") }
                QuickTile(Icons.Rounded.Speed, strings.t("nav.performance"), Modifier.weight(1f)) { onOpenApp("performance") }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QuickTile(Icons.Rounded.ScreenRotation, strings.t("screen.gyro.title"), Modifier.weight(1f)) { onOpenApp("gyroscope") }
                QuickTile(Icons.Rounded.TouchApp, strings.t("screen.controls.title"), Modifier.weight(1f)) { onOpenApp("controls") }
                QuickTile(Icons.Rounded.Explore, strings.t("screen.hotbar.title"), Modifier.weight(1f)) { onOpenApp("hotbar") }
                QuickTile(Icons.Rounded.Settings, strings.t("nav.settings"), Modifier.weight(1f)) { onOpenApp("settings") }
            }

            Spacer(Modifier.height(14.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(AetherPalette.Border))
            Spacer(Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    strings.t("overlay.hud_visible"),
                    fontSize = 12.sp,
                    color = AetherPalette.TextSecondary,
                    modifier = Modifier.weight(1f),
                )
                AetherSwitch(
                    checked = hudVisible,
                    onCheckedChange = {
                        hudVisible = it
                        onToggleHud()
                    },
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    strings.t("overlay.gyro"),
                    fontSize = 12.sp,
                    color = AetherPalette.TextSecondary,
                    modifier = Modifier.weight(1f),
                )
                AetherSwitch(
                    checked = gyro,
                    onCheckedChange = {
                        gyro = it
                        onToggleGyro()
                    },
                )
            }

            Spacer(Modifier.height(12.dp))
            PrimaryButton(
                text = strings.t("overlay.open_app"),
                icon = Icons.Rounded.OpenInNew,
                modifier = Modifier.fillMaxWidth(),
                onClick = { onOpenApp(null) },
            )
        }
    }
}

@Composable
private fun StatPill(label: String, value: String, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(AetherPalette.SurfaceElevated)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 8.dp, horizontal = 10.dp),
    ) {
        Text(label.uppercase(), fontSize = 8.sp, letterSpacing = 1.sp, color = AetherPalette.TextMuted)
        Spacer(Modifier.height(2.dp))
        Text(value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = AetherPalette.TextPrimary)
    }
}

@Composable
private fun QuickTile(icon: ImageVector, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val accent = LocalDesign.current.accent
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(AetherPalette.SurfaceElevated)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(17.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 8.sp, color = AetherPalette.TextMuted, maxLines = 1)
    }
}
