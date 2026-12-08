# RUST CLIENT — Geliştirme Günlüğü

Depo: [ereasaf9-hue/rust-client](https://github.com/ereasaf9-hue/rust-client). Bu günlük her sürümde gerçek test/build sonuçlarıyla güncellenir.

## Durum

| Alan | Durum |
|---|---|
| Rust çekirdeği ve JNI | Yapılandırma/profil, HUD düzeni matematiği, yerel istatistik ve i18n çekirdeği tamamlandı. 38 core + 4 JNI testi geçti; fmt ve clippy temiz. |
| Android/Compose | RUST CLIENT markası ve Home / Modules / Settings akışı hazır. 37 JVM testi geçti; lint, debug ve release build başarılı. |
| Kayan panel | Android sistem penceresi ve foreground service uygulanmış; Android 11+ gerçek cihaz doğrulaması bekliyor. |
| Dil | TR/EN, `tr` ve `az` sistem dili Türkçe; 523 anahtar ve 10 dinamik önek doğrulandı. |
| v1.1.0 APK | Yerel imzalı ARM64 APK doğrulandı; GitHub'a push, Actions ve release yayını bekliyor. |

## v1.1.0 yerel build ve testleri

- `cargo fmt --check`, `cargo clippy --workspace --all-targets -- -D warnings` ve `cargo test --workspace`: başarılı; 38 `aether-core` + 4 JNI testi geçti.
- Android: `./gradlew testDebugUnitTest lintDebug assembleDebug assembleRelease -Prustclient.versionCode=9 -Prustclient.versionName=1.1.0 --stacktrace`: başarılı.
- `python3 scripts/gen_strings.py` ve `python3 tools/check_i18n.py`: başarılı; TR/EN kataloglarında 523 anahtar, 10 dinamik önek.
- APK: `dist/Rust-Client-arm64-v8a.apk`, 3.285.585 bayt; `com.aether.client`, versionCode 9, versionName 1.1.0, minSdk 30, targetSdk 35, ABI `arm64-v8a`.
- APK içindeki `lib/arm64-v8a/libaether.so` bulundu. `apksigner verify` başarılı; sertifika SHA-256 `b31bb745864baa85776f707dbf74959fae503b738dfc7ed60aad1fe2ebb9bd0a`, önceki yayınla aynı.
- APK SHA-256: `08d7312fe666c008f0e670f4b85df3e00edd48e1e2f8a112cf17c7e0e0e727f3`. Checksum dosyası `dist/Rust-Client-arm64-v8a.apk.sha256`.
- Çalışma ağacında `git diff --check` temiz. GitHub'a henüz push/tag yapılmadı; Actions ve v1.1.0 Release doğrulaması bekliyor.

## Mimari ve güvenlik kararları

- Rust; sürümlü config ve profil işlemleri, veri doğrulama, HUD düzeni matematiği, cihaz istatistikleri ve yerelleştirme çözümlemesinin sahibidir. Kotlin; Activity/lifecycle, Compose UI, Minecraft launcher intent'i, izin/foreground-service ve JNI bağlantısını yönetir.
- `com.aether.client` Android applicationId'si ve JNI teknik adları eski kurulumlara imzalı güncelleme olanağını korumak için değiştirilmedi; kullanıcıya görünen marka RUST CLIENT'tir.
- Minecraft kuruluysa Android launcher intent'i çağrılır. Kurulu değil, launcher etkinliği yok veya Android açmayı reddetti durumları ayrı mesajlanır. Overlay servis hatası Minecraft başlatımını engellemez.
- Yüzen panel ayrı Android sistem penceresidir; Minecraft içine çizim yapmaz, oyun belleği/dokunma girdisi/verisine erişmez. HUD düzeni uygulama içinde saklanan önizlemedir. Oyun içi FPS, koordinat, can, zırh, ping ve benzeri değerler uydurulmaz.
- Gyroscope gerçek cihaz sensörünü okuyabilir; veriyi Minecraft kontrolüne uygulamaz. CPS yalnızca RUST CLIENT'in kendi kontrolüne dokunuşları sayar.
- Microsoft parolası toplanmaz; oyun dosyaları değiştirilmez veya dağıtılmaz; root, imza/DRM atlatma ya da süreç enjeksiyonu yoktur.

## Bilinen doğrulama sınırları

Android 11+ gerçek cihaz veya emülatör üzerinde açılış, Minecraft başlatma, overlay/taşıma, panel etkileşimi, HUD, profil, dil ve servis duruşu test edilmedi. Android overlay özel izni gerekir; izin verilmezse Minecraft başlatma çalışır, yüzen panel kapalı kalır. Minecraft Bedrock 1.26.60+ yalnızca başlangıç uyumluluk hedefidir; test edilmemiş cihaz/sürüm uyumluluğu garanti edilmez. Atlas/Flarial karşılaştırması ve Android/Minecraft sınırları kaynaklarıyla [`docs/ANDROID-INTEGRATION-RESEARCH.md`](docs/ANDROID-INTEGRATION-RESEARCH.md) içinde belgelenmiştir.

## Yayın geçmişi ve sonraki adım

Önceki `v1.0.0` yayını korunmuştur: [RUST CLIENT deposundaki v1.0.0](https://github.com/ereasaf9-hue/rust-client/releases/tag/v1.0.0). Bu çalışma için sıradaki adım, doğrulanmış değişiklikleri `main` dalına push etmek, CI sonucunu kontrol etmek, sonra `v1.1.0` etiketli imzalı release'i üretip APK ve SHA-256 artefaktlarını doğrulamaktır. Başarısız build yayımlanmayacaktır.
