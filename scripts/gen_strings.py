#!/usr/bin/env python3
"""Generates assets/i18n/strings-{tr,en}.json from one key table.

Both catalogs are emitted from the same list so the key sets can never drift
apart; `tools/check_i18n.py` re-verifies this in CI.
"""
import json
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "android/app/src/main/assets/i18n")

K = []


def add(key, tr, en):
    K.append((key, tr, en))


# --- global -----------------------------------------------------------------
add("app.name", "RUST CLIENT", "RUST CLIENT")
add("splash.tagline", "Oyunun kontrolü senin elinde", "Control, refined")
add("action.save", "Kaydet", "Save")
add("action.cancel", "Vazgeç", "Cancel")
add("action.reset", "Sıfırla", "Reset")
add("action.delete", "Sil", "Delete")
add("action.close", "Kapat", "Close")
add("action.back", "Geri", "Back")
add("action.next", "Devam", "Next")
add("action.clear", "Temizle", "Clear")
add("error.generic", "İşlem tamamlanamadı. Lütfen yeniden deneyin.", "The action could not be completed. Please try again.")
add("error.launch_failed", "Android Minecraft'ı başlatamadı. Sistem ayarlarını kontrol edip yeniden deneyin.", "Android could not start Minecraft. Check system settings and try again.")
add("error.minecraft_no_launcher", "Minecraft kurulu, ancak Android uygulama başlatma etkinliği sunmadı.", "Minecraft is installed, but Android did not provide a launcher activity for it.")
add("status.supported", "Destekleniyor", "Supported")
add("status.below_target", "Hedefin altında", "Below target")
add("status.not_installed", "Kurulu değil", "Not installed")
add("status.unknown", "Bilinmiyor", "Unknown")
add("status.unavailable", "Kullanılamıyor", "Unavailable")
add("nav.home", "Ana Sayfa", "Home")
add("nav.hud", "HUD", "HUD")
add("nav.modules", "Modüller", "Modules")
add("nav.performance", "Performans", "Performance")
add("nav.settings", "Ayarlar", "Settings")
add("nav.controls", "Kontroller", "Controls")

# --- options ----------------------------------------------------------------
add("option.classic", "Klasik", "Classic")
add("option.compact", "Kompakt", "Compact")
add("option.split", "Bölünmüş", "Split")
add("option.midnight", "Gece Yarısı", "Midnight")
add("option.nebula", "Nebula", "Nebula")
add("option.minimal", "Minimal", "Minimal")
add("option.text", "Metin", "Text")
add("option.pill", "Kapsül", "Pill")
add("option.bar", "Çubuk", "Bar")
add("option.dot", "Nokta", "Dot")
add("option.cross", "Artı", "Cross")
add("option.circle", "Halka", "Circle")
add("option.diamond", "Elmas", "Diamond")
add("option.aether", "RUST CLIENT", "RUST CLIENT")

# --- screens ----------------------------------------------------------------
add("screen.hud.title", "HUD Düzenleyici", "HUD Editor")
add("screen.hud.subtitle", "Yerleşimini sürükle, bırak, hizala", "Drag, drop and align your layout")
add("screen.modules.title", "Modüller", "Modules")
add("screen.modules.count", "{0} modül", "{0} modules")
add("screen.performance.title", "Performans", "Performance")
add("screen.performance.subtitle", "Canlı ölçüm ve kaynak kullanımı", "Live metrics and resource usage")
add("screen.settings.title", "Ayarlar", "Settings")
add("screen.settings.subtitle", "Deneyimini kişiselleştir", "Personalize your experience")
add("screen.connection.title", "Minecraft Bağlantısı", "Minecraft Connection")
add("screen.connection.subtitle", "Durum, sürüm ve entegrasyon", "Status, version and integration")
add("screen.controls.title", "Kontroller", "Controls")
add("screen.controls.subtitle", "Hassasiyet, düzen ve profiller", "Sensitivity, layout and profiles")
add("screen.gyro.title", "Jiroskop", "Gyroscope")
add("screen.gyro.subtitle", "Sensör verisi ve eşikler", "Sensor data and thresholds")
add("screen.hotbar.title", "Hotbar Kısayolları", "Hotbar Shortcuts")
add("screen.hotbar.subtitle", "9 slotluk kişisel düzen", "Your personal 9-slot layout")
add("screen.profiles.title", "Profiller", "Profiles")
add("screen.profiles.subtitle", "Yapılandırma profilleri ve yedekler", "Configuration profiles and backups")
add("screen.language.title", "Dil", "Language")
add("screen.language.subtitle", "Türkçe ve İngilizce", "Turkish and English")
add("screen.appearance.title", "Görünüm", "Appearance")
add("screen.appearance.subtitle", "Tema, renk ve hareket", "Theme, color and motion")
add("screen.general.title", "Genel", "General")
add("screen.general.subtitle", "Davranış ve bildirimler", "Behavior and notifications")
add("screen.overlay.title", "Yüzen Arayüz", "Floating Overlay")
add("screen.overlay.subtitle", "Buton, panel ve izinler", "Button, panel and permissions")
add("screen.account.title", "Hesap", "Account")
add("screen.account.subtitle", "Yerel kimlik ve veriler", "Local identity and data")
add("screen.updates.title", "Güncellemeler", "Updates")
add("screen.updates.subtitle", "Sürüm ve yayınlar", "Version and releases")
add("screen.diagnostics.title", "Tanılama", "Diagnostics")
add("screen.diagnostics.subtitle", "Sistem ve yapılandırma kontrolü", "System and configuration checks")
add("screen.about.title", "Hakkında", "About")
add("screen.about.subtitle", "RUST CLIENT", "RUST CLIENT")

