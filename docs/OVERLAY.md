# Android overlay ve oyun entegrasyonu durumu

RUST CLIENT’ın önceki sürümünde `TYPE_APPLICATION_OVERLAY` kullanan, uygulama dışına çizilen bir kayan düğme ve panel vardı. Bu bir Minecraft-içi arayüz değildi: Minecraft renderer’ına, oyun durumuna veya oyun dokunuşlarına bağlanmıyordu. Paneldeki FPS, RUST CLIENT penceresinin kendi kare ölçümüydü; CPS sayacı yalnızca paneldeki kendi CPS alanına dokunmayı sayıyordu. Bunlar Minecraft ölçümü değildi.

Bu genel overlay mimarisi mevcut sürümden kaldırıldı. Android manifestinde `SYSTEM_ALERT_WINDOW` veya foreground-service izni ve overlay service kaydı yoktur. Overlay düğmesi, izin akışı, panel ve modül/HUD/performance/kontrol ekranları uygulama arayüzünden çıkarılmıştır. Uygulama Minecraft’ı Android’in normal launcher intent’iyle açar; başka uygulamaların üzerinde RUST CLIENT penceresi göstermez.

## Gerçek entegrasyon sınırı

Android uygulamaları sandbox sınırıyla ayrıdır. Bir uygulamanın başka uygulamayı launcher intent’iyle açması, oyunun renderer’ına veya belleğine erişim vermez. Paket adını ya da önde olan uygulamayı izleyerek overlay’i yalnız Minecraft açıkken göstermek de gerçek oyun-içi entegrasyon oluşturmaz.

Microsoft’un Bedrock Add-On ve Script API yolları bazı oyuncu/dünya verileri, olaylar, HUD metin/görünürlük işlemleri ve diyalog formları sağlar. Genel amaçlı, sürekli çizilen ClickGUI/HUD veya resmî FPS sayacı doğrulanmış değildir; ping API’si deneysel olarak belgelenmiştir. Bu yolların Android’de hedeflenen oyun sürümü ve cihazlarla uyumu test edilmeden desteklenmiş sayılmaz. Atlas ve Flarial’ın Android özellikleri yayımlayıcı beyanı olarak raporlanmıştır; iç uygulama yöntemleri kamuya açık kaynaklardan doğrulanmamıştır.

Bu sürüm gerçek oyun-içi entegrasyon sunmaz. Bu nedenle sahte HUD, test amaçlı oyun değerleri veya oyun-içi modül kontrolleri gösterilmez. Eski yapılandırma dosyalarında bulunan overlay etkinleştirme tercihi şema v2 geçişinde devre dışı bırakılır.

Kaynaklar ve ayrıntılı kanıt ayrımı: [Android Bedrock entegrasyon araştırması](ANDROID-INTEGRATION-RESEARCH.md).
