package dev.lotexcore.module;

import com.google.gson.*;
import dev.lotexcore.LotexCore;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.*;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

import java.nio.file.*;
import java.util.*;

/** Реестр всех модулей LotexCore + сохранение конфига. */
public final class Modules {
    public static final List<Module> ALL = new ArrayList<>();

    // ───────── Visuals ─────────
    public static final Module SWING = add(new Module("Swing Animation", "Плавная анимация удара рукой", Category.VISUALS,
            "Smooth", "Slash", "Spin", "Poke", "Whip"));
    public static final Module SKY = add(new Module("Custom Sky", "Свои небеса вместо ванильного", Category.VISUALS,
            "Clouds", "Space", "Nebula"));
    public static final Module KILL_FX = add(new Module("Kill Effect", "Эффект при убийстве цели", Category.VISUALS,
            "Lotex", "Soul", "Blood"));
    public static final Module HITBOX = add(new Module("Combat Hitbox", "Хитбоксы целей: красный — в зоне удара", Category.VISUALS,
            "Players", "All"));
    public static final Module CROSSHAIR = add(new Module("Crosshair", "Красивые прицелы с кольцом перезарядки", Category.VISUALS,
            "Dot", "Cross", "Circle", "Cooldown Ring", "Diamond", "Chevron"));
    public static final Module HITMARKER = add(new Module("Hit Marker", "Вспышка у прицела при попадании", Category.VISUALS));
    public static final Module LOWFIRE = add(new Module("Low Fire", "Огонь не закрывает обзор", Category.VISUALS));
    public static final Module TIME = add(new Module("Time Changer", "Своё время суток (только у вас)", Category.VISUALS,
            "Day", "Noon", "Sunset", "Night", "Midnight") {
        @Override public void onTick(MinecraftClient mc) {
            if (mc.world == null) return;
            long t = switch (mode) { case 0 -> 1000; case 1 -> 6000; case 2 -> 12500; case 3 -> 14500; default -> 18000; };
            mc.world.setTimeOfDay(t);
        }
    });
    public static final Module FULLBRIGHT = add(new Module("Full Bright", "Максимальная яркость без зелья", Category.VISUALS) {
        @Override public void onTick(MinecraftClient mc) {
            if (mc.player == null) return;
            StatusEffectInstance cur = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
            if (cur == null || cur.getDuration() < 220)
                mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
        }
        @Override public void onDisable() {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player != null) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
    });
    public static final Module ZOOM = add(new Module("Zoom", "Приближение, пока зажата клавиша C", Category.VISUALS, "2x", "4x", "8x"));

    // ───────── HUD ─────────
    public static final Module WATERMARK = add(new Module("Watermark", "Название LotexCore, FPS и пинг", Category.HUD));
    public static final Module POTIONS = add(new Module("Potions", "Список активных эффектов", Category.HUD));
    public static final Module ARMOR = add(new Module("Armor HUD", "Броня и прочность", Category.HUD));
    public static final Module INFO = add(new Module("Coordinates", "Координаты и направление", Category.HUD));
    public static final Module KEYSTROKES = add(new Module("Keystrokes", "WASD, пробел и CPS", Category.HUD));
    public static final Module COMBO = add(new Module("Combo Counter", "Счётчик ударов подряд", Category.HUD));
    public static final Module TARGET = add(new Module("Target HUD", "Здоровье цели, которую бьёте", Category.HUD));