# --- home -------------------------------------------------------------------
add("home.minecraft", "Minecraft Bedrock", "Minecraft Bedrock")
add("home.minecraft_missing", "Minecraft bulunamadı", "Minecraft not found")
add("home.minecraft_missing_body", "Bedrock sürümünü Play Store'dan kurduğunuzda burada görünecek.", "Install Bedrock from the Play Store and it will appear here.")
add("home.overlay", "Yüzen arayüz", "Floating overlay")
add("home.overlay_off", "Kapalı", "Off")
add("home.overlay_on", "Etkin · düğme ekranda", "Active · button on screen")
add("home.overlay_permission", "Ekran üstü izni gerekiyor", "Screen-over-other-apps permission required")
add("home.start_game", "Minecraft'ı Başlat", "Start Minecraft")
add("home.install_first", "Önce Minecraft'ı kur", "Install Minecraft first")
add("home.connection", "Bağlantı Merkezi", "Connection Center")
add("home.launched", "Minecraft başlatılıyor.", "Launching Minecraft.")
add("home.launched_with_overlay", "Minecraft açıldı; RUST CLIENT yüzen arayüzü başlatılıyor.", "Minecraft opened; the RUST CLIENT floating panel is starting.")
add("home.stats", "Cihaz Durumu", "Device Status")
add("home.device", "Cihaz", "Device")
add("home.android", "Android", "Android")
add("home.ram", "RAM", "RAM")
add("home.cpu", "CPU", "CPU")
add("home.battery", "Pil", "Battery")
add("home.temperature", "Sıcaklık", "Temperature")
add("home.quick", "Hızlı Eylemler", "Quick Actions")
add("home.active_modules", "Etkin Modüller", "Active Modules")
add("home.no_modules", "Henüz etkin modül yok", "No active modules yet")
add("home.no_modules_body", "Modül kütüphanesinden başlayarak kendi düzenini kur.", "Start from the module library to build your setup.")
add("home.browse", "Modüllere göz at", "Browse modules")
add("home.profile", "Aktif Profil", "Active Profile")
add("home.profile_body", "Dokunarak profil değiştir veya yeni oluştur.", "Tap to switch or create a profile.")
add("home.change", "Değiştir", "Change")

# --- modules ----------------------------------------------------------------
add("modules.all", "Tümü", "All")
add("modules.hud", "HUD", "HUD")
add("modules.controls", "Kontroller", "Controls")
add("modules.visual", "Görsel", "Visual")
add("modules.utility", "Yardımcı", "Utility")
add("modules.favorites", "Favoriler", "Favorites")
add("modules.enabled_first", "Etkinler önce", "Enabled first")
add("modules.search", "Modül ara", "Search modules")
add("modules.empty", "Sonuç bulunamadı", "No results")
add("modules.empty_body", "Aramanı veya filtrelerini değiştir.", "Try a different search or filter.")
add("modules.reset_all", "Tüm modülleri sıfırla", "Reset all modules")
add("modules.reset_all_body", "Tüm modüller kapatılacak ve ayarları fabrika değerlerine dönecek. Bu işlem geri alınamaz.", "All modules will be disabled and their settings restored to defaults. This cannot be undone.")
add("modules.active_body", "Bu modül RUST CLIENT içinde tam çalışır.", "This module is fully functional inside RUST CLIENT.")
add("modules.preview_body", "Yerleşim ve görünüm RUST CLIENT'in önizlemesinde çalışır. Oyun içinde görünmesi, oyun tarafındaki bir bağlantı gerektirir.", "Layout and styling work in RUST CLIENT's preview. Showing it in-game requires a game-side hook.")
add("modules.compatibility", "Uyumluluk", "Compatibility")
add("modules.impact", "Performans etkisi", "Performance impact")
add("modules.category", "Kategori", "Category")
add("modules.scope", "Kapsam", "Scope")
add("modules.settings", "Ayarlar", "Settings")
add("modules.settings_unavailable", "Ayar yok", "No settings")
add("modules.reset", "Modülü sıfırla", "Reset module")
add("modules.favorite", "Favorilere ekle", "Add to favorites")
add("modules.not_found", "Modül bulunamadı", "Module not found")
add("modules.not_found_body", "Bu modül artık mevcut olmayabilir.", "This module may no longer exist.")
add("modules.status.active", "Etkin", "Active")
add("modules.status.preview", "Önizleme", "Preview")
add("modules.status.unavailable", "Kullanılamıyor", "Unavailable")
add("modules.category.hud", "HUD", "HUD")
add("modules.category.controls", "Kontroller", "Controls")
add("modules.category.visual", "Görsel", "Visual")
add("modules.category.utility", "Yardımcı", "Utility")
add("modules.impact.negligible", "İhmal edilebilir", "Negligible")
add("modules.impact.low", "Düşük", "Low")
add("modules.impact.medium", "Orta", "Medium")
add("modules.scope.active", "RUST CLIENT içinde", "Inside RUST CLIENT")
add("modules.scope.preview", "Önizleme", "Preview")
add("modules.scope.unavailable", "Oyun verisi gerekir", "Requires game data")

# --- module settings labels -------------------------------------------------
add("setting.style", "Stil", "Style")
add("setting.text_size", "Metin boyutu", "Text size")
add("setting.window", "Ölçüm penceresi", "Measurement window")
add("setting.show_mouse", "Fare göster", "Show mouse")
add("setting.key_gap", "Tuş aralığı", "Key gap")
add("setting.auto_start", "Otomatik başlat", "Auto start")
add("setting.show_peak", "Zirveyi göster", "Show peak")
add("setting.preset", "Hazır ayar", "Preset")
add("setting.thickness", "Kalınlık", "Thickness")
add("setting.rounded", "Yuvarlak köşeler", "Rounded corners")
add("setting.padding", "İç boşluk", "Padding")
add("setting.scale", "Ölçek", "Scale")
add("setting.opacity", "Saydamlık", "Opacity")
add("setting.snap_to_grid", "Izgaraya yapış", "Snap to grid")
add("setting.alignment_guides", "Hizalama kılavuzları", "Alignment guides")
add("setting.sensitivity", "Hassasiyet", "Sensitivity")
add("setting.dead_zone", "Ölü bölge", "Dead zone")
add("setting.invert_x", "X eksenini ters çevir", "Invert X")
add("setting.invert_y", "Y eksenini çevir", "Invert Y")
add("setting.horizontal", "Yatay hassasiyet", "Horizontal sensitivity")
add("setting.vertical", "Dikey hassasiyet", "Vertical sensitivity")
add("setting.layout", "Düzen", "Layout")
add("setting.show_labels", "Etiketleri göster", "Show labels")
add("setting.theme", "Tema", "Theme")
add("setting.animations", "Animasyonlar", "Animations")

