# RUST CLIENT

RUST CLIENT, Android 11+ (arm64-v8a) için hazırlanmış resmi olmayan Minecraft Bedrock yardımcı uygulamasıdır. Rust çekirdeği kalıcı yapılandırma ve profil verilerini, HUD düzeni matematiğini, yerel istatistikleri ve yerelleştirme desteğini yönetir. Android ekranları Jetpack Compose/Kotlin ile sunulur; Kotlin ayrıca Android yaşam döngüsü ve sistem API'leriyle bağlantıyı sağlar. Minecraft, Android'in herkese açık uygulama başlatma intent'iyle açılır. İstenirse kullanıcının izniyle ayrı bir Android kayan penceresi gösterilir.

RUST CLIENT Minecraft'ın içine çizim yapmaz, oyun belleğini incelemez, oyuna dokunma enjekte etmez, Android güvenlik kısıtlarını aşmaz ve oyun dosyası dağıtmaz. Minecraft Bedrock 1.26.60+ uyumluluk hedefidir; tüm oyun ve cihaz sürümlerinde doğrulandığı anlamına gelmez.

## Kurulum

[En son sürümden](https://github.com/ereasaf9-hue/rust-client/releases/latest) `Rust-Client-arm64-v8a.apk` ve checksum dosyasını indirin. Kurmadan önce checksum'ı doğrulayın. Android, indirdiğiniz tarayıcıya veya dosya yöneticisine bu kaynaktan uygulama kurma izni isteyebilir. RUST CLIENT Microsoft parolası istemez ve Minecraft dosyası içermez.

```sh
sha256sum -c Rust-Client-arm64-v8a.apk.sha256
adb install Rust-Client-arm64-v8a.apk
```

Gereksinimler: Android 11 (API 30) veya daha yenisi, arm64-v8a ve yaklaşık 5 MB depolama.

## Özellikler ve sınırlar

- **Minecraft başlatma:** Kurulu Minecraft'ı Android'in herkese açık launcher intent'iyle açar. Paket bulunamadığında, başlatma etkinliği olmadığında veya Android başlatmayı reddettiğinde buna uygun mesaj gösterir.
- **Kayan yardımcı panel:** İsteğe bağlı, sürüklenebilir RUST CLIENT düğmesi ve diğer uygulamaların üzerinde açılan kompakt panel. Android'in “diğer uygulamaların üzerinde göster” özel izni gerekir. Bu izin yoksa oyun yine başlatılabilir. Panel ayrı Android penceresidir; oyun içi ClickGUI değildir.
- **HUD editörü:** Uygulama içinde bir önizleme düzenler ve kaydeder. Düzen Minecraft'a aktarılmaz veya Minecraft içinde çizilmez.
- **Modüller:** Her öğe Active, Preview veya Unavailable olarak işaretlenir. Active öğeler RUST CLIENT içinde çalışır; Preview öğeleri uygulama içi ayarları saklar/gösterir. Minecraft'ın özel oyun verisine ihtiyaç duyanlar uydurma değer göstermez.
- **Cihaz telemetrisi:** Uygulamanın kendi frame ölçümünü ve cihazın desteklediği sistem/sensör verilerini kullanır. Gyroscope okumaları yardımcı uygulamada kullanılabilir, Minecraft kontrolüne enjekte edilmez.
- **Profiller:** Adlandırılmış yerel profiller ve Android'in sistem dosya seçicisi üzerinden içe/dışa aktarma.
- **Dil:** Türkçe ve İngilizce. Sistem dili `tr` veya `az` ise Türkçe, diğer dillerde İngilizce seçilir. System Default/Türkçe/English tercihi kaydedilir ve anında uygulanır.

Android uygulamaları birbirinden yalıtır. RUST CLIENT Minecraft'ın oyun içi FPS, koordinat, can, zırh, ping, dokunma girdisi veya render durumunu okuyamaz. CPS yalnızca RUST CLIENT'in kendi CPS kontrolüne yapılan dokunuşları sayar; oyun tıklamalarını saymaz. Ayrıntılar için [Android entegrasyon araştırması](docs/ANDROID-INTEGRATION-RESEARCH.md) ve [overlay rehberi](docs/OVERLAY.md) belgelerine bakın.

## Mimari

```text
rust/aether-core      sürümlü yapılandırma, doğrulama, profil saklama, HUD matematiği, istatistik, yerelleştirme
rust/aether-jni       dar JNI/JSON sınırı ve yerel istatistik tutamaçları
android/app           Compose arayüzü, yaşam döngüsü, launcher intent'i, izin ve foreground service bağlantısı
scripts/              Rust Android çapraz derleme ve kontroller
```

Mevcut Android `applicationId` (`com.aether.client`) ve JNI kitaplık adı, eski kurulumların üzerine yüklenebilme ve imza uyumluluğu için korunmuştur. Bunlar dahili teknik kimliklerdir; ekranda marka olarak gösterilmez.

## Derleme ve test

```sh
python3 tools/check_i18n.py
cd rust && cargo fmt --check && cargo clippy --workspace --all-targets -- -D warnings && cargo test --workspace
cd ../android && ./gradlew testDebugUnitTest lintDebug assembleDebug assembleRelease
```

Android derlemesi Rust JNI kitaplığını arm64-v8a için çapraz derler. Sürüm imzası Git tarafından izlenmeyen `android/keystore.properties` dosyasından veya `AETHER_KEYSTORE_FILE`, `AETHER_KEYSTORE_PASSWORD`, `AETHER_KEY_ALIAS` ve `AETHER_KEY_PASSWORD` ortam değişkenlerinden alınır. CI'da anahtarlar GitHub Actions Secrets içinde tutulmalıdır; imzasız APK yayımlanmaz.

## Sürümler

`v*` etiketi `.github/workflows/release.yml` akışını çalıştırır. Yayın; Rust testleri, Android birim testleri, imzalı ARM64 APK, paket/kitaplık denetimi, imza doğrulaması ve SHA-256 checksum aşamalarını geçmelidir. Artefakt adı `Rust-Client-arm64-v8a.apk` olur.

## Gizlilik

Ayarlar ve profiller uygulamanın özel alanında saklanır. Hesap, analitik veya çökme raporlama SDK'sı yoktur. Tek ağ erişimi kullanıcının başlattığı GitHub güncelleme denetimidir. Ayrıntılar: [Gizlilik Politikası](docs/PRIVACY.md).

## Teşekkür ve marka bildirimi

Manrope yazı tipi: Mikhail Sharanda, SIL Open Font License 1.1 (`android/app/src/main/res/font`). Minecraft, Mojang/Microsoft'un ticari markasıdır. RUST CLIENT resmi olmayan bir yardımcı uygulamadır ve Mojang/Microsoft ile bağlantılı değildir.
