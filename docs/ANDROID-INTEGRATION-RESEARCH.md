# Android ve Minecraft entegrasyon araştırması

**Tarih:** 8 Aralık 2026

## Atlas ve Flarial'ın kamuya açık Android akışı

Atlas'ın resmî sitesi Android ve iOS için mobil bir Bedrock istemcisi sunduğunu, Android uygulamasından Minecraft'ı başlatıp menüyü oyun içinde açtığını ve özelleştirilebilir modüller sağladığını söylüyor. Google Play açıklaması ayrıca uygulamayı Minecraft launcher'ı olarak tanımlıyor ve dokunmatik üstü kayan düğme, FPS/CPS göstergeleri, minimap, zoom ve çevre görselleştirmeleri gibi özellikleri listeliyor. Bunlar ürünün yayımlanmış iddialarıdır; Atlas'ın Android uygulamasının özel süreçteki teknik uygulaması veya izin listesi olarak yorumlanmamalı. [1] [2]

Flarial'ın resmî Android kılavuzu, kullanıcıya uygulamayı Google Play'den kurmasını, Flarial içinden Minecraft'ı başlatmasını, dünyaya katılmasını ve Flarial simgesine dokunarak menüyü açmasını söylüyor. Flarial FAQ da Android'in kendine ait uygulaması olduğunu belirtiyor. Resmî Android dokümanları deneyimin hangi Android API'si, oyun sağlayıcısı sözleşmesi veya özel entegrasyonla sağlandığını açıklamıyor. Masaüstü sürümde DLL/injector yönergeleri bulunması Android'de aynı yöntemin kullanıldığını kanıtlamaz; RUST CLIENT bu yöntemi taklit etmez. [3] [4]

**Araştırma sonucu:** Atlas/Flarial'ın dışarıdan görülen akış ve özellikleri belgelenmiştir; APK analizi, tersine mühendislik veya iç yöntemleri tahmin etme yapılmamıştır. Yayımlanmış dokümanlardan izin istemeden sistem overlay açtıkları ya da Android sandbox'ını aştıkları sonucu çıkarılamaz.

## Android overlay sınırı

Normal bir uygulama başka uygulamaların üstünde `TYPE_APPLICATION_OVERLAY` penceresi gösterebilir; bunun için `SYSTEM_ALERT_WINDOW` özel izni gerekir. Android bunu sıradan bir çalışma zamanı izin penceresi gibi otomatik vermez: kullanıcı sistem ayarlarına yönlendirilir ve izin sonucu tekrar denetlenir. Böyle bir pencere Minecraft'ın içine çizilmez; renderer, touch input, bellek veya oyun durumuna erişim sağlamaz. [5]

RUST CLIENT Android 15'i hedefler. Android 15'te arka plandan foreground service başlatma istisnası yalnızca overlay iznine dayanamaz; uygulama arka plandan servis başlatmadan önce görünür bir `TYPE_APPLICATION_OVERLAY` penceresi de göstermiş olmalıdır. RUST CLIENT servis başlatmayı kullanıcının görünür uygulamadaki açık eylemi sırasında dener ve Minecraft'ı ardından açar. Servis başlatımı reddedilirse oyun overlay olmadan açılabilir. `specialUse` foreground service türü ayrıca manifest açıklaması ve dağıtım mağazası beyanı gerektirir. [6] [7]

İzin ekranını hiç göstermeden otomatik düğme garantisi, normal bir üçüncü taraf Android uygulamasının sağlayabildiği bir davranış değildir. İzin önceden verilmediyse overlay kapalı kalır; Minecraft'ı başlatma işlevi bundan bağımsızdır.

## Resmî Bedrock entegrasyon yolları

Microsoft'un Bedrock Creator belgeleri Add-On, behavior/resource pack ve `@minecraft/server` Script API'yi tanımlar. Script API, Minecraft içinde çalışan bir eklenti API'sidir; Android companion uygulamasına kurulu Minecraft sürecini dışarıdan kontrol etme veya okuma API'si olarak sunulmaz. Add-On kurulumunda paketin Minecraft'a aktarılması ve dünya/pack bağlamında etkinleştirilmesi anlatılır. [8] [9]

Desteklenen yönler Minecraft launcher intent'ini çağırmak, Android overlay'i kullanıcı izniyle göstermek, RUST CLIENT içinde gerçek cihaz sensörü ve uygulama istatistiklerini kullanmak ve JSON profil/ayar yönetimidir. Kullanıcı tarafından Minecraft'a aktarılıp dünyada etkinleştirilen resmî Add-On ayrı bir akıştır; bu, dış overlay'e otomatik oyun verisi sağlamaz.

Root, imza/DRM atlatma, özel oyun dosyası erişimi veya süreç enjeksiyonu olmadan Minecraft Android uygulamasının içine gerçek ClickGUI çizildiği iddia edilemez. Bu sürümdeki panel “Android kayan yardımcı paneli”, HUD ise “RUST CLIENT önizlemesi ve profilde saklanan düzen” olarak adlandırılır; Minecraft'ın kendi ekranında render edilen mod olarak sunulmaz. İç oyun entegrasyonu için Mojang/Microsoft tarafından desteklenen resmî bir API veya yetkili ortaklık gerektiği varsayımıyla bekleyen iş olarak tutulur.

## Uygulama kararları

- Görünen ürün/ikon/ekran markası RUST CLIENT'tir. Mevcut kurulumların üzerine yüklenebilmesini ve imza uyumluluğunu korumak için Android `applicationId` (`com.aether.client`) ve JNI sembol yolu değiştirilmemiştir; bunlar kullanıcı arayüzünde marka olarak gösterilmez.
- Ana ekranda Home | Modules | Settings gezinimi ve minimal Minecraft başlatma alanı bulunur; diğer araçlar Modules, Settings ve kayan yardımcı panelden açılır.
- Minecraft'ın oyun verisi gerektiren modülleri resmî veri köprüsü gelene kadar açıkça `Unavailable` olarak gösterilir. CPS yalnızca RUST CLIENT'in kendi CPS kontrolüne dokunuşları sayar.
- Android overlay izni yoksa Minecraft başlatılır; panel özelliği kapalı kalır ve izin gereği açıklanır.

## References

[1]: https://atlasclient.net/ "Atlas Client official site"
[2]: https://play.google.com/store/apps/details?id=net.atlasclient.atlaspe "Atlas Client Google Play listing"
[3]: https://flarial.xyz/docs/usage/ "Flarial official Install and Use guide"
[4]: https://flarial.xyz/faq/ "Flarial official FAQ"
[5]: https://developer.android.com/reference/android/Manifest.permission#SYSTEM_ALERT_WINDOW "Android Manifest permission reference"
[6]: https://developer.android.com/about/versions/15/behavior-changes-15 "Android 15 behavior changes"
[7]: https://developer.android.com/develop/background-work/services/fgs/service-types "Android foreground service types"
[8]: https://learn.microsoft.com/en-us/minecraft/creator/scriptapi/minecraft/server/minecraft-server?view=minecraft-bedrock-stable "Minecraft Bedrock Server Script API"
[9]: https://learn.microsoft.com/en-us/minecraft/creator/documents/gettingstarted?view=minecraft-bedrock-stable "Minecraft Bedrock Add-On development getting started"