# --- module catalog ---------------------------------------------------------
MODULES = [
    ("fps_counter", "FPS Sayacı", "FPS Counter",
     "RUST CLIENT'in kendi kare hızını canlı ölçer.", "Measures RUST CLIENT's own frame rate live.", None),
    ("cps_counter", "CPS Sayacı", "CPS Counter",
     "Uygulama içindeki dokunuş hızını ölçer.", "Counts tap speed inside the app.", None),
    ("ping_display", "Ping Göstergesi", "Ping Display",
     "Ağ gecikmesini gösterir.", "Shows network latency.",
     "Minecraft'ın ağ gecikmesi Android tarafından üçüncü taraf uygulamalara açılmaz."),
    ("coordinates", "Koordinatlar", "Coordinates",
     "Oyuncu konumunu gösterir.", "Shows the player position.",
     "Koordinatlar yalnızca oyun süreci içinden okunabilir; Android bunu dışarı açmaz."),
    ("direction", "Yön Göstergesi", "Direction Display",
     "Baktığın yönü gösterir.", "Shows the direction you face.",
     "Yön verisi oyun sürecine aittir ve dışarıdan okunamaz."),
    ("keystrokes", "Tuş Vurguları", "Keystrokes HUD",
     "Tuş düzenini görselleştirir.", "Visualizes your key layout.",
     "Yerleşim HUD düzenleyicide hazırlanır; oyun içinde görünmesi oyun tarafı bağlantı gerektirir."),
    ("armor_hud", "Zırh Göstergesi", "Armor HUD",
     "Zırh dayanıklılığını gösterir.", "Shows armor durability.",
     "Zırh verisi yalnızca oyun sürecinde bulunur."),
    ("health_display", "Can Göstergesi", "Health Display",
     "Can ve açlık durumunu gösterir.", "Shows health and hunger.",
     "Can verisi oyun sürecine aittir ve dışarıdan erişilemez."),
    ("compass", "Pusula", "Compass",
     "Yön pusulası çizer.", "Draws a compass.",
     "Pusula için gereken oyuncu yönü Android tarafından paylaşılmaz."),
    ("stopwatch", "Kronometre", "Stopwatch",
     "Oturumlarını zamanlar.", "Times your sessions.", None),
    ("session_stats", "Oturum İstatistikleri", "Session Statistics",
     "Uygulama oturumunu özetler.", "Summarizes the app session.", None),
    ("custom_crosshair", "Özel Nişangâh", "Custom Crosshair",
     "Nişangâh biçimini özelleştirir.", "Customizes the crosshair shape.",
     "Nişangâh HUD düzenleyicide çizilir; oyun içine aktarım desteklenmez."),
    ("custom_hud", "Özel HUD", "Custom HUD",
     "Kendi HUD bileşenlerini oluştur.", "Build your own HUD components.",
     "Bileşenler RUST CLIENT önizlemesinde görünür; oyun içine enjeksiyon yapılmaz."),
    ("hud_scaling", "HUD Ölçekleme", "HUD Scaling",
     "HUD öğelerinin ölçeğini ayarlar.", "Adjusts the scale of HUD elements.", None),
    ("hud_opacity", "HUD Saydamlığı", "HUD Opacity",
     "HUD öğelerinin saydamlığını ayarlar.", "Adjusts HUD element opacity.", None),
    ("movable_hud", "Taşınabilir HUD", "Movable HUD",
     "Öğeleri serbestçe taşımanı sağlar.", "Lets you move elements freely.", None),
    ("gyroscope", "Jiroskop", "Gyroscope",
     "Sensör verisini canlı okur ve eşikleri kaydeder.", "Reads sensor data live and stores thresholds.", None),
    ("touch_sensitivity", "Dokunma Hassasiyeti", "Touch Sensitivity",
     "Dokunma hassasiyeti değerini saklar.", "Stores your touch sensitivity value.",
     "Dokunma girdisini oyuna aktarmak Android tarafından desteklenmez; değer profilde saklanır."),
    ("horizontal_sensitivity", "Yatay Hassasiyet", "Horizontal Sensitivity",
     "Yatay hassasiyet değerini saklar.", "Stores the horizontal sensitivity value.",
     "Değer yalnızca RUST CLIENT profilinde saklanır, oyuna uygulanamaz."),
    ("vertical_sensitivity", "Dikey Hassasiyet", "Vertical Sensitivity",
     "Dikey hassasiyet değerini saklar.", "Stores the vertical sensitivity value.",
     "Değer yalnızca RUST CLIENT profilinde saklanır, oyuna uygulanamaz."),
    ("dead_zone", "Ölü Bölge", "Dead Zone",
     "Küçük hareketleri yok sayar.", "Ignores small movements.",
     "Ölü bölge RUST CLIENT'in kendi profilinde tutulur; oyuna uygulanamaz."),
    ("touch_layout", "Dokunma Düzeni", "Touch Layout",
     "Düğme düzeni tercihini saklar.", "Stores your button layout preference.",
     "Oyun içi düzen Android tarafından değiştirilemez."),
    ("button_size", "Düğme Boyutu", "Button Size",
     "Düğme ölçeği tercihini saklar.", "Stores your button scale preference.",
     "Oyun düğmeleri değiştirilemez; değer profilde saklanır."),
    ("button_opacity", "Düğme Saydamlığı", "Button Opacity",
     "Düğme saydamlığı tercihini saklar.", "Stores your button opacity preference.",
     "Oyun düğmeleri değiştirilemez; değer profilde saklanır."),
    ("hotbar_shortcuts", "Hotbar Kısayolları", "Hotbar Shortcuts",
     "9 slotluk kişisel düzenini saklar.", "Stores your personal 9-slot layout.", None),
    ("control_profiles", "Kontrol Profilleri", "Control Profiles",
     "Kontrol ayarlarını profil olarak kaydeder.", "Saves control settings as profiles.", None),
    ("input_calibration", "Girdi Kalibrasyonu", "Input Calibration",
     "Sensör sıfır noktasını kalibre eder.", "Calibrates the sensor zero point.", None),
    ("purple_themes", "Mor Temalar", "Purple Themes",
     "RUST CLIENT'in mor temasını seçer.", "Selects RUST CLIENT's purple theme.", None),
    ("accent_colors", "Vurgu Renkleri", "Accent Colors",
     "Vurgu rengini belirler.", "Sets the accent color.", None),
    ("hud_presets", "HUD Hazır Ayarları", "HUD Presets",
     "Hazır HUD yerleşimlerini uygular.", "Applies ready-made HUD layouts.", None),
    ("crosshair_presets", "Nişangâh Hazır Ayarları", "Crosshair Presets",
     "Hazır nişangâh biçimleri sunar.", "Offers ready-made crosshair styles.", None),
    ("custom_backgrounds", "Özel Arka Planlar", "Custom Backgrounds",
     "Uygulama arka planını değiştirir.", "Changes the app background.", None),
    ("ui_scale", "Arayüz Ölçeği", "UI Scale",
     "Arayüz boyutunu ayarlar.", "Adjusts interface size.", None),
    ("transparency", "Saydamlık", "Transparency",
     "Yüzey saydamlığını ayarlar.", "Adjusts surface transparency.", None),
    ("animation_prefs", "Animasyon Tercihleri", "Animation Preferences",
     "Hareketleri azaltır veya kapatır.", "Reduces or disables motion.", None),
    ("multiple_configs", "Çoklu Yapılandırma", "Multiple Configurations",
     "Sınırsız profil oluştur ve değiştir.", "Create and switch unlimited profiles.", None),
    ("config_import", "Yapılandırma İçe Aktarma", "Configuration Import",
     "JSON yapılandırmasını doğrulayarak içe aktarır.", "Validates and imports a JSON configuration.", None),
    ("config_export", "Yapılandırma Dışa Aktarma", "Configuration Export",
     "Yapılandırmayı JSON olarak dışa aktarır.", "Exports the configuration as JSON.", None),
    ("favorites", "Favoriler", "Favorites",
     "Sık kullandığın modülleri işaretler.", "Marks the modules you use most.", None),
    ("module_search", "Modül Arama", "Module Search",
     "Modülleri ada ve açıklamaya göre arar.", "Searches modules by name and description.", None),
    ("update_checker", "Güncelleme Denetleyici", "Update Checker",
     "GitHub yayınlarını denetler.", "Checks GitHub releases.", None),
    ("diagnostics", "Tanılama", "Diagnostics",
     "Sistem ve yapılandırma kontrollerini çalıştırır.", "Runs system and configuration checks.", None),
    ("local_backup", "Yerel Yedekleme", "Local Backup",
     "Yapılandırmanın yedek kopyasını tutar.", "Keeps a backup copy of the configuration.", None),
]

