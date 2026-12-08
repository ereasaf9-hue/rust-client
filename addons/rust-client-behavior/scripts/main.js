import { world, system } from "@minecraft/server";
import { ActionFormData } from "@minecraft/server-ui";

const KEY_COORDS = "rust:coords_enabled";
const KEY_HUD = "rust:hud_enabled";
const COORDS_DEFAULT = true;
const HUD_DEFAULT = true;
const MENU_ITEM = "minecraft:compass";

function getBoolean(key, fallback) {
  const value = world.getDynamicProperty(key);
  return typeof value === "boolean" ? value : fallback;
}

function setBoolean(key, value) {
  world.setDynamicProperty(key, value);
}

function formatCoordinate(value) {
  return Math.floor(value).toString();
}

function dimensionShortName(id) {
  if (id.endsWith("overworld")) return "Overworld";
  if (id.endsWith("nether")) return "Nether";
  if (id.endsWith("the_end")) return "The End";
  return id;
}

function setHud(player) {
  if (!getBoolean(KEY_HUD, HUD_DEFAULT)) {
    player.onScreenDisplay.setActionBar("");
    return;
  }

  const parts = ["§5RUST CLIENT§r"];
  if (getBoolean(KEY_COORDS, COORDS_DEFAULT)) {
    const p = player.location;
    parts.push(`§7XYZ §f${formatCoordinate(p.x)} ${formatCoordinate(p.y)} ${formatCoordinate(p.z)}`);
    parts.push(`§7${dimensionShortName(player.dimension.id)}`);
  }

  // FPS, CPS and ping are intentionally not displayed. The supported API
  // does not provide verified Minecraft renderer FPS or client CPS metrics.
  player.onScreenDisplay.setActionBar(parts.join(" §8| "));
}

async function showMenu(player) {
  const coords = getBoolean(KEY_COORDS, COORDS_DEFAULT);
  const hud = getBoolean(KEY_HUD, HUD_DEFAULT);

  const form = new ActionFormData()
    .title("§5RUST CLIENT")
    .body("Bedrock Script API prototipi\n\nBu menü oyun içinde çalışır. Ayarlar dünya dinamik özelliklerinde saklanır.")
    .button(`${coords ? "§aKapat" : "§cAç"} koordinat HUD`)
    .button(`${hud ? "§aKapat" : "§cAç"} actionbar HUD`)
    .button("§7Destek durumunu göster")
    .button("Kapat");

  try {
    const response = await form.show(player);
    if (response.canceled || response.selection === undefined) return;

    if (response.selection === 0) {
      setBoolean(KEY_COORDS, !coords);
      player.sendMessage(`§5RUST CLIENT§r koordinat HUD'si ${!coords ? "açıldı" : "kapatıldı"}.`);
    } else if (response.selection === 1) {
      setBoolean(KEY_HUD, !hud);
      player.sendMessage(`§5RUST CLIENT§r actionbar HUD'si ${!hud ? "açıldı" : "kapatıldı"}.`);
    } else if (response.selection === 2) {
      player.sendMessage("§5RUST CLIENT§r: koordinatlar gerçek player.location verisidir. Serbest yerleşimli HUD, FPS, CPS ve ping bu prototipte desteklenmez.");
    }
    setHud(player);
  } catch (error) {
    player.sendMessage(`§cRUST CLIENT menüsü açılamadı: ${String(error)}`);
  }
}

world.afterEvents.itemUse.subscribe((event) => {
  if (event.itemStack?.typeId === MENU_ITEM) {
    showMenu(event.source);
  }
});

world.afterEvents.playerSpawn.subscribe((event) => {
  if (event.initialSpawn) {
    event.player.sendMessage("§5RUST CLIENT§r prototipi etkin. Menü için pusulayı kullanın.");
  }
  system.run(() => setHud(event.player));
});

system.runInterval(() => {
  for (const player of world.getPlayers()) {
    try {
      setHud(player);
    } catch {
      // The player may leave between getPlayers and the display update.
    }
  }
}, 10);
