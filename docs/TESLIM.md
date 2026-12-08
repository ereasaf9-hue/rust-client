# RUST CLIENT — Teslim Özeti (v1.1.0)

## Yayın durumu

v1.1.0 ARM64 APK'sı yerel ortamda build edildi ve imza, paket kimliği, versionCode, native kitaplık ve SHA-256 kontrollerinden geçti. Değişiklikler henüz GitHub'a push edilmedi; GitHub Actions ve resmi Release yayını tamamlandığında bu belge indirilebilir yayın bağlantısıyla güncellenecek.

- Depo: https://github.com/ereasaf9-hue/rust-client
- Planlanan sürüm: `v1.1.0`
- Planlanan APK: `Rust-Client-arm64-v8a.apk`
- Yerel APK boyutu: 3.285.585 bayt
- Yerel APK SHA-256: `08d7312fe666c008f0e670f4b85df3e00edd48e1e2f8a112cf17c7e0e0e727f3`
- Paket: `com.aether.client` (eski kurulumlarla uyumluluk için korunmuştur), versionCode 9, versionName 1.1.0
- ABI: arm64-v8a · minSdk 30 (Android 11) · targetSdk 35
- İmza sertifikası SHA-256: `b31bb745864baa85776f707dbf74959fae503b738dfc7ed60aad1fe2ebb9bd0a`; önceki sürümle aynı

## Doğrulananlar

`cargo fmt --check`, Rust workspace clippy (`-D warnings`) ve testleri başarılıdır (38 core + 4 JNI). Android `testDebugUnitTest`, `lintDebug`, `assembleDebug` ve `assembleRelease` başarılıdır; 37 JVM testi geçmiştir. TR/EN katalogları 523 anahtar ve 10 dinamik önek için kontrol edildi. APK içinde `lib/arm64-v8a/libaether.so` bulundu ve APK imza doğrulamasından geçti.

## Kurulum ve çalışma sınırları

Yayın tamamlanınca APK ile `.sha256` dosyasını GitHub Release sayfasından indirip checksum'ı doğrulayın. Android, indirme yapılan kaynak için ayrıca kurulum izni isteyebilir. RUST CLIENT Microsoft parolası istemez.

Minecraft uygulaması Android'in herkese açık launcher intent'iyle başlatılır. İsteğe bağlı yüzen panel, kullanıcının verdiği `SYSTEM_ALERT_WINDOW` izniyle açılan ayrı bir Android penceresidir; oyun içine render olmaz ve oyunun iç verisine/dokunuşlarına erişmez. HUD düzeni uygulama içinde saklanan önizlemedir. Gerçek cihaz sensörü olarak jiroskop okunabilir, ancak verisi Minecraft'a uygulanmaz.

Android 11+ fiziksel cihaz/emülatör üzerinde bu sürüm için çalışma zamanı testi yapılmamıştır. Bedrock 1.26.60+ hedef sürüm aralığıdır; test edilmemiş sürüm ve cihaz uyumluluğu garanti edilmez. Teknik kaynak ve sınırlar: [`ANDROID-INTEGRATION-RESEARCH.md`](ANDROID-INTEGRATION-RESEARCH.md), [`OVERLAY.md`](OVERLAY.md), [`PRIVACY.md`](PRIVACY.md).
