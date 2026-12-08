# Aether Client — Teslim Özeti (v1.0.0)

## İndirme

| Öğe | Bağlantı |
| --- | --- |
| Sürüm sayfası | https://github.com/ereasaf9-hue/aether-client/releases/tag/v1.0.0 |
| APK | https://github.com/ereasaf9-hue/aether-client/releases/download/v1.0.0/Aether-Client-arm64-v8a.apk |
| SHA-256 dosyası | https://github.com/ereasaf9-hue/aether-client/releases/download/v1.0.0/Aether-Client-arm64-v8a.apk.sha256 |
| Kaynak depo | https://github.com/ereasaf9-hue/aether-client |

- Dosya: `Aether-Client-arm64-v8a.apk` — 3.286.145 bayt
- SHA-256: `c02ba9690b196e6db8a06cb0b70eb61a5083d9acb140b807fc60ab8f04b900c1`
- Paket: `com.aether.client`, versionCode 4, versionName 1.0.0
- ABI: arm64-v8a · minSdk 30 (Android 11) · targetSdk 35
- İmza: `CN=Aether Client, O=Aether, C=TR` (sertifika SHA-256 `b31bb745…9bd0a`), `apksigner verify` başarılı

## Kurulum

1. APK'yı indir, "bilinmeyen kaynaklara izin ver" onayını ver ve kur.
2. Uygulamayı aç. Dil otomatik belirlenir (Türkçe/Azerice → Türkçe, diğer diller → İngilizce); Ayarlar'dan elle değiştirilebilir.
3. Ana sayfadaki **Minecraft'ı Başlat** düğmesi kurulu Minecraft'ı açar ve uçuşan Aether düğmesini hazırlar.
4. İlk kullanımda Android "diğer uygulamaların üzerinde göster" izni istenir; izin verilmezse panel açılmaz ve arayüz nedeni açıkça yazar.

## Neler var

- **Rust çekirdeği (aether-core):** sürümlü yapılandırma şeması + geçiş, doğrulama, atomik yazma, bozuk dosyadan yedekle kurtarma, profil yönetimi, HUD düzenleme matematiği, FPS/CPS istatistikleri, tr/en katalog birleştirme.
- **JNI katmanı (aether-jni):** 38 + 4 birim testi geçiyor; `clippy -D warnings` ve `fmt` temiz.
- **Kotlin/Compose:** 20 ekran, özel mor tasarım sistemi (#9333EA ailesi), Manrope tipografisi, mikro-etkileşimler, 37 JVM testi (gerçek JNI kütüphanesi üzerinden), `assembleDebug`/`assembleRelease` (R8) başarılı, lint 0 hata.
- **Uçuşan panel:** sürüklenebilir düğme, boyut/opaklık ayarı, konum hatırlama, Compose paneli (Ana sayfa, HUD, CPS, FPS, Jiroskop, Hotbar, Modüller, Ayarlar), gizliyken iş yapmayan servis.
- **HUD düzenleyici:** sürükle-bırak, ızgaraya oturma, hizalama kılavuzları, katman sırası, ölçek/opaklık/yazı boyutu.
- **Performans:** kendi kare ölçümü, CPU/sıcaklık/pil, CPS testi, Dengeli/Performans/Pil Tasarrufu/Özel modları.
- **Profiller:** sınırsız profil, JSON içe/dışa aktarma, aktif profil silinince güvenli geri dönüş.
- **40 modül:** her biri GERÇEK / ÖNİZLEME / KULLANILAMIYOR etiketli ve gerekçeli.

## Dürüst sınırlar

- Android, üçüncü taraf uygulamaların Minecraft'ın iç durumuna (oyun içi FPS, koordinat, can, zırh, ping, bakış yönü) erişmesine izin vermez. Aether bu değerleri uydurmaz; ilgili modülleri "kullanılamıyor" olarak, nedeniyle gösterir.
- Dokunma hassasiyeti, hotbar ve nişangâh ayarları Aether profilinde saklanır ancak oyun sürecine uygulanamaz.
- Microsoft/Xbox girişi uygulanmadı; hiçbir yerde şifre istenmez, oyun dosyası değiştirilmez.
- Bu ortamda emülatör bulunmadığından (KVM yok, arm64 Linux için emülatör paketi yayınlanmıyor) cihaz üstü çalışma zamanı testi yapılamadı; ilk kurulum doğrulaması sende.

## Otomatik sürümler (GitHub Actions)

`.github/workflows/ci.yml` (push/PR: fmt, clippy, testler, debug APK) ve `.github/workflows/release.yml`
(tag: testler → imzalı APK → SHA-256 → GitHub Release) hazır. Ancak GitHub, bu yeni hesap için hosted
runner tahsis etmiyor: işler `ubuntu-latest` etiketiyle 30+ dakika `queued` kalıyor (GitHub durum sayfası
"operational" iken). Hesap tarafında şunları kontrol et:

1. **Settings → Actions → General**: Actions etkin mi, "Allow all actions" seçili mi?
2. **Settings → Billing**: Actions kotası/ödemesi engellenmiş mi? Yeni hesap incelemesi uyarısı var mı?
3. Sorun sürerse GitHub Destek'e "workflow runs stuck in queued state" başlığıyla yaz.

Koşucu tahsisi düzeldiğinde iş akışları değişmeden çalışır. Otomatik imzalı sürüm için depo sırları:

| Sır | Değer |
| --- | --- |
| `AETHER_KEYSTORE_BASE64` | `base64 -w0 aether-release.jks` çıktısı |
| `AETHER_KEYSTORE_PASSWORD` | keystore parolası |
| `AETHER_KEY_ALIAS` | `aether` |
| `AETHER_KEY_PASSWORD` | anahtar parolası |

Sırlar yokken `release.yml` boş bir "unsigned" sürüm yayınlamak yerine sürüm adımını bilinçli olarak atlar.

> İmza anahtarı bu sandbox'ta `/home/ubuntu/secrets/aether-release.jks` yolunda tutuluyor. İstersen
> güvenli aktarım kanalıyla sana iletebilirim; depoya asla commit edilmedi.
