# RUST CLIENT — Gizlilik Politikası

Son güncelleme: 8 Aralık 2026

RUST CLIENT, Android için yerel öncelikli bir yardımcı uygulamadır. Ayarlar ve profiller uygulamanın özel alanında saklanır.

## Cihazda saklananlar

- Uygulama ayarları, HUD önizleme düzeni, modül tercihleri ve yüzen düğmenin konumu: `config.json` ve yerel profil dosyaları.
- Önceki yapılandırmanın yedeği: `config.backup.json`.
- Uygulama bunları bir hesaba veya uzak sunucuya yüklemez.

Uygulamada hesap girişi, reklam kimliği, analitik SDK'sı veya çökme raporlama SDK'sı yoktur. Kişiler, konum, kamera, mikrofon veya kullanım erişimi istenmez.

## Ağ erişimi

`INTERNET` izni yalnızca *Ayarlar → Güncellemeler* ekranından kullanıcı güncelleme denetimini başlattığında kullanılır. Uygulama, bu depodaki son sürüm bilgisini almak için GitHub API'sine tek bir HTTPS GET isteği yapar. GitHub, olağan HTTPS bağlantısında IP adresinizi görebilir; cihaz kimliği ve ayarlar gönderilmez. Güncelleme denetimi kullanılmazsa uygulama ağ isteği yapmaz. İndirilen APK tarayıcıda açılır.

## İzinler

| İzin | Kullanım amacı |
|---|---|
| `SYSTEM_ALERT_WINDOW` | İsteğe bağlı yüzen RUST CLIENT düğmesi ve panelini diğer uygulamaların üzerinde göstermek. Kullanıcıyı Android'in özel izin ayarına yönlendirir; izin verilmezse oyun başlatma özelliği çalışmaya devam eder. |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` | Kullanıcı overlay'i açtıktan sonra Android'in gerektirdiği görünür bildirimle yüzen pencereyi çalıştırmak. |
| `POST_NOTIFICATIONS` | Android 13 ve sonrasında foreground service bildirimini göstermek için. |
| `VIBRATE` | İsteğe bağlı hafif dokunsal geri bildirim. |
| `INTERNET`, `ACCESS_NETWORK_STATE` | Yalnızca kullanıcı tarafından başlatılan sürüm denetimi. |

## Minecraft erişimi

Manifestte yalnızca `com.mojang.minecraftpe` paketi sorgulanır. Bu, Minecraft'ın kurulu olup olmadığını belirlemek ve Android'in herkese açık launcher intent'iyle başlatmak içindir. RUST CLIENT kurulu uygulamaları listelemez, Minecraft dosyalarına erişmez ve oyun içi verileri okumaz.

## Çocuklar, değişiklikler ve iletişim

Uygulama kişisel veri toplamayı amaçlamaz. Gizlilik uygulamasındaki önemli değişiklikler yeni bir sürümle birlikte bu depoda yayımlanır. Sorular için depoda issue açabilirsiniz.