for mid, tr_name, en_name, tr_desc, en_desc, reason in MODULES:
    add(f"module.{mid}.name", tr_name, en_name)
    add(f"module.{mid}.desc", tr_desc, en_desc)
    if reason:
        add(f"module.{mid}.reason", reason, {
            "Minecraft'ın ağ gecikmesi Android tarafından üçüncü taraf uygulamalara açılmaz.":
                "Android does not expose Minecraft's network latency to third-party apps.",
            "Koordinatlar yalnızca oyun süreci içinden okunabilir; Android bunu dışarı açmaz.":
                "Coordinates can only be read inside the game process; Android does not expose them.",
            "Yön verisi oyun sürecine aittir ve dışarıdan okunamaz.":
                "Direction data belongs to the game process and cannot be read externally.",
            "Yerleşim HUD düzenleyicide hazırlanır; oyun içinde görünmesi oyun tarafı bağlantı gerektirir.":
                "The layout is prepared in the HUD editor; showing it in-game requires a game-side hook.",
            "Zırh verisi yalnızca oyun sürecinde bulunur.":
                "Armor data only exists inside the game process.",
            "Can verisi oyun sürecine aittir ve dışarıdan erişilemez.":
                "Health data belongs to the game process and cannot be accessed externally.",
            "Pusula için gereken oyuncu yönü Android tarafından paylaşılmaz.":
                "The player heading needed by a compass is not shared by Android.",
            "Nişangâh HUD düzenleyicide çizilir; oyun içine aktarım desteklenmez.":
                "The crosshair is drawn in the HUD editor; it cannot be injected into the game.",
            "Bileşenler RUST CLIENT önizlemesinde görünür; oyun içine enjeksiyon yapılmaz.":
                "Components render in RUST CLIENT's preview; nothing is injected into the game.",
            "Dokunma girdisini oyuna aktarmak Android tarafından desteklenmez; değer profilde saklanır.":
                "Android does not allow injecting touch input into another app; the value is stored in your profile.",
            "Değer yalnızca RUST CLIENT profilinde saklanır, oyuna uygulanamaz.":
                "The value is stored in the RUST CLIENT profile only and cannot be applied to the game.",
            "Ölü bölge RUST CLIENT'in kendi profilinde tutulur; oyuna uygulanamaz.":
                "The dead zone is kept in RUST CLIENT's own profile and cannot be applied to the game.",
            "Oyun içi düzen Android tarafından değiştirilemez.":
                "The in-game layout cannot be changed by another Android app.",
            "Oyun düğmeleri değiştirilemez; değer profilde saklanır.":
                "Game buttons cannot be modified; the value is stored in your profile.",
        }.get(reason, "Bu veri Android tarafından üçüncü taraf uygulamalara açılmaz."))

