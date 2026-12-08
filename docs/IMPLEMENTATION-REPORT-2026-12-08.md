# RUST CLIENT — Entegrasyon İnceleme Raporu

**Tarih:** 8 Aralık 2026  
**Depo:** `ereasaf9-hue/rust-client`  
**İncelenen dal:** `main` (`e8021ae`)

## Sonuç

Mevcut proje, Minecraft Bedrock içine bağlanan bir client değildir. Android uygulaması yalnızca kurulu `com.mojang.minecraftpe` paketini standart Android launcher intent'iyle açar. Oyunun render yüzeyine, oyun durumuna veya oyun dokunuşlarına erişen bir Rust/Kotlin/JNI katmanı bulunmuyor.

Bu durum mevcut kodda gizli bir arıza değil, `v1.2.0` sürümünde bilinçli olarak alınmış güvenli mimari karardır. Genel Android overlay, foreground service ve sahte FPS/CPS ölçümleri önceki sürümden çıkarılmıştır. Bu incelemede doğrulanabilir bir yöntem bulunmadığı için oyun içi buton, ClickGUI veya HUD eklenmedi.

## Flarial Android hakkında doğrulanan bulgular

Flarial'ın resmi mobil dokümanı Android uygulamasının Google Play'den kurulmasını, Minecraft'ın ayrı olarak cihazda bulunmasını ve oyunun Flarial üzerinden başlatılmasını söylüyor. Aynı doküman, dünyaya girildikten sonra Android'deki kayan Flarial simgesinin ClickGUI'yi açtığını belirtiyor. Resmi indirme sayfası da Android'in kendi mobil client'ını kullandığını, uygulamanın oyun içi ClickGUI ve HUD modülleri sunduğunu ve Minecraft'ın ayrı gerektiğini açıkça yazıyor.

Flarial'ın resmi kaynakları bu özelliklerin Android'de hangi renderer katmanında çizildiğini, hangi izinlerin kullanıldığını, Minecraft süreciyle nasıl veri alışverişi yapıldığını veya kodun nasıl yüklendiğini açıklamıyor. Flarial Launcher GitHub deposu yalnızca launcher kaynağını içeriyor ve Android client'ın iç entegrasyon kodunu açıklamıyor. Bu nedenle Flarial'ın iç yöntemi hakkında overlay, süreç enjeksiyonu veya başka bir teknik mekanizma kesin gerçek gibi raporlanamaz.

Flarial'ın resmi 25 Temmuz 2026 Android sürüm notları HUD, ClickGUI ve genel rendering performansının iyileştirildiğini bildiriyor. Bu, ürün özelliği beyanıdır; RUST CLIENT içinde aynı yöntemin uygulanabileceğini veya tüm Android/Minecraft sürümlerinde çalışacağını kanıtlamaz.

Microsoft'un resmi Bedrock Script API belgeleri oyun içi behavior/resource pack ve script bağlamları için API yüzeyleri sunuyor. Bu API'ler oyuncu/dünya verileri ve bazı form/HUD metin işlemleri sağlayabilir; ancak harici Android uygulamasını Minecraft renderer'ına ekleyen, sürekli serbest yerleşimli bir ClickGUI/HUD veya resmi FPS ölçer API'si sağlamıyor. Bu nedenle Script API, gelecekte gerçek bir Add-On prototipi için araştırılabilir; mevcut launcher'a birkaç Kotlin/Rust dosyası ekleyerek Flarial eşdeğeri oluşturmaz.

## Mevcut projede bulunan gerçek hata

Başlangıç akışında Minecraft'ın açılması beklenen davranıştır. `HomeScreen.kt` içindeki `vm.launchMinecraft()` yalnızca launcher intent'ini çalıştırır. `AndroidManifest.xml` içinde Minecraft paket görünürlüğü sorgusu vardır; `SYSTEM_ALERT_WINDOW`, foreground-service veya overlay servisi yoktur.

Dolayısıyla şu belirtilerin nedeni tespit edilmiştir:

- Minecraft açılıyor fakat RUST CLIENT arayüzü görünmüyor: çünkü mevcut uygulama oyuna hiçbir arayüz yüklemiyor.
- Minecraft içinde yuvarlak RUST CLIENT butonu görünmüyor: çünkü overlay servisi ve oyun-içi client katmanı özellikle kaldırılmış.
- FPS/CPS/ping/koordinat görünmüyor: Rust'taki istatistik kodu yalnızca uygulama içi/native test mantığıdır; Minecraft frame veya input verisiyle beslenmiyor.

Bu nedenle sorun, eksik bir intent parametresi veya JNI çağrısı değildir. Eksik olan temel katman, Minecraft içinde çalışacak doğrulanabilir bir client/Add-On entegrasyonudur.

## Değiştirilen dosyalar

Bu inceleme sırasında kaynak kodu değiştirilmedi. Doğrulanmamış bir oyun içi entegrasyonu çalışıyormuş gibi gösterecek değişiklik yapılmadı.

Bu rapor yeni dosyadır:

- `docs/IMPLEMENTATION-REPORT-2026-12-08.md`

## Gerçekten çalışan ve doğrulanan özellikler

- Rust çekirdeği ile Kotlin/JNI arasında yapılandırma, profil, yerelleştirme ve JSON sınırı.
- Kurulu Minecraft paketini Android launcher intent'iyle açma.
- Yerel yapılandırma ve profil işlemleri.
- Rust tarafında HUD geometrisi ve yerel istatistik yardımcıları; bunlar Minecraft oyun verisi değildir.
- Rust format, clippy ve workspace testleri.

## Uygulanamayan özellikler ve teknik sebepleri

- Minecraft içi yuvarlak RUST CLIENT butonu: Android uygulama sandbox'ı ve oyun renderer'ına erişim sağlayan doğrulanmış bir API bulunmadığı için mevcut launcher ile yapılamaz. Genel `TYPE_APPLICATION_OVERLAY` kullanmak yalnızca ayrı sistem penceresi olur ve istenen gerçek oyun-içi entegrasyon değildir.
- Minecraft içi ClickGUI: harici uygulama Compose ekranı Minecraft ekranına dönüşmez. Bedrock Script API'nin belgelenen form/UI yüzeyi Flarial'ın serbest yerleşimli client arayüzünü garanti etmiyor.
- Gerçek FPS: resmi Bedrock Script API'de Minecraft renderer FPS verisi doğrulanmadı.
- Gerçek CPS: input olaylarından yaklaşık sayaç türetilebilir, fakat Android dokunuşlarının tamamını yakalayan resmi ve cihazlar arası garanti edilmiş client metriği doğrulanmadı.
- Gerçek ping: ilgili API yüzeyi sürüme bağlı/deneysel olabilir; hedef Android Minecraft sürümü ve cihazla test edilmedi.
- Gerçek koordinat HUD'si: Add-On/script bağlamında oyuncu konumu erişilebilir olabilir, ancak bu depo içinde Add-On yoktur ve Android hedef sürümünde doğrulanmış entegrasyon bulunmaz.
- Microsoft hesap oturumu: RUST CLIENT mevcut hesap tokenlarını okumaz veya kopyalamaz. Bu nedenle Flarial benzeri hesap yönetimi, yetkisiz token erişimi olmadan ayrıca tasarlanmalıdır.

## Derleme ve test sonucu

Başarılı:

- `python3 tools/check_i18n.py`
- `cargo fmt --check`
- `cargo clippy --workspace --all-targets -- -D warnings`
- `cargo test --workspace`: 39 `aether-core` ve 4 JNI testi geçti.

Ortam engeli nedeniyle çalışmayan:

- `android/gradlew testDebugUnitTest lintDebug assembleDebug assembleRelease`
- Hata: Android SDK konumu bulunamadı. `ANDROID_HOME` ayarlı değil ve `android/local.properties` içinde `sdk.dir` yok.

