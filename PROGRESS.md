# RUST CLIENT — Geliştirme Günlüğü

Depo: [ereasaf9-hue/rust-client](https://github.com/ereasaf9-hue/rust-client). Bu günlük doğrulanmış kod, test ve yayın durumunu kaydeder.

## Durum

| Alan | Durum |
|---|---|
| Rust çekirdeği ve JNI | Yapılandırma/profil, HUD düzeni matematiği, yerel istatistik ve i18n mantığı Rust tarafında. `cargo fmt --check`, clippy ve testler başarılı; 39 core + 4 JNI testi geçti. |
| Android uygulaması | Sade RUST CLIENT launcher ve uygulama ayarları. 37 Android JVM testi, `lintDebug`, debug ve release APK derlemeleri başarılı. |
| Minecraft entegrasyonu | Bu sürümde yok. Uygulama Minecraft’ı standart Android launcher intent’iyle açar; oyun-içi düğme, ClickGUI, HUD veya oyun metriği sunmaz. |
| Genel overlay | Kayan düğme/panel, izin akışı, foreground service ve manifest kayıtları kaldırıldı. Şema v2 eski overlay tercihini kapalıya dönüştürür. |
| Yerelleştirme | Türkçe/İngilizce kataloglar; 471 anahtar ve 1 dinamik önek doğrulandı. |
| v1.2.0 Release | [Yayımlandı](https://github.com/ereasaf9-hue/rust-client/releases/tag/v1.2.0); imzalı APK ve SHA-256 varlığı indirip yeniden doğrulandı. Etiket commit `55111be` üzerindedir. |
| GitHub CI | Kod commit’i `55111be` için [CI çalışması 48032156122](https://github.com/ereasaf9-hue/rust-client/actions/runs/48032156122) başarılıdır. |
| Cihaz doğrulaması | Android cihaz/emülatör bağlı değil (`adb` mevcut değil). Gerçek cihaz ve Minecraft-içi davranış test edilmedi. |

## v1.2.0 test, build ve artefakt

Yerelleştirme üretimi ve `python3 tools/check_i18n.py` başarılı oldu; Türkçe/İngilizce kataloglarda 471 anahtar ve 1 dinamik önek doğrulandı. `git diff --check` de geçti.

Rust doğrulaması (`cargo fmt --check`, `cargo clippy --workspace --all-targets -- -D warnings` ve `cargo test --workspace`) başarılıdır: 39 `aether-core` ve 4 JNI testi geçti. Android doğrulaması `(cd android && ./gradlew testDebugUnitTest lintDebug assembleDebug assembleRelease --stacktrace)` ile başarılıdır: 37 Android JVM testi geçti; lint ile debug ve release derlemeleri tamamlandı. Gradle yalnızca `android.defaults.buildfeatures.buildconfig=true` özelliğinin ileride kaldırılacağına dair deprecation uyarısı verdi; bu sürümde derleme/lint hatası oluşturmadı.

İmzalı APK [`dist/release-v1.2.0/Rust-Client-arm64-v8a.apk`](dist/release-v1.2.0/Rust-Client-arm64-v8a.apk) konumundadır. Boyutu 2.692.945 bayttır; paket `com.aether.client`, versionCode 10, versionName 1.2.0, minSdk 30, targetSdk 35 ve ABI `arm64-v8a` değerlerine sahiptir. İçinde `lib/arm64-v8a/libaether.so` bulunur. `apksigner verify` başarılıdır. Sertifika SHA-256 `b31bb745864baa85776f707dbf74959fae503b738dfc7ed60aad1fe2ebb9bd0a`; yayımlanmış v1.1.0 APK’sının sertifika parmak iziyle eşleşir.

APK SHA-256 değeri `f2b3c972a7763677ca2c81e8a4e8506620fe7006646deb49544836ea1d927b8e` olup [`dist/release-v1.2.0/Rust-Client-arm64-v8a.apk.sha256`](dist/release-v1.2.0/Rust-Client-arm64-v8a.apk.sha256) içinde kayıtlıdır ve `sha256sum -c` ile doğrulanmıştır. GitHub Release’ten indirilen APK checksum kontrolünü geçti, yerel APK ile byte-byte eşleşti ve aynı sertifika parmak iziyle imzalı bulundu. Eski `dist/Rust-Client-arm64-v8a.apk.sha256` dosyasına dokunulmadı.

GitHub Release workflow’u (`48032706054`) başarıyla sona erdi; ancak depo Actions imza sırları mevcut olmadığından “Build and publish signed APK” işi atlandı. Bu nedenle doğrulanmış yerel imzalı APK ve checksum v1.2.0 Release’ine elle yüklendi. Bu yayının otomatik tekrarı için `AETHER_KEYSTORE_BASE64`, `AETHER_KEYSTORE_PASSWORD`, `AETHER_KEY_ALIAS` ve `AETHER_KEY_PASSWORD` GitHub Actions secrets olarak tanımlanmalıdır.

## Mimari ve ürün sınırı

Rust; sürümlü yapılandırma (şema v2), profil işlemleri, doğrulama, HUD düzeni matematiği, yerel istatistik ve yerelleştirme mantığının sahibidir. Kotlin; Activity/lifecycle, Compose arayüzü, standart Minecraft launcher intent’i ve JNI bağlantısını yönetir. `com.aether.client` teknik applicationId ve JNI isimleri imzalı güncellemeleri korumak için tutuldu; kullanıcıya görünen marka **RUST CLIENT**’tir.

Ana ekran kurulu Minecraft’ı normal Android uygulama başlatma akışıyla açar ve gerekli başlatma durumunu bildirir. Bu eylem oyuna kod yüklemez veya Minecraft’ın renderer/state verisine erişim sağlamaz. Uygulama artık genel `TYPE_APPLICATION_OVERLAY` penceresi, özel overlay izni veya foreground service içermez; Minecraft önde mi diye paket kontrolü yapan bir pencere de kullanılmaz.

Android ayar ekranında yalnızca gerçekten uygulanan görünüm tercihleri ve yerel ayar/profil sıfırlama işlemi bırakıldı. Sıfırlama Rust `ConfigStore::wipe()` kapsamındaki yerel profilleri de siler. Minecraft FPS/CPS, ping, koordinat, oyuncu verisi, ClickGUI veya oyun-içi HUD gösterilmez. Overlay’in önceki FPS/CPS davranışı ve Android güvenlik sınırları, Atlas/Flarial yayıncı beyanlarıyla birlikte [`docs/ANDROID-INTEGRATION-RESEARCH.md`](docs/ANDROID-INTEGRATION-RESEARCH.md) içinde kaynaklandırılmıştır. Overlay kararı [`docs/OVERLAY.md`](docs/OVERLAY.md) içinde açıklanır.

Root, imza/DRM/lisans atlatma veya yetkisiz süreç enjeksiyonu kullanılmaz; Microsoft parolası istenmez ve oyun dosyaları değiştirilmez/dağıtılmaz.

## Doğrulama sınırları ve kalan işler

Android SDK build/test ortamı gerçek cihaz değildir. `adb` bulunmadığından Android 11+ cihazda açılış, Minecraft’ın gerçekten başlaması, dokunma/yaşam döngüsü veya cihaz uyumluluğu test edilmedi.

Minecraft içi entegrasyon bu sürümün kapsamına dahil değildir; bu yüzden oyun-içi buton, ClickGUI, HUD, FPS/CPS veya başka oyun verisi için destek iddiası yoktur. Başka uygulamalarda overlay görünmediği sonucu da oyun testiyle kanıtlanmış değildir; manifest/uygulama yüzeyi genel overlay’i kaldıracak şekilde kontrol edilmiştir. Microsoft Bedrock Add-On/Script API olası gelecek araştırma alanıdır; bu depoda entegrasyon yoktur ve özellik/Android sürüm uyumluluğu hedef cihaz ve oyun sürümünde ayrıca doğrulanmalıdır.

Önceki sürüm korunmuştur: [v1.1.0 Release](https://github.com/ereasaf9-hue/rust-client/releases/tag/v1.1.0).