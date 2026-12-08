# RUST CLIENT Bedrock Add-On prototipi

Bu behavior pack, Minecraft Bedrock Script API'nin desteklediği en güçlü doğrulanabilir RUST CLIENT prototipidir.

## Kurulum

1. Behavior pack klasörünü Minecraft'ın behavior packs klasörüne kopyalayın veya klasörü `.mcpack` olarak paketleyin.
2. Bir dünyada Behavior Packs bölümünden **RUST CLIENT Behavior** paketini etkinleştirin.
3. Script API bağımlılıklarının ve hedef Minecraft sürümünün manifestteki sürümle uyumlu olduğundan emin olun.
4. Oyunda bir pusula kullanın. Bu, desteklenen item-use olayından gerçek oyun içi menüyü açar.

Pusula, istenen sürekli kayan yuvarlak simge değildir. Bedrock Script API ile desteklenen prototip kontrolüdür; sahte bir overlay olarak sunulmaz.

## Prototipte gerçekten çalışanlar

- `player.location` üzerinden gerçek koordinatlar.
- `player.dimension.id` üzerinden boyut adı.
- `ScreenDisplay.setActionBar` ile Minecraft'ın desteklediği actionbar HUD'si.
- `ActionFormData` ile Minecraft içinde açılan RUST CLIENT menüsü.
- HUD ve koordinat ayarlarının `world.setDynamicProperty` ile dünya oturumları arasında saklanması.
- Pusula kullanımıyla menüye erişim.

## Bilerek gösterilmeyenler

- FPS: resmi renderer FPS API'si doğrulanmadı.
- CPS: gerçek Android dokunuşlarını eksiksiz veren desteklenmiş API yoktur.
- Ping: hedef kararlı Android/Minecraft sürümünde doğrulanmadığı için gösterilmez.
- Serbest yerleşimli/sürüklenebilir HUD: Script API'nin actionbar yüzeyi serbest canvas değildir.
- Minecraft üstünde sürekli yüzen yuvarlak buton: genel Android overlay oyun içi renderer entegrasyonu değildir; Flarial'ın Android iç yöntemi açık kaynakta doğrulanmadı.