Bu nedenle bu çalışma alanında yeni Android APK'sı veya gerçek cihaz testi sonucu iddia edilemez.

## Gerçek cihaz testleri

ADB veya Android cihaz/emülatör bağlı değil. Aşağıdaki testler yapılamadı:

1. RUST CLIENT'in cihazda açılması.
2. Minecraft'ın cihazda başlatılması.
3. Oyun içi buton ve ClickGUI davranışı.
4. Oyun verisine dayalı HUD ölçümleri.
5. Minecraft kapanınca yaşam döngüsü davranışı.
6. TikTok, YouTube ve ana ekranda overlay görünürlüğü.
7. Oturum ve ayarların yeniden başlatma sonrası korunması.

## Kaynaklar

- [1]: https://flarial.xyz/docs/troubleshooting-mobile-beta/ "Flarial Mobile Troubleshooting"
- [2]: https://flarial.xyz/download/ "Flarial Official Download and Android Setup"
- [3]: https://flarial.xyz/changelog/2026-07-25-android-1-2-3/ "Flarial Android 1.2.3 Changelog"
- [4]: https://flarial.xyz/ "Flarial Official Product Page"
- [5]: https://github.com/flarialmc/Flarial.Launcher "Flarial Launcher Source Repository"
- [6]: https://learn.microsoft.com/en-us/minecraft/creator/scriptapi/?view=minecraft-bedrock-stable "Minecraft Bedrock Script API Reference"
- [7]: https://developer.android.com/reference/android/view/WindowManager.LayoutParams#TYPE_APPLICATION_OVERLAY "Android TYPE_APPLICATION_OVERLAY"

## Uygulanan Bedrock prototipi

Yeni `addons/` altında resmi Bedrock Script API yüzeylerine dayanan bir prototip eklendi. `rust-client-bedrock-prototype.mcaddon` behavior ve resource pack manifestlerini birlikte içerir. Behavior pack, `player.location` ile gerçek koordinatları okur, `ScreenDisplay.setActionBar` ile Minecraft'ın desteklediği actionbar alanında HUD gösterir ve `ActionFormData` ile oyun içi RUST CLIENT menüsü açar. Menü koordinat HUD'sini ve actionbar HUD'sini açıp kapatır; bu tercihler `world.setDynamicProperty` ile dünya oturumları arasında saklanır.

Prototip menüsü, desteklenen `itemUse` olayı üzerinden pusula kullanıldığında açılır. Bu, gerçek Minecraft içi davranıştır; ancak Flarial'ın sürekli kayan yuvarlak simgesinin eşdeğeri değildir. Bedrock Script API ile doğrulanmış serbest yerleşimli canvas veya Android uygulamasından Minecraft renderer'ına eklenen widget bulunmadığı için bu özellik taklit edilmedi.

Prototipte FPS, CPS ve ping gösterilmez. Bu değerleri gerçek oyun verisi olmadan göstermek yanlış olur. Aynı şekilde actionbar serbest yerleşimli/sürüklenebilir HUD olarak sunulmaz. Bu ayrımlar prototip README'sinde de yazılıdır.

### Prototip dosyaları

- `addons/rust-client-behavior/manifest.json`
- `addons/rust-client-behavior/scripts/main.js`
- `addons/rust-client-behavior/README.md`
- `addons/rust-client-resource/manifest.json`
- `dist/rust-client-bedrock-prototype.mcaddon`

### Prototip doğrulaması

- `node --check addons/rust-client-behavior/scripts/main.js` başarılı.
- `.mcaddon` ZIP bütünlüğü `unzip -t` ile başarılı.
- SHA-256: `ea9010082637d4a790b1588595754f40a64fa3134c7bb74146be8a9e5d6b5478`.
- Android SDK ve gerçek Bedrock cihazı bulunmadığı için Minecraft içi çalışma testi yapılmadı; bu paket statik/sözdizimi doğrulamasından geçmiş prototip olarak sunuluyor.