# --- HUD --------------------------------------------------------------------
add("hud.preview_note", "Bu bir RUST CLIENT önizlemesidir. Oyun içine enjeksiyon yapılmaz; yerleşim ve stil profilinizde saklanır.", "This is an RUST CLIENT preview. Nothing is injected into the game; the layout and styling are stored in your profile.")
add("hud.grid", "Izgara", "Grid")
add("hud.guides", "Kılavuzlar", "Guides")
add("hud.master", "Genel", "Master")
add("hud.master_scale", "Genel ölçek", "Master scale")
add("hud.master_opacity", "Genel saydamlık", "Master opacity")
add("hud.elements", "Öğeler", "Elements")
add("hud.selected", "Seçili Öğe", "Selected Element")
add("hud.opacity", "Saydamlık", "Opacity")
add("hud.scale", "Ölçek", "Scale")
add("hud.text_size", "Metin boyutu", "Text size")
add("hud.to_front", "Öne al", "Bring front")
add("hud.to_back", "Arkaya al", "Send back")
add("hud.visible", "Görünür", "Visible")
add("hud.select_hint", "Düzenlemek için bir öğeye dokunun.", "Tap an element to edit it.")
add("hud.reset_title", "Yerleşimi sıfırla", "Reset layout")
add("hud.reset_body", "Tüm HUD öğeleri varsayılan konumlarına dönecek.", "All HUD elements will return to their default positions.")
add("hud.add", "Öğe ekle", "Add element")
add("hud.kind.fps", "FPS", "FPS")
add("hud.kind.cps", "CPS", "CPS")
add("hud.kind.coords", "Koordinatlar", "Coordinates")
add("hud.kind.keystrokes", "Tuşlar", "Keystrokes")
add("hud.kind.crosshair", "Nişangâh", "Crosshair")
add("hud.kind.text", "Metin", "Text")
add("hud.kind.health", "Can", "Health")
add("hud.kind.ping", "Ping", "Ping")
add("hud.kind.direction", "Yön", "Direction")
add("hud.kind.armor", "Zırh", "Armor")
add("hud.kind.compass", "Pusula", "Compass")
add("hud.kind.stopwatch", "Kronometre", "Stopwatch")
add("hud.kind.session", "Oturum", "Session")

# --- performance ------------------------------------------------------------
add("performance.mode.balanced", "Dengeli", "Balanced")
add("performance.mode.performance", "Performans", "Performance")
add("performance.mode.battery_saver", "Tasarruf", "Battery saver")
add("performance.mode.custom", "Özel", "Custom")
add("performance.jank", "Takılma {0}%", "Jank {0}%")
add("performance.p99", "P99", "P99")
add("performance.min", "En düşük", "Min")
add("performance.frames", "Kare", "Frames")
add("performance.disclaimer", "Bu değerler RUST CLIENT'in kendi çizim hızını ölçer. Minecraft'ın iç FPS'i Android tarafından paylaşılmadığı için gösterilmez.", "These values measure RUST CLIENT's own rendering. Minecraft's internal FPS is not shown because Android does not expose it.")
add("performance.device", "Kaynaklar", "Resources")
add("performance.thermal", "Termal", "Thermal")
add("performance.thermal.none", "Normal", "Normal")
add("performance.thermal.light", "Hafif", "Light")
add("performance.thermal.moderate", "Orta", "Moderate")
add("performance.thermal.severe", "Yüksek", "Severe")
add("performance.thermal.critical", "Kritik", "Critical")
add("performance.thermal.emergency", "Acil", "Emergency")
add("performance.thermal.shutdown", "Kapanma", "Shutdown")
add("performance.cps_test", "CPS Testi", "CPS Test")
add("performance.cps_help", "Dokunma hızını ölçmek için aşağıdaki alana dokun.", "Tap the area below to measure your tap speed.")
add("performance.cps", "CPS", "CPS")
add("performance.tap_here", "Buraya dokun", "Tap here")
add("performance.peak", "Zirve {0} · Toplam {1}", "Peak {0} · Total {1}")
add("performance.monitoring", "İzleme", "Monitoring")
add("performance.interval", "Örnekleme aralığı", "Sample interval")
add("performance.interval_hint", "Daha uzun aralık pil tasarrufu sağlar.", "A longer interval saves battery.")
add("performance.collecting", "Örnekler toplanıyor…", "Collecting samples…")

# --- controls ---------------------------------------------------------------
add("controls.profiles", "Profiller", "Profiles")
add("controls.scope_note", "Bu değerler RUST CLIENT profilinde saklanır. Android, başka bir uygulamanın dokunma girdisini değiştirmeye izin vermez; oyun içi hassasiyet uygulanmaz.", "These values are stored in your RUST CLIENT profile. Android does not allow changing another app's touch input, so nothing is applied in-game.")
add("controls.presets", "Hazır Ayarlar", "Presets")
add("controls.preset.low", "Düşük", "Low")
add("controls.preset.medium", "Orta", "Medium")
add("controls.preset.high", "Yüksek", "High")
add("controls.sensitivity", "Hassasiyet", "Sensitivity")
add("controls.horizontal", "Yatay", "Horizontal")
add("controls.vertical", "Dikey", "Vertical")
add("controls.dead_zone", "Ölü bölge", "Dead zone")
add("controls.invert_x", "X eksenini ters çevir", "Invert X")
add("controls.invert_y", "Y eksenini ters çevir", "Invert Y")
add("controls.layout", "Düzen", "Layout")
add("controls.layout_choice", "Dokunma düzeni tercihi", "Touch layout preference")
add("controls.button_size", "Düğme boyutu", "Button size")
add("controls.button_opacity", "Düğme saydamlığı", "Button opacity")
add("controls.gyro", "Jiroskop", "Gyroscope")
add("controls.hotbar", "Hotbar", "Hotbar")

# --- gyroscope --------------------------------------------------------------
add("gyro.no_sensor", "Bu cihazda döndürme vektörü sensörü bulunamadı. Ayar ekranı çalışır, canlı veri gösterilemez.", "This device has no rotation vector sensor. Settings still work; live data cannot be shown.")
add("gyro.sensitivity", "Hassasiyet", "Sensitivity")
add("gyro.horizontal", "Yatay hassasiyet", "Horizontal sensitivity")
add("gyro.vertical", "Dikey hassasiyet", "Vertical sensitivity")
add("gyro.dead_zone", "Ölü bölge", "Dead zone")
add("gyro.smoothing", "Hareket yumuşatma", "Motion smoothing")
add("gyro.invert_x", "X eksenini ters çevir", "Invert X")
add("gyro.invert_y", "Y eksenini ters çevir", "Invert Y")
add("gyro.calibrate", "Kalibre et", "Calibrate")
add("gyro.reset", "Sıfırla", "Reset")
add("gyro.scope_note", "Sensör yalnızca bu ekran açıkken okunur; arka planda örnekleme yapılmaz.", "The sensor is read only while this screen is open; nothing samples in the background.")

# --- hotbar -----------------------------------------------------------------
add("hotbar.scope_note", "Slot etiketleri RUST CLIENT profilinde saklanır ve yüzen panelden erişilebilir. Oyun içi hotbar Android tarafından değiştirilemez.", "Slot labels are stored in your RUST CLIENT profile and available from the floating panel. The in-game hotbar cannot be modified by Android.")
add("hotbar.presets", "Hazır Düzenler", "Presets")
add("hotbar.preset.default", "Varsayılan", "Default")
add("hotbar.preset.pvp", "PvP", "PvP")
add("hotbar.preset.build", "İnşa", "Build")
add("hotbar.preset.farm", "Tarım", "Farm")
add("hotbar.labels", "Etiketleri göster", "Show labels")
add("hotbar.save_profile", "Profile kaydet", "Save to profile")
add("hotbar.slot_title", "Slot {0}", "Slot {0}")

# --- overlay ----------------------------------------------------------------
add("overlay.fps", "FPS", "FPS")
add("overlay.cps", "CPS", "CPS")
add("overlay.ram", "RAM", "RAM")
add("overlay.quick", "Hızlı erişim", "Quick access")
add("overlay.hud_visible", "HUD görünür", "HUD visible")
add("overlay.gyro", "Jiroskop", "Gyroscope")
add("overlay.open_app", "Uygulamayı aç", "Open app")
add("overlay.explain_title", "Yüzen arayüz nasıl çalışır", "How the overlay works")
add("overlay.explain_body", "RUST CLIENT, Android'in ekran üstü penceresi iznini kullanır. İzin yalnızca düğme ve panel için gereklidir; oyunun çizimine veya girdisine erişilmez.", "RUST CLIENT uses Android's display-over-other-apps permission. It is needed only for the button and panel; the game's rendering and input are never accessed.")
add("overlay.enabled", "Yüzen arayüz", "Floating overlay")
add("overlay.running", "Etkin · bildirim görünür", "Active · notification visible")
add("overlay.stopped", "Kapalı", "Off")
add("overlay.permission_granted", "İzin verildi", "Permission granted")
add("overlay.manage", "Yönet", "Manage")
add("overlay.permission_missing", "Yüzen düğme için diğer uygulamaların üzerinde gösterme izni gerekir.", "Display-over-other-apps permission is required for the floating button.")
add("overlay.hidden", "Düğmeyi gizle", "Hide button")
add("overlay.hidden_body", "Hizmet çalışmaya devam eder; düğme yeniden açılana kadar görünmez.", "The service keeps running; the button stays hidden until re-enabled.")
add("overlay.haptics", "Dokunsal geri bildirim", "Haptic feedback")
add("overlay.auto_attach", "Oyunla birlikte aç", "Attach with the game")
add("overlay.auto_attach_body", "Minecraft RUST CLIENT'ten başlatıldığında düğmeyi otomatik göster.", "Show the button automatically when Minecraft is launched from RUST CLIENT.")
add("overlay.appearance", "Görünüm", "Appearance")
add("overlay.size", "Düğme boyutu", "Button size")
add("overlay.opacity", "Saydamlık", "Opacity")
add("overlay.panel_scale", "Panel ölçeği", "Panel scale")
add("overlay.reset_position", "Konumu sıfırla", "Reset position")
add("overlay.limitations_title", "Android sınırları", "Android limits")
add("overlay.limitations_body", "Yüzen pencere, oyunun iç çizim verilerine erişemez; bu yüzden panelde yalnızca RUST CLIENT'in kendi ölçümleri gösterilir. Pil tasarrufu veya kısıtlayıcı üretici yazılımı servisi durdurabilir.", "A floating window cannot read the game's internal rendering data, so the panel only shows RUST CLIENT's own metrics. Battery savers or restrictive OEM software may stop the service.")
add("overlay.started", "Yüzen arayüz başlatıldı.", "Overlay started.")
add("overlay.start_failed", "Minecraft açıldı ancak Android yüzen paneli başlatamadı. Panel olmadan oynamaya devam edebilirsiniz.", "Minecraft was opened, but Android could not start the floating panel. You can still play without it.")

# --- language ---------------------------------------------------------------
add("language.system", "Sistem", "System")
add("language.detection_body", "Türkçe ve Azerice cihaz dili Türkçe arayüzü, diğer tüm diller İngilizce arayüzü açar. Manuel seçim otomatik algılamayı geçersiz kılar ve yeniden başlatma gerekmez.", "Turkish and Azerbaijani device languages open the Turkish interface; every other language opens English. A manual choice overrides detection and applies without a restart.")
add("language.current", "Etkin dil", "Active language")
add("language.device", "Cihaz dili: {0}", "Device language: {0}")
add("language.az_note_title", "Azerice", "Azerbaijani")
add("language.az_note", "Azerice cihazlarda arayüz Türkçe açılır.", "Azerbaijani devices open the Turkish interface.")

# --- settings ---------------------------------------------------------------
add("settings.personalization", "Kişiselleştirme", "Personalization")
add("settings.features", "Özellikler", "Features")
add("settings.support", "Destek", "Support")
add("settings.language_value.system", "Sistem", "System")
add("settings.language_value.turkish", "Türkçe", "Turkish")
add("settings.language_value.english", "English", "English")
add("settings.general_body", "Davranış ve bildirimler", "Behavior and notifications")
add("settings.overlay_body", "Düğme ve panel", "Button and panel")
add("settings.controls_body", "Hassasiyet ve düzen", "Sensitivity and layout")
add("settings.diagnostics_body", "Kontrolleri çalıştır", "Run checks")
add("settings.account_body", "Yerel kimlik", "Local identity")
add("settings.about_body", "Sürüm ve lisanslar", "Version and licenses")

add("appearance.accent", "Vurgu Rengi", "Accent Color")
add("appearance.scale", "Ölçek", "Scale")
add("appearance.ui_scale", "Arayüz ölçeği", "UI scale")
add("appearance.background", "Arka Plan", "Background")
add("appearance.glow", "Mor ışıma", "Violet glow")
add("appearance.glow_body", "Arka planda hafif vurgu ışıması kullan.", "Use a subtle accent glow in the background.")
add("appearance.reduce_motion", "Hareketi azalt", "Reduce motion")
add("appearance.reduce_motion_body", "Animasyonları en aza indirir.", "Minimizes animations.")
add("appearance.compact", "Kompakt listeler", "Compact lists")