    // ───────── Utilities ─────────
    public static final Module OPTIMIZE = add(new Module("Optimization", "Снижает нагрузку: прирост FPS", Category.UTILITIES,
            "Balanced", "Max FPS") {
        private GraphicsMode g; private ParticlesMode p; private CloudRenderMode c; private boolean sh; private int biome; private double ed; private boolean saved;
        @Override public void onEnable() { apply(); }
        @Override public void onTick(MinecraftClient mc) { if (!saved) apply(); }
        private void apply() {
            GameOptions o = MinecraftClient.getInstance().options;
            if (o == null) return;
            if (!saved) {
                g = o.getGraphicsMode().getValue(); p = o.getParticles().getValue(); c = o.getCloudRenderMode().getValue();
                sh = o.getEntityShadows().getValue(); biome = o.getBiomeBlendRadius().getValue(); ed = o.getEntityDistanceScaling().getValue();
                saved = true;
            }
            boolean max = mode == 1;
            o.getGraphicsMode().setValue(GraphicsMode.FAST);
            o.getParticles().setValue(max ? ParticlesMode.MINIMAL : ParticlesMode.DECREASED);
            o.getCloudRenderMode().setValue(max ? CloudRenderMode.OFF : CloudRenderMode.FAST);
            o.getEntityShadows().setValue(false);
            o.getBiomeBlendRadius().setValue(max ? 0 : 1);
            o.getEntityDistanceScaling().setValue(max ? 0.6 : 0.8);
        }
        @Override public void cycleMode() { super.cycleMode(); if (enabled) apply(); }
        @Override public void onDisable() {
            GameOptions o = MinecraftClient.getInstance().options;
            if (!saved || o == null) return;
            o.getGraphicsMode().setValue(g); o.getParticles().setValue(p); o.getCloudRenderMode().setValue(c);
            o.getEntityShadows().setValue(sh); o.getBiomeBlendRadius().setValue(biome); o.getEntityDistanceScaling().setValue(ed);
            saved = false;
        }
    });
    public static final Module MENU = add(new Module("Custom Menu", "Заставка, 3D-меню и свои обои", Category.UTILITIES));
    public static final Module SPRINT = add(new Module("Auto Sprint", "Автоматический бег вперёд", Category.UTILITIES) {
        @Override public void onTick(MinecraftClient mc) {
            var pl = mc.player;
            if (pl != null && pl.input.hasForwardMovement() && !pl.isSneaking() && !pl.horizontalCollision && pl.getHungerManager().getFoodLevel() > 6)
                pl.setSprinting(true);
        }
    });

    static {
        // дефолтное состояние при первом запуске
        for (Module m : List.of(MENU, SWING, CROSSHAIR, HITMARKER, COMBO, KILL_FX, HITBOX, WATERMARK, POTIONS, ARMOR, KEYSTROKES, TARGET, INFO)) m.enabled = true;
    }

    private static <T extends Module> T add(T m) { ALL.add(m); return m; }
    public static List<Module> of(Category c) { return ALL.stream().filter(m -> m.category == c).toList(); }

    public static void tick(MinecraftClient mc) { for (Module m : ALL) if (m.enabled) m.onTick(mc); }

    // ───────── Конфиг: .minecraft/config/lotexcore.json ─────────
    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("lotexcore.json"); }

    public static void save() {
        try {
            JsonObject root = new JsonObject();
            for (Module m : ALL) {
                JsonObject o = new JsonObject();
                o.addProperty("enabled", m.enabled);
                o.addProperty("mode", m.mode);
                root.add(m.name, o);
            }
            Files.writeString(file(), new GsonBuilder().setPrettyPrinting().create().toJson(root));
        } catch (Exception e) { LotexCore.LOG.warn("Не удалось сохранить конфиг", e); }
    }

    public static void load() {
        try {
            if (!Files.exists(file())) return;
            JsonObject root = JsonParser.parseString(Files.readString(file())).getAsJsonObject();
            for (Module m : ALL) {
                if (!root.has(m.name)) continue;
                JsonObject o = root.getAsJsonObject(m.name);
                if (o.has("mode")) m.mode = Math.max(0, Math.min(o.get("mode").getAsInt(), Math.max(0, m.modes.length - 1)));
                if (o.has("enabled")) m.enabled = o.get("enabled").getAsBoolean();
            }
        } catch (Exception e) { LotexCore.LOG.warn("Не удалось прочитать конфиг", e); }
    }
}
