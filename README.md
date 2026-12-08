# RUST CLIENT

RUST CLIENT, Android 11+ (arm64-v8a) için hazırlanmış resmi olmayan bir Minecraft Bedrock yardımcı uygulamasıdır. Kurulu Minecraft’ı Android’in normal uygulama başlatma akışıyla açar. Rust çekirdeği uygulama tercihleri, yapılandırma doğrulama ve yerelleştirme gibi gerçek uygulama mantığını yönetir; Android arayüzü Jetpack Compose ile sunulur.

**Bu sürüm Minecraft’ın içine bağlanmaz.** Oyun içinde düğme, ClickGUI veya HUD göstermez; Minecraft’ın FPS, CPS, koordinat, oyuncu ya da render durumuna erişmez. Genel Android overlay servisi ve izni kaldırılmıştır. Uygulamada Minecraft verisi gibi sunulan değerler veya sahte HUD önizlemeleri bulunmaz. Android güvenlik sınırları, Add-On seçenekleri ve Atlas/Flarial için doğrulanabilen yayıncı beyanları [Android entegrasyon araştırmasında](docs/ANDROID-INTEGRATION-RESEARCH.md) ayrıntılıdır.

## Kurulum

[En son sürümden](https://github.com/ereasaf9-hue/rust-client/releases/latest) `Rust-Client-arm64-v8a.apk` ve checksum dosyasını indirin. Kurmadan önce checksum’ı doğrulayın. Android, indirdiğiniz tarayıcıya veya dosya yöneticisine bu kaynaktan uygulama kurma izni isteyebilir. RUST CLIENT Microsoft parolası istemez ve Minecraft dosyası içermez.

```sh
sha256sum -c Rust-Client-arm64-v8a.apk.sha256
adb install Rust-Client-arm64-v8a.apk
```

Gereksinimler: Android 11 (API 30) veya daha yenisi, arm64-v8a ve yaklaşık 5 MB depolama.

## Mevcut işlevler ve sınırlar

- **Minecraft’ı açma:** Kurulu Minecraft Bedrock için Android’in uygulama başlatma intent’ini kullanır. Uygulama yalnızca oyunu başlatmayı ister; oyun içine kod veya arayüz eklemez.
- **Uygulama ayarları:** Dil ve görünüm tercihleri yerel olarak saklanır. Ayarları sıfırlama, yerel yapılandırma profillerini de siler. Sürüm, destek ve güncelleme bilgileri uygulama içinden görülebilir.
- **Oyun entegrasyonu yok:** Modül, ClickGUI, HUD düzenleyici, oyun içi FPS/CPS/ping/koordinat veya genel yüzen pencere sunulmaz. Minecraft kapanınca ayrıca sonlandırılması gereken oyun-içi bir RUST CLIENT oturumu başlatılmaz.
- **Güvenlik:** Android sandbox’ı, Minecraft imza doğrulaması, DRM veya lisans sınırları aşılmaz; süreç enjeksiyonu yapılmaz ve oyun dosyaları değiştirilmez ya da dağıtılmaz.

## Mimari

```text
rust/aether-core      sürümlü yerel yapılandırma, doğrulama, profil işlemleri ve yerelleştirme
rust/aether-jni       dar JNI/JSON sınırı
android/app           Compose uygulama arayüzü, yaşam döngüsü, Minecraft launcher intent’i ve JNI bağlantısı
scripts/              Rust Android çapraz derleme ve kontroller
```

Android `applicationId` (`com.aether.client`) ve JNI kitaplık adı, eski kurulumların imzalı güncelleme olanağını korumak için değiştirilmemiştir. Bunlar dahili teknik kimliklerdir; kullanıcıya görünen marka **RUST CLIENT**’tir. Yapılandırma şeması v2, eski sürümde saklanmış overlay tercihini etkinleştirmeden geçiş yapar.

## Derleme ve test

```sh
python3 tools/check_i18n.py
cd rust && cargo fmt --check && cargo clippy --workspace --all-targets -- -D warnings && cargo test --workspace
cd ../android && ./gradlew testDebugUnitTest lintDebug assembleDebug assembleRelease
```

Android derlemesi Rust JNI kitaplığını arm64-v8a için çapraz derler. Sürüm imzası Git tarafından izlenmeyen `android/keystore.properties` dosyasından veya `AETHER_KEYSTORE_FILE`, `AETHER_KEYSTORE_PASSWORD`, `AETHER_KEY_ALIAS` ve `AETHER_KEY_PASSWORD` ortam değişkenlerinden alınır. İmzasız APK yayımlanmaz.

## Sürümler

`v*` etiketi `.github/workflows/release.yml` akışını çalıştırır. Yayın; Rust testleri, Android birim testleri, imzalı ARM64 APK, paket/kitaplık denetimi, imza doğrulaması ve SHA-256 checksum aşamalarını geçmelidir. Artefakt adı `Rust-Client-arm64-v8a.apk` olur.

## Gizlilik

Ayarlar uygulamanın özel alanında saklanır. Hesap, analitik veya çökme raporlama SDK’sı yoktur. Ağ erişimi, kullanıcının başlattığı GitHub güncelleme denetimiyle sınırlıdır. Ayrıntılar: [Gizlilik Politikası](docs/PRIVACY.md).

## Teşekkür ve marka bildirimi

Manrope yazı tipi: Mikhail Sharanda, SIL Open Font License 1.1 (`android/app/src/main/res/font`). Minecraft, Mojang/Microsoft’un ticari markasıdır. RUST CLIENT resmi olmayan bir yardımcı uygulamadır ve Mojang/Microsoft ile bağlantılı değildir.