add("general.notifications", "Bildirimler", "Notifications")
add("general.notifications_body", "Yüzen arayüz bildirimi ve güncelleme duyuruları.", "Overlay notification and update announcements.")
add("general.haptics", "Dokunsal geri bildirim", "Haptic feedback")
add("general.animations", "Animasyonlar", "Animations")
add("general.launch_prompt", "Başlatma ipucu", "Launch prompt")
add("general.launch_prompt_body", "Oyun başlatılırken yüzen arayüzü öner.", "Offer the floating overlay when launching the game.")
add("general.keep_awake", "Ekranı açık tut", "Keep screen on")
add("general.logging", "Tanılama günlüğü", "Diagnostic logging")
add("general.logging_body", "Ayrıntılı kayıt tutar; performansı etkileyebilir.", "Records detailed logs; may affect performance.")
add("general.danger", "Tehlikeli Bölge", "Danger Zone")
add("general.reset_all", "Uygulama ayarlarını sıfırla", "Reset application settings")
add("general.reset_all_body", "Tüm profiller, HUD yerleşimi ve modül ayarları silinecek. Bu işlem geri alınamaz.", "All profiles, HUD layouts and module settings will be deleted. This cannot be undone.")
add("general.reset_done", "Ayarlar sıfırlandı.", "Settings reset.")

add("account.local_only", "Yalnızca bu cihazda", "This device only")
add("account.ms_title", "Microsoft hesabı bağlı değil", "No Microsoft account connected")
add("account.ms_body", "RUST CLIENT, Microsoft/Xbox oturum açma akışına sahip değildir ve şifre toplamaz. Oyun içi hesabın Minecraft tarafından yönetilir.", "RUST CLIENT has no Microsoft/Xbox sign-in flow and never collects passwords. Your in-game account is managed by Minecraft.")
add("account.data", "Veriler", "Data")
add("account.storage", "Depolama", "Storage")
add("account.storage_body", "Yapılandırma uygulamanın özel dizininde tutulur.", "Configuration is kept in the app's private directory.")
add("account.local", "Yerel", "Local")
add("account.privacy", "Gizlilik", "Privacy")
add("account.privacy_body", "Analitik yok, reklam yok, hesap toplama yok.", "No analytics, no ads, no account collection.")
add("account.delete", "Yerel verileri sil", "Delete local data")
add("account.delete_body", "Tüm profiller ve ayarlar silinir, uygulama fabrika değerlerine döner.", "All profiles and settings are deleted and the app returns to defaults.")
add("account.deleted", "Yerel veriler silindi.", "Local data deleted.")

# --- connection -------------------------------------------------------------
add("connection.not_installed", "Kurulu değil", "Not installed")
add("connection.launch", "Minecraft'ı başlat", "Launch Minecraft")
add("connection.compat", "Uyumluluk", "Compatibility")
add("connection.target", "Hedef sürüm", "Target version")
add("connection.detected", "Algılanan sürüm", "Detected version")
add("connection.arch", "Mimari", "Architecture")
add("connection.integration", "Oyun içi entegrasyon", "In-game integration")
add("connection.integration_none", "Yok", "None")
add("connection.integration_title", "Entegrasyon sınırı", "Integration limit")
add("connection.integration_body", "RUST CLIENT, Minecraft'ın çizimine, girdisine veya oyun durumuna erişmez. Android, imzası doğrulanmış başka bir uygulamanın sürecine kod enjekte etmeye izin vermez. Bu nedenle RUST CLIENT güvenli bir yoldaş uygulaması olarak tasarlandı.", "RUST CLIENT does not access Minecraft's rendering, input or game state. Android does not allow injecting code into another signed app's process, so RUST CLIENT is designed as a safe companion app.")
add("connection.overlay", "Yüzen arayüz", "Floating overlay")
add("connection.overlay_granted", "İzin verildi", "Permission granted")
add("connection.overlay_denied", "İzin gerekli", "Permission required")
add("connection.overlay_body", "Minecraft üzerinde RUST CLIENT düğmesini göster.", "Show the RUST CLIENT button over Minecraft.")
add("connection.grant", "İzin ver", "Grant")
add("connection.account", "Hesap", "Account")
add("connection.ms_title", "Microsoft oturumu", "Microsoft session")
add("connection.ms_body", "Resmî oturum açma akışı bu sürümde sunulmuyor.", "No official sign-in flow ships in this version.")
add("connection.troubleshoot", "Sorun Giderme", "Troubleshooting")
add("connection.troubleshoot.t1", "Minecraft'ın Play Store'dan kurulu olduğundan emin olun.", "Make sure Minecraft is installed from the Play Store.")
add("connection.troubleshoot.t2", "Ekran üstü iznini Ayarlar > Uygulamalar > RUST CLIENT üzerinden verin.", "Grant the overlay permission in Settings > Apps > RUST CLIENT.")
add("connection.troubleshoot.t3", "Pil optimizasyonu yüzen arayüzü durduruyorsa RUST CLIENT'i istisnaya ekleyin.", "If battery optimization stops the overlay, add RUST CLIENT to the exceptions.")
add("connection.troubleshoot.t4", "Sorun sürerse Tanılama ekranındaki raporu paylaşın.", "If the problem persists, share the Diagnostics report.")

# --- profiles ---------------------------------------------------------------
add("profiles.new", "Yeni profil", "New profile")
add("profiles.export", "Dışa aktar", "Export")
add("profiles.import", "İçe aktar", "Import")
add("profiles.exported", "Profil dışa aktarıldı.", "Profile exported.")
add("profiles.imported", "Profil içe aktarıldı.", "Profile imported.")
add("profiles.import_invalid", "Dosya geçerli bir RUST CLIENT yapılandırması değil.", "The file is not a valid RUST CLIENT configuration.")
add("profiles.activated", "Profil etkinleştirildi.", "Profile activated.")
add("profiles.active", "Etkin", "Active")
add("profiles.delete_title", "Profil silinsin mi?", "Delete profile?")
add("profiles.delete_body", "\"{0}\" profili kalıcı olarak silinecek.", "The profile \"{0}\" will be permanently deleted.")
add("profiles.deleted", "Profil silindi.", "Profile deleted.")
add("profiles.saved", "Profil kaydedildi.", "Profile saved.")
add("profiles.untitled", "İsimsiz", "Untitled")
add("profiles.backup_title", "Otomatik yedek", "Automatic backup")
add("profiles.backup_body", "Her kayıtta önceki geçerli dosya yedeklenir; bozuk bir dosya açılışta otomatik olarak yedekten kurtarılır.", "Every save keeps the previous valid file as a backup; a corrupt file is restored from that backup at startup.")

