# RUST CLIENT kayan yardımcı paneli

Yüzen düğme ve panel, Minecraft'ın üstünde çalışan ayrı bir Android sistem penceresidir. Minecraft'a çizilmez ve oyun sürecine erişmez.

## İzin ve başlatma

Overlay varsayılan olarak kapalıdır. Açılırken kullanıcıya `SYSTEM_ALERT_WINDOW` özel izninin amacı açıklanır ve Android ayarlarına yönlendirilir. Geri dönüldüğünde izin yeniden kontrol edilir. İzin verilmezse düğme gösterilmez; Minecraft'ı başlatma işlevi yine kullanılabilir.

Minecraft başlatma düğmesine kullanıcı uygulama görünürken basar. Overlay tercih edilmiş ve izni verilmişse servis önce başlatılmaya çalışılır, ardından Minecraft Android'in herkese açık başlatma intent'iyle açılır. Android foreground service veya pencere oluşturmayı reddederse oyun başlatma akışı overlay'e bağlı değildir; oyun overlay olmadan da açılabilir. Android 15 ve üretici yazılımı kısıtları nedeniyle overlay her cihazda garanti edilemez.

Android 13+ bildirim izni foreground service bildirimi için istenebilir. Bu bildirim Android'in servis görünürlüğü kuralının bir parçasıdır. İzin/servis kısıtları için uygulamanın *Ayarlar → Kayan arayüz* açıklamasına bakın.

## Pencere ve dokunma davranışı

| Pencere | Android davranışı |
|---|---|
| Düğme | `TYPE_APPLICATION_OVERLAY`, odak almayan küçük pencere. Boyutu, saydamlığı ve son konumu saklanır. |
| Panel | Yalnızca açıkken oluşturulan kompakt Compose penceresi. Kapatma, geri tuşu ve dış alana dokunma desteklenir. |
| Arka plan | Servis, Android'in gerektirdiği bildirimle çalışır; panel kapalıyken periyodik değer okuma döngüsü çalışmaz. |

Düğme kendi sınırları dışındaki dokunuşları yakalamaz. Panel açıkken dış alanı kapatma için kullanılan scrim dokunuşu alır; oyun girişi enjekte edilmez. Düğme sürüklenebilir ve konumu döndürme/çözünürlük değişimlerinde normalize koordinatla saklanır. Gizlenen düğme uygulamanın overlay ayarlarından geri getirilebilir.

## Gerçek ve desteklenmeyen veriler

**RUST CLIENT içinde çalışanlar:** cihazın kendi sensör verisi, uygulamanın kendi frame ölçümü, yardımcı panelin CPS pedine yapılan dokunuşlar, HUD önizlemesi, düzen ve profil kaydı. Gyroscope ayarı cihaz sensörünü kullanabilir; Minecraft'a kontrol verisi uyguladığı anlamına gelmez.

**Minecraft verisi olarak sunulmayanlar:** oyun içi FPS, koordinat, can, zırh, ping, tıklama ve render durumu. Android üçüncü taraf overlay'e bunları vermez. Bu verileri isteyen modüller `Unavailable` durumunda gösterilir; önizleme modülleri ise yalnızca uygulama içi ayarları saklar.

## Bilinen sınırlamalar

- OEM pil/arka plan yönetimi servisi durdurabilir; overlay kullanıcı izni ve cihaz politikalarına bağlıdır.
- Overlay kilit ekranı veya sistem izin ekranının üzerinde gösterilemez.
- Bölünmüş ekran ve serbest pencere düzeninde düğme ekran sınırlarına göre konumlanır.
- Android 11+ fiziksel cihaz testi bu sürüm için yapılmamıştır; uygulamanın testleri build ortamındaki otomatik testlerdir.
