# RUST CLIENT — Teslim Özeti (v1.1.0)

## İndir

- [GitHub Release v1.1.0](https://github.com/ereasaf9-hue/rust-client/releases/tag/v1.1.0)
- [İmzalı ARM64 APK](https://github.com/ereasaf9-hue/rust-client/releases/download/v1.1.0/Rust-Client-arm64-v8a.apk)
- [SHA-256 checksum dosyası](https://github.com/ereasaf9-hue/rust-client/releases/download/v1.1.0/Rust-Client-arm64-v8a.apk.sha256)
- [Kaynak depo](https://github.com/ereasaf9-hue/rust-client)

Dosya `Rust-Client-arm64-v8a.apk`, 3.285.585 bayt. SHA-256: `08d7312fe666c008f0e670f4b85df3e00edd48e1e2f8a112cf17c7e0e0e727f3`. Paket kimliği `com.aether.client` (eski kurulumlarla güncelleme uyumluluğu için korunmuştur), versionCode 9, versionName 1.1.0; ABI arm64-v8a, minSdk 30 (Android 11), targetSdk 35. APK imza sertifikası SHA-256 `b31bb745864baa85776f707dbf74959fae503b738dfc7ed60aad1fe2ebb9bd0a` olup önceki sürümle aynıdır.

İndirilen dosyanın bulunduğu klasörde checksum'ı doğrulayın:

```sh
sha256sum -c Rust-Client-arm64-v8a.apk.sha256
```

## Test ve build

`cargo fmt --check`, Rust workspace clippy (`-D warnings`) ve testleri başarılıdır (38 core + 4 JNI). Android `testDebugUnitTest`, `lintDebug`, `assembleDebug` ve `assembleRelease` başarılıdır; 37 JVM testi geçmiştir. TR/EN katalogları 523 anahtar ve 10 dinamik önek için doğrulandı. APK içindeki `lib/arm64-v8a/libaether.so` ve release sertifikası kontrol edildi. GitHub [push CI](https://github.com/ereasaf9-hue/rust-client/actions/runs/48023047495) da başarılıdır.

GitHub tag Release workflow'u, Actions keystore secret'ı sağlanmadığı için imzalı build/yayın adımını atladı. Bu nedenle CI tarafından üretilmemiş veya imzasız bir APK yayımlamak yerine aynı commit'ten yerelde imzalanmış ve doğrulanmış APK ile checksum GitHub Release'e yüklendi. Gelecek otomatik tag yayınları için `AETHER_KEYSTORE_BASE64`, `AETHER_KEYSTORE_PASSWORD`, `AETHER_KEY_ALIAS` ve `AETHER_KEY_PASSWORD` değerleri depo Settings → Secrets and variables → Actions altında yapılandırılmalıdır.

## Kurulum ve çalışma sınırları

Android, indirme yapılan kaynak için kurulum izni isteyebilir. RUST CLIENT Microsoft parolası istemez.

Minecraft uygulaması Android'in herkese açık launcher intent'iyle başlatılır. İsteğe bağlı yüzen panel, kullanıcının verdiği `SYSTEM_ALERT_WINDOW` izniyle açılan ayrı bir Android penceresidir; oyun içine render olmaz ve oyunun iç verisine/dokunuşlarına erişmez. HUD düzeni uygulama içinde saklanan önizlemedir. Gerçek cihaz sensörü olarak jiroskop okunabilir, ancak verisi Minecraft'a uygulanmaz.

Android 11+ fiziksel cihaz/emülatör üzerinde bu sürüm için çalışma zamanı testi yapılmamıştır. Bedrock 1.26.60+ hedef sürüm aralığıdır; test edilmemiş sürüm ve cihaz uyumluluğu garanti edilmez. Teknik kaynak ve sınırlar: [`ANDROID-INTEGRATION-RESEARCH.md`](ANDROID-INTEGRATION-RESEARCH.md), [`OVERLAY.md`](OVERLAY.md), [`PRIVACY.md`](PRIVACY.md).