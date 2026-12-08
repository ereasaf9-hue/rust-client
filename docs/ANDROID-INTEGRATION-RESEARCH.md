# Android Bedrock entegrasyonu: kaynaklı bulgular ve repo kararı

**Yayın tarihi:** 8 Dec 2026
**Android applicationId:** `com.aether.client`

## Kapsam ve kanıt dili

Bu rapor beş araştırma biriminin kaynaklı bulgularını bir araya getirir. “Yayıncı beyanı” Atlas/Flarial’ın ürün sayfasında veya sürüm notlarında listelenen, bağımsız olarak bu raporda test edilmemiş özelliği; “resmî API olanağı” Microsoft/Android belgelerinin tarif ettiği işlevi belirtir. “Bilinmiyor” ifadesi, incelenen kaynakların yanıt vermediği anlamındadır; özelliğin kesinlikle bulunmadığının kanıtı değildir. Öneriler ayrıca etiketlenmiştir.

## Atlas ve Flarial: Android’de belgelenen akış ve özellikler

Atlas, Google Play’de Minecraft Bedrock/MCPE için bir launcher olarak tanıtılır; tam işlevsellik için Google Play’den edinilmiş Minecraft gerektiği belirtilir. Atlas’ın resmî sitesindeki genel akış, Minecraft’ı Atlas içinden başlatıp oyun içi mod menüsünde modülleri açıp kapatmaktır. Resmî yayıncı kaynakları Android’de kurulumdan sonraki her ekranı veya ilk açılışı adım adım belgelemiyor. [1] [2]

Atlas’ın yayımlanmış özellikleri arasında mod menüsü ve özelleştirilebilir modüller; minimap; taşınabilir dokunmatik bakış açısı düğmesi; zoom ve FPS/V-Sync kilidi iddiası; FPS/kare sayısı, CPS, oyuncu hızı ve tuş vuruşu göstergeleri bulunur. Yayıncı ayrıca renk, konum, boyut, tuş ataması ve yazı tipi özelleştirmesini tanıtır. Bu beyanlar Atlas’ın söz konusu özellikleri hangi teknik yöntemle çizdiğini veya tüm cihazlarda doğrulandığını kanıtlamaz. Google Play açıklamasında ping göstergesi listelenmiyor; dolayısıyla incelenen kaynaklarla Atlas ping göstergesi doğrulanamaz. [1] [2]

Flarial’ın resmî kullanım akışı, Google Play uygulamasını kurmak, desteklenen Minecraft Bedrock kurulumunu Flarial içinden başlatmak, dünyaya girmek ve kayan Flarial simgesine dokunarak ClickGUI’yi açmaktır. Menüde modüller/ayarlar yönetilir; HUD edit kontrolleriyle etkin HUD modülleri sürüklenip konumlandırılır. Google Play açıklaması modüller, ClickGUI, temalar ve keybind’leri yayımlanmış özellikler olarak listeler. [3] [4] [5]

Flarial’ın 22 Haziran 2026 tarihli Android sürüm notları FPS Display, CPS Display ve Ping Counter modüllerini; ayrıca Android HUD çizim iyileştirmeleri, ayar kaydetme akışı iyileştirmesi ve config kalıcılığına ilişkin düzeltmeyi listeler. Bu, yayıncı sürüm notudur; ölçüm doğruluğu, yenileme hızı, performans, her cihazdaki çalışırlık veya her oyun sürümüyle uyumluluk garantisi değildir. Flarial kaynaklarında GPS/oyuncu koordinatı göstergesi açıkça doğrulanmıyor. [6]

## İç uygulama yöntemi: bilinmeyenler

Atlas ve Flarial’ın resmî ürün/kullanım sayfaları Android izinlerinin listesini, `SYSTEM_ALERT_WINDOW` kullanıp kullanmadıklarını, renderer/çizim katmanını, Minecraft’la süreçler arası veri alışverişini ya da oyun input’una nasıl eriştiklerini açıklamaz. Bu nedenle bu ürünleri “kesinlikle sistem overlay’i”, “kesinlikle oyun içine enjekte edilmiş” veya belirli bir Android API’sini kullanıyor diye tanımlamak mümkün değildir. Ürün özellikleri yayıncı beyanı olarak kalır; iç mimari bilinmiyor. [1] [2] [3] [4] [5] [10]

Flarial’ın belgeleri Android’de özel yerel `lib.so` modüllerinin desteklenmediğini söyler; bu destek sınırı yine de uygulamanın genel iç mimarisini açıklamaz. İncelenen kaynaklarda Atlas/Flarial’ın Minecraft kapatıldıktan sonra uygulamayı, simgeyi veya HUD’yi sürdürme davranışı da belgelenmiyor. [8] [9]

## İstenen işlevlere göre doğrulanabilen durum

### Minecraft’ı başlatma

Atlas ve Flarial, Minecraft’ı kendi uygulamalarından başlatmayı ürün akışlarının parçası olarak anlatır. Android `Intent` mekanizması başka bir uygulama etkinliğini başlatabilir; bu eylem tek başına oyunun içine kod yüklemez, renderer’a katılmaz ve oyun durumunu dış uygulamaya açmaz. [1] [2] [3] [4] [30]

### Düğme ve ClickGUI

Flarial, dünyaya girdikten sonra kayan simgesine dokunup ClickGUI açma akışını açıkça belgeler. Atlas da oyun içi mod menüsünden söz eder ve dokunmatik perspektif düğmesi özelliğini listeler. Ancak bu beyanlar repo uygulamasında bağımsız Android overlay kullanmanın aynı şey olduğunu veya ürünlerin iç yöntemini kanıtlamaz. Microsoft’un belgelenmiş Script UI formları diyalog/popup biçimindedir; referanslarda Atlas/Flarial gibi serbest yerleşimli, sürekli çizilen ve oyun üstünde tıklanabilen genel bir ClickGUI API’si tarif edilmez. [1] [2] [3] [4] [16] [17]

### FPS, CPS, ping ve koordinatlar

Atlas FPS/kare sayısı ve CPS’yi listeler, fakat ping’i listelemez. Flarial’ın Android sürüm notları FPS, CPS ve ping sayaçlarını listeler. Bunlar ürün beyanlarıdır; ölçüm yöntemleri ve doğruluk koşulları açıklanmamıştır. İncelenen Microsoft `@minecraft/server` referanslarında doğrudan FPS veya CPS ölçüm metodu doğrulanmadı. `Player.getPing()` ping’i milisaniye olarak döndürür, ancak deneysel/pre-release olarak işaretlenmiştir; kararlı API gibi sunulmamalıdır. [2] [6] [11] [13]

Bedrock Script API’de oyuncu `Entity` konumuna (`location`) ve dünyadaki oyunculara erişim yüzeyi bulunur; bu oyun içi eklenti bağlamındaki konum verisidir. Bu API’lerin belirli Android Minecraft sürümlerinde çalışacağına dair kaynaklarda cihaz/sürüm matrisi veya garanti yoktur. Atlas/Flarial’ın koordinat HUD’si olduğu da burada incelenen yayıncı beyanlarıyla doğrulanmamıştır. [11] [12] [33] [34]

### HUD ve input

`@minecraft/server` oyuncu input modu, hareket vektörü ve düğme durumları/olayları gibi oyun içi API verileri sağlar. Düğme geçişlerini olaylarla takip etmek uygulama mantığıyla bir sayaca temel olabilir; bu, resmi bir CPS metriği değildir ve Android’deki her kısa dokunuşu eksiksiz sayacağı garanti edilmemiştir. Belgelenen `ScreenDisplay` işlevleri mevcut HUD görünürlüğünü değiştirme, action bar metni ve başlık/alt başlık gösterme gibi sınırlı yüzeylerdir; genel amaçlı serbest konumlu özel HUD grafikleri çizme metodu listelenmemiştir. [11] [14] [15] [16]

### Ayar kalıcılığı ve Minecraft kapanışı

Flarial’ın genel kullanım dokümanı ayarların etkin config’e kaydedildiğini; Android sürüm notları kaydetme akışı iyileştirmesi ve kalıcılık hatası düzeltmesini bildirir. Android yedekleme/taşıma akışının masaüstünden farklı olduğu belirtilir. Kaynaklar Android’de otomatik kaydın tam tetikleyicisini, oyun kapanırken diske yazım garantisini veya config dosya biçimini bütünüyle tarif etmez. Atlas için oturumlar arası ayar kalıcılığına dair açık resmî beyan bulunmuyor. Her iki ürün için de Minecraft kapatıldıktan sonraki uygulama/overlay davranışı incelenen kaynaklarda açıklanmıyor. [3] [6] [9] [2]

## Microsoft’un resmî Bedrock yolları: neler sağlar, neler sağlamaz

Bedrock Add-On’ları resource pack ve/veya behavior pack içerebilir. Resource pack görsel/ses/varlık yönlerini, behavior pack oyun kuralları, entity davranışları ve mekanikleri değiştirebilir. Microsoft Creator belgeleri JSON UI ekranlarının `_ui_defs.json` ile yüklenmesini açıklar. `experimental_custom_ui` ise HTML tabanlı özel UI kabiliyeti olarak tanımlanır ve adı gereği deneysel bir capability’dir. Bu dokümanlar Android’de tüm özel UI değişikliklerinin kararlı veya cihazlar/sürümler arası garantili olduğunu söylemez. [18] [19] [32]

Script API, Minecraft içinde çalışan eklenti bağlamında oyuncu/dünya verileri ve olayları sunar. `@minecraft/server-ui` seçim, mesaj ve modal form gibi diyaloglar sağlar; DDUI belgesi dinamik form içeriğini açıklar. Bunlar kendi başlarına uygulama-dışı Android overlay’i Minecraft’ın render yüzeyine dönüştürmez ve sürekli, serbest yerleşimli ClickGUI/HUD taahhüdü değildir. API sürümleri stable/beta olarak ayrılır; beta API’lerde uyumluluk garantisi yoktur. Android’in Add-On kurulabilen platform olarak anılması da tek başına her Script API’nin her Android oyun sürümünde çalıştığını garanti etmez. [11] [16] [17] [20] [32]

Microsoft’un kullanıcı belgeleri paket zaten Minecraft’ta mevcut olduğunda dünyada Resource packs/Behavior packs bölümünden `Available` paketi `Activate` etmeyi anlatır. Bu araştırmada Android’de indirilen `.mcpack`/`.mcaddon` dosyasını dosya yöneticisinden açıp içe aktarma adım dizisi birincil kaynakla doğrulanmadı. JSON UI/Script API’nin Android uyumluluk matrisi de doğrulanmadı. Dolayısıyla resmi Add-On yolu gerçek bir Minecraft-içi geliştirme yoludur, ancak bu rapor istenen her özel istemci özelliğinin bu yolla gerçekleştirileceğini iddia etmez. [21] [22] [32]

## Android uygulama sınırı: overlay, paket görünürlüğü ve foreground

Android uygulamaları ayrı UID/process ve sandbox sınırları altında çalışır; normal bir uygulama başka bir uygulamanın özel oyun verisine varsayılan olarak erişemez. `SYSTEM_ALERT_WINDOW` izniyle `TYPE_APPLICATION_OVERLAY` ayrı bir sistem penceresi olarak diğer etkinliklerin üzerinde gösterilebilir. Bu pencere Minecraft’ın kendi render ağacına eklenmiş oyun-içi UI değildir; izin, renderer/state API’si veya oyun input’una genel erişim vermez. Android sistemi overlay’in konumu, boyutu veya görünürlüğünü etkileyebilir ve hedef uygulamalar overlay’leri engellemeyi seçebilir. Android 12+ ayrıca foreground service’lerin arka plandan başlatılmasına kısıtlamalar getirir. [23] [24] [25] [29] [31]

Android 11 ve sonrasında paket görünürlüğü filtrelenebilir; `<queries>` ile bilinen paketin keşfedilebilir olması, o paketin kurulu/aranabilir olmasına ilişkindir. Bu, Minecraft’ın o anda önde olduğunu veya oyun state’ini göstermez. Ön plan/kullanım olaylarını izlemek ayrı `UsageStatsManager` erişimi ve çoğu durumda kullanıcının Ayarlar’dan özel erişim izni vermesini gerektirir. Paket görünürlüğü, kullanım istatistiği izni ve oyun entegrasyonu farklı şeylerdir. [26] [27]

Bir uygulamayı launcher intent’iyle açmak oyuna kod yüklemez. Kullanıcı onayıyla `MediaProjection` ekran piksellerini yakalayabilir; piksel akışı Minecraft’ın player/world state’i veya renderer nesneleri değildir. Dolayısıyla Minecraft öndeyken global paneli gösterip diğer zamanlarda gizlemek, en fazla ayrı bir yardımcı pencerenin görünürlüğünü yönetir; oyun içi ClickGUI/HUD entegrasyonu oluşturmaz. [28] [30]

## Bu repo için teknik karar ve eylem

**Önceki sürümün repo kod incelemesi:** `OverlayService.kt`, `TYPE_APPLICATION_OVERLAY` ile ayrı sistem pencereleri oluşturuyordu. Launcher akışı, tercih ve izin etkin olduğunda foreground service’i Minecraft’ı başlatmadan önce çalıştırıyordu; serviste Minecraft’ın önde olup olmadığını denetleyen bir paket/önplan filtresi yoktu. Bu nedenle düğme Minecraft dışında da görünebilirdi. Paneldeki `FrameMonitor` RUST CLIENT arayüzünün kendi kare ölçümünü sağlıyordu; CPS sayacı yalnızca paneldeki kendi CPS alanına dokununca artıyordu. İkisi de Minecraft oyun metriği değildi. Mevcut branch’te overlay servisi, düğme ve izin akışı; manifest kayıtları ve HUD/modül/performance/kontrol ekranları kaldırıldı. Uygulama artık yalnızca Minecraft’ı Android launcher intent’iyle açıyor. Yapılandırma şeması v1’den v2’ye geçerken eski `overlay.enabled` değerini kapatıyor. Teknik `applicationId` `com.aether.client` olarak korunmuştur.

**Uygulanan karar:** Genel Android overlay ana mimariden çıkarıldı. İzin isteme, foreground service, yüzen düğme ve buna ait ekranlar kaldırıldı; manifestte overlay/foreground-service izinleri ve servis kaydı yok. Uygulama `com.aether.client` teknik kimliğini korur, ekranda RUST CLIENT markasını kullanır.

**Korunan işlevler:** Ana ekran Minecraft’ı açar ve kurulum/başlatma durumunu gösterir. Uygulama ayarlarında dil, gerçekten uygulanan görünüm seçenekleri ve yerel ayar/profil sıfırlama işlemi bulunur; ayrıca sürüm/destek bilgileri gösterilir. Oyun-içi modül, ClickGUI veya HUD kontrolü sunulmaz; uygulamanın ekranı Minecraft metriği ya da oyun verisi göstermediği için eski FPS/CPS/HUD test yüzeyleri kaldırılmıştır.

**Olası gelecek resmî yol:** Bedrock Add-On/Creator veya Script API, Minecraft’ın içinde çalışan eklenti için araştırılabilir; ancak bu sürümde RUST CLIENT Add-On’ı veya Script API entegrasyonu yoktur. Belgelenen API yüzeyleri bazı oyun verileri, olaylar, HUD metin/görünürlük işlemleri ve diyaloglar sağlar. FPS için resmî API doğrulanmadı; CPS input olaylarından türetilse bile ayrıca doğruluk testi ister; ping yalnız deneysel API’ye dayanır. JSON UI/HTML custom UI’nin Android’de istenen sürekli ClickGUI/HUD deneyimini sağlayacağı varsayılmamalı ve hedef Minecraft sürümü/cihazında gerçek test yapılmadan destek iddiası verilmemelidir. [11] [13] [14] [15] [16] [17] [18] [19] [20] [21] [32]

## Sonuç

Normal Android uygulaması Minecraft’ı launcher intent’iyle açabilir ve izinle ayrı bir `TYPE_APPLICATION_OVERLAY` penceresi gösterebilir; bunların hiçbiri oyunun renderer’ına, state’ine veya input’ına katılmaz. Microsoft’un Bedrock Add-On/Script API’leri sınırlı oyuncu/dünya verisi, olaylar, HUD metin/görünürlük işlemleri ve diyalog formları sağlar; genel amaçlı, sürekli serbest yerleşimli ClickGUI/HUD veya FPS metriği için doğrulanmış destek yoktur. Ping API’si deneysel, Android sürüm/cihaz uyumluluğu ise test edilmemiştir. Bu branch genel overlay’i ve uygulamadaki sahte/uygulama-içi oyun istemcisi yüzeylerini kaldırır; RUST CLIENT yalnız Minecraft’ı başlatan, yerel uygulama tercihleri sunan yardımcı uygulamadır. Oyun-içi Add-On entegrasyonu gelecekte ayrı bir geliştirme ve gerçek cihaz doğrulaması gerektirir. Atlas/Flarial özellikleri yayıncı beyanıdır; kaynakların açıklamadığı iç yöntemler bilinmiyor.

## References

[1]: https://atlasclient.net/ "Atlas Client: The #1 MCPE Client"
[2]: https://play.google.com/store/apps/details?id=net.atlasclient.atlaspe "Atlas Client — Apps on Google Play"
[3]: https://flarial.xyz/docs/usage/ "Install & Use Flarial"
[4]: https://flarial.xyz/download/ "Download Flarial for Windows, Linux, macOS and Android"
[5]: https://play.google.com/store/apps/details?id=xyz.flarial.client "Flarial — Apps on Google Play"
[6]: https://flarial.xyz/changelog/2026-06-22-pc-client-hud-and-android-cdn-update/ "FLARIAL UPDATE - Android & PC Client"
[7]: https://flarial.xyz/changelog/2026-06-15-android-quick-drop-cdn-update/ "FLARIAL UPDATE - Android, PC Launcher & PC Client"
[8]: https://flarial.xyz/docs/troubleshooting-mobile-beta/ "Troubleshooting: Mobile"
[9]: https://flarial.xyz/faq/ "Flarial FAQ"
[10]: https://flarial.xyz/mcpe-client/ "Flarial for MCPE: Minecraft Bedrock Client for Android"
[11]: https://learn.microsoft.com/en-us/minecraft/creator/scriptapi/minecraft/server/minecraft-server?view=minecraft-bedrock-stable "@minecraft/server Module"
[12]: https://learn.microsoft.com/en-us/minecraft/creator/scriptapi/minecraft/server/player?view=minecraft-bedrock-stable "Player Class"
[13]: https://learn.microsoft.com/en-us/minecraft/creator/scriptapi/minecraft/server/player?view=minecraft-bedrock-experimental "Player Class — Experimental view"
[14]: https://learn.microsoft.com/en-us/minecraft/creator/scriptapi/minecraft/server/inputinfo?view=minecraft-bedrock-stable "InputInfo Class"
[15]: https://learn.microsoft.com/en-us/minecraft/creator/scriptapi/minecraft/server/playerbuttoninputafterevent?view=minecraft-bedrock-stable "PlayerButtonInputAfterEvent Class"
[16]: https://learn.microsoft.com/en-us/minecraft/creator/scriptapi/minecraft/server/screendisplay?view=minecraft-bedrock-stable "ScreenDisplay Class"
[17]: https://learn.microsoft.com/en-us/minecraft/creator/scriptapi/minecraft/server-ui/minecraft-server-ui?view=minecraft-bedrock-stable "@minecraft/server-ui Module"
[18]: https://learn.microsoft.com/en-us/minecraft/creator/reference/content/jsonuireference/examples/jsonuicomponents/ui_defs?view=minecraft-bedrock-stable "JSON UI Documentation - minecraft:ui_defs"
[19]: https://learn.microsoft.com/en-us/minecraft/creator/reference/content/addonsreference/packmanifest?view=minecraft-bedrock-stable "manifest.json for Behavior/Resource/Skin Packs and World Templates"
[20]: https://learn.microsoft.com/en-us/minecraft/creator/documents/scripting/intro-to-ddui?view=minecraft-bedrock-stable "Introduction to the Data-Driven UI (DDUI) Framework"
[21]: https://help.minecraft.net/hc/en-us/articles/24120525083533-Activate-Add-Ons-in-Minecraft-Bedrock-Edition "Activate Add-Ons in Minecraft: Bedrock Edition"
[22]: https://help.minecraft.net/hc/en-us/articles/4414144725389-How-Minecraft-Stores-World-Files-on-Your-Android-Device "How Minecraft Stores World Files on Your Android Device"
[23]: https://source.android.com/docs/security/app-sandbox "Application Sandbox"
[24]: https://developer.android.com/reference/android/Manifest.permission#SYSTEM_ALERT_WINDOW "Manifest.permission — SYSTEM_ALERT_WINDOW"
[25]: https://developer.android.com/reference/android/view/WindowManager.LayoutParams#TYPE_APPLICATION_OVERLAY "WindowManager.LayoutParams — TYPE_APPLICATION_OVERLAY"
[26]: https://developer.android.com/training/package-visibility "Package visibility filtering on Android"
[27]: https://developer.android.com/reference/android/app/usage/UsageStatsManager "UsageStatsManager"
[28]: https://developer.android.com/media/grow/media-projection "Media projection"
[29]: https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start "Restrictions on starting a foreground service from the background"
[30]: https://developer.android.com/guide/components/intents-filters "Intents and intent filters"
[31]: https://developer.android.com/security/fraud-prevention/activities "Secure sensitive activities"
[32]: https://help.minecraft.net/hc/en-us/articles/4409140076813-Learn-about-Minecraft-Bedrock-Edition-Add-Ons "Learn about Minecraft: Bedrock Edition Add-Ons"
[33]: https://learn.microsoft.com/en-us/minecraft/creator/scriptapi/minecraft/server/entity?view=minecraft-bedrock-stable "Entity Class"
[34]: https://learn.microsoft.com/en-us/minecraft/creator/scriptapi/minecraft/server/world?view=minecraft-bedrock-stable "World Class"