# --- updates ----------------------------------------------------------------
add("updates.current", "Geçerli sürüm", "Current version")
add("updates.channel_stable", "Kararlı", "Stable")
add("updates.checking", "Denetleniyor…", "Checking…")
add("updates.error", "Denetlenemedi", "Check failed")
add("updates.error_body", "Sunucuya ulaşılamadı: {0}", "Could not reach the server: {0}")
add("updates.available", "Yeni sürüm", "New version")
add("updates.latest", "Güncel", "Up to date")
add("updates.open_release", "Sürümü aç", "Open release")
add("updates.none", "Yayın bulunamadı", "No release found")
add("updates.none_body", "İlk yayın yüklendiğinde burada görünecek.", "The first release will appear here once published.")
add("updates.check", "Güncellemeleri denetle", "Check for updates")
add("updates.intro", "Denetlemek için düğmeye dokun. İstek GitHub'a anonim olarak gider.", "Tap the button to check. The request goes to GitHub anonymously.")
add("updates.repo_body", "Yayınlar GitHub deposunda imzalı APK ve SHA-256 özeti ile yayınlanır.", "Releases are published to the GitHub repository with a signed APK and a SHA-256 checksum.")

# --- diagnostics ------------------------------------------------------------
add("diagnostics.run", "Kontrolleri çalıştır", "Run checks")
add("diagnostics.running", "Çalışıyor…", "Running…")
add("diagnostics.empty", "Henüz kontrol yok", "No checks yet")
add("diagnostics.empty_body", "Tanılama, çekirdek, yapılandırma, izinler ve çeviri kataloglarını doğrular.", "Diagnostics verifies the core, configuration, permissions and translation catalogs.")
add("diagnostics.copy", "Raporu kopyala", "Copy report")
add("diag.core", "Rust çekirdeği", "Rust core")
add("diag.config", "Yapılandırma", "Configuration")
add("diag.schema", "Şema doğrulaması", "Schema validation")
add("diag.overlay", "Ekran üstü izni", "Overlay permission")
add("diag.gyro", "Jiroskop sensörü", "Gyroscope sensor")
add("diag.storage", "Boş depolama", "Free storage")
add("diag.minecraft", "Minecraft", "Minecraft")
add("diag.notifications", "Bildirim izni", "Notification permission")
add("diag.i18n", "Çeviri katalogları", "Translation catalogs")

# --- about ------------------------------------------------------------------
add("about.engine", "Motor", "Engine")
add("about.schema", "Şema", "Schema")
add("about.platform", "Platform", "Platform")
add("about.abi", "Mimari", "Architecture")
add("about.description", "RUST CLIENT, Rust ile yazılmış bir çekirdek üzerinde çalışan bir Minecraft Bedrock yardımcı uygulamasıdır. Oyun dosyası dağıtılmaz ve parola toplanmaz.", "RUST CLIENT is a Minecraft Bedrock companion app with a Rust core. No game files are distributed and no passwords are collected.")
add("about.github", "GitHub'da aç", "Open on GitHub")
add("about.legal", "RUST CLIENT bağımsız bir projedir. Minecraft ve Microsoft, Mojang Studios ve Microsoft Corporation'ın tescilli markalarıdır.", "RUST CLIENT is an independent project. Minecraft and Microsoft are trademarks of Mojang Studios and Microsoft Corporation.")

# --- onboarding -------------------------------------------------------------
add("onboarding.1.title", "RUST CLIENT'e hoş geldin", "Welcome to RUST CLIENT")
add("onboarding.1.body", "Tek bir yerden HUD yerleşimini, kontrolleri ve performansı yönet. Her şey cihazında kalır.", "Manage your HUD layout, controls and performance from one place. Everything stays on your device.")
add("onboarding.2.title", "Görsel HUD düzenleyici", "Visual HUD editor")
add("onboarding.2.body", "Öğeleri sürükle, ızgaraya yapıştır, hizalama kılavuzlarıyla yerleştir ve birden çok profilde sakla.", "Drag elements, snap to the grid, align them with guides and store layouts in multiple profiles.")
add("onboarding.3.title", "Gerçek ölçümler", "Real measurements")
add("onboarding.3.body", "Kare süreleri, RAM, CPU, pil ve termal durum canlı izlenir. Ölçemediğimiz hiçbir değeri göstermeyiz.", "Frame times, RAM, CPU, battery and thermal state are tracked live. We never show a value we cannot measure.")
add("onboarding.4.title", "Dil ve yüzen arayüz", "Language and overlay")
add("onboarding.4.body", "Türkçe veya İngilizce çalış; istersen Minecraft üzerinde yüzen RUST CLIENT düğmesini aç.", "Run in Turkish or English; optionally enable the floating RUST CLIENT button over Minecraft.")
add("onboarding.skip", "Atla", "Skip")
add("onboarding.start", "Başla", "Start")
add("onboarding.language_pick", "Dil", "Language")


def main():
    os.makedirs(OUT, exist_ok=True)
    tr = {k: t for k, t, _ in K}
    en = {k: e for k, _, e in K}
    assert len(tr) == len(K) == len(en), "duplicate keys"
    with open(os.path.join(OUT, "strings-tr.json"), "w", encoding="utf-8") as f:
        json.dump(tr, f, ensure_ascii=False, indent=2, sort_keys=True)
        f.write("\n")
    with open(os.path.join(OUT, "strings-en.json"), "w", encoding="utf-8") as f:
        json.dump(en, f, ensure_ascii=False, indent=2, sort_keys=True)
        f.write("\n")
    print(f"wrote {len(K)} keys")


if __name__ == "__main__":
    main()
