package dev.lotexcore.hud;

import dev.lotexcore.LotexCore;
import dev.lotexcore.fx.KillEffect;
import dev.lotexcore.gui.Ui;
import dev.lotexcore.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Весь HUD LotexCore. Логотип/аватарки Pulse нет — вместо них название LotexCore. */
public final class Hud {
    private static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
    private static boolean wasDown;
    private static float hpAnim = -1;

    private Hud() {}

    public static void render(DrawContext c, RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) return;
        TextRenderer tr = mc.textRenderer;
        trackClicks(mc);

        if (Modules.WATERMARK.enabled) watermark(c, mc, tr);
        if (Modules.POTIONS.enabled) potions(c, mc, tr);
        if (Modules.INFO.enabled) coords(c, mc, tr);
        if (Modules.KEYSTROKES.enabled) keystrokes(c, mc, tr);
        if (Modules.ARMOR.enabled) armor(c, mc, tr);
        if (Modules.TARGET.enabled) target(c, mc, tr);
    }

    // ───────── Watermark ─────────
    private static void watermark(DrawContext c, MinecraftClient mc, TextRenderer tr) {
        int fps = mc.getCurrentFps();
        int ping = 0;
        PlayerListEntry e = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        if (e != null) ping = e.getLatency();
        String name = LotexCore.NAME;
        String info = fps + " fps  ·  " + (mc.isInSingleplayer() ? "singleplayer" : ping + " ms");
        int w = 14 + tr.getWidth(name) + 12 + tr.getWidth(info) + 10;
        int x = 8, y = 8;
        Ui.panel(c, x, y, w, 18, 5);
        // маленький ромб-логотип вместо аватарки
        for (int i = 0; i < 4; i++) c.fill(x + 8 - i, y + 7 + i, x + 9 + i, y + 8 + i, Ui.ACCENT);
        for (int i = 0; i < 3; i++) c.fill(x + 6 + i, y + 11 + i, x + 11 - i, y + 12 + i, Ui.ACCENT);
        c.drawText(tr, name, x + 18, y + 5, Ui.TEXT, true);
        c.fill(x + 18 + tr.getWidth(name) + 6, y + 4, x + 19 + tr.getWidth(name) + 6, y + 14, Ui.LINE);
        c.drawText(tr, info, x + 18 + tr.getWidth(name) + 12, y + 5, Ui.MUTED, false);
    }

    // ───────── Potions ─────────
    private static void potions(DrawContext c, MinecraftClient mc, TextRenderer tr) {
        List<StatusEffectInstance> list = new ArrayList<>();
        for (StatusEffectInstance i : mc.player.getStatusEffects()) if (i.shouldShowIcon()) list.add(i);
        if (list.isEmpty()) return;
        list.sort(Comparator.comparingInt(StatusEffectInstance::getDuration).reversed());

        int x = 8, y = 32, w = 118, rowH = 13;
        int h = 18 + list.size() * rowH + 3;
        Ui.panel(c, x, y, w, h, 5);
        c.drawText(tr, "Potions", x + 8, y + 5, Ui.ACCENT_2, false);
        int yy = y + 18;
        for (StatusEffectInstance inst : list) {
            Identifier id = inst.getEffectType().getKey().map(k -> k.getValue()).orElse(null);
            if (id != null) c.drawGuiTexture(RenderLayer::getGuiTextured, Identifier.ofVanilla("mob_effect/" + id.getPath()), x + 7, yy, 9, 9);
            String name = Text.translatable(inst.getTranslationKey()).getString();
            if (inst.getAmplifier() > 0) name += " " + Ui.roman(inst.getAmplifier() + 1);
            while (tr.getWidth(name) > w - 58 && name.length() > 4) name = name.substring(0, name.length() - 2);
            c.drawText(tr, name, x + 20, yy + 1, Ui.TEXT, false);
            String t = inst.isInfinite() ? "∞" : Ui.time(inst.getDuration());
            int col = !inst.isInfinite() && inst.getDuration() < 200 ? 0xFFFF6B6B : Ui.MUTED;
            c.drawText(tr, t, x + w - 7 - tr.getWidth(t), yy + 1, col, false);
            yy += rowH;
        }
    }

    // ───────── Coordinates ─────────
    private static void coords(DrawContext c, MinecraftClient mc, TextRenderer tr) {
        String s = String.format("XYZ  %.1f  %.1f  %.1f   %s", mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                mc.player.getHorizontalFacing().asString().toUpperCase());
        int w = tr.getWidth(s) + 14, x = 8, y = c.getScaledWindowHeight() - 26;
        Ui.panel(c, x, y, w, 16, 5);
        c.drawText(tr, s, x + 7, y + 4, Ui.TEXT, false);
    }

    // ───────── Keystrokes + CPS ─────────
    private static void trackClicks(MinecraftClient mc) {
        boolean down = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS && mc.currentScreen == null;
        long now = System.currentTimeMillis();
        if (down && !wasDown) CLICKS.add(now);
        wasDown = down;
        while (!CLICKS.isEmpty() && now - CLICKS.peekFirst() > 1000) CLICKS.pollFirst();
    }

    private static void keystrokes(DrawContext c, MinecraftClient mc, TextRenderer tr) {
        int s = 20, g = 2, x = 8, y = c.getScaledWindowHeight() - 26 - 4 - (s * 3 + g * 3 + 2);
        key(c, tr, "W", x + s + g, y, s, mc.options.forwardKey.isPressed());
        key(c, tr, "A", x, y + s + g, s, mc.options.leftKey.isPressed());
        key(c, tr, "S", x + s + g, y + s + g, s, mc.options.backKey.isPressed());
        key(c, tr, "D", x + (s + g) * 2, y + s + g, s, mc.options.rightKey.isPressed());
        int bw = s * 3 + g * 2;
        boolean jump = mc.options.jumpKey.isPressed();
        Ui.rr(c, x, y + (s + g) * 2, bw, 12, 4, jump ? Ui.ACCENT : Ui.GLASS);
        c.fill(x + bw / 2 - 8, y + (s + g) * 2 + 5, x + bw / 2 + 8, y + (s + g) * 2 + 7, jump ? 0xFF10121A : Ui.MUTED);
        String cps = CLICKS.size() + " CPS";
        c.drawText(tr, cps, x + bw + 6, y + (s + g) * 2 + 2, Ui.ACCENT_2, true);
    }

    private static void key(DrawContext c, TextRenderer tr, String l, int x, int y, int s, boolean on) {
        Ui.rr(c, x, y, s, s, 4, on ? Ui.ACCENT : Ui.GLASS);
        c.drawText(tr, l, x + (s - tr.getWidth(l)) / 2, y + 6, on ? 0xFF10121A : Ui.TEXT, false);
    }

    // ───────── Armor ─────────
    private static void armor(DrawContext c, MinecraftClient mc, TextRenderer tr) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        int x = c.getScaledWindowWidth() - 62, y = c.getScaledWindowHeight() - 4 * 20 - 8;
        Ui.panel(c, x, y, 54, 4 * 20 + 2, 5);
        for (int i = 0; i < 4; i++) {
            ItemStack st = mc.player.getEquippedStack(slots[i]);
            int yy = y + 2 + i * 20;
            if (st.isEmpty()) { c.drawText(tr, "—", x + 8, yy + 6, Ui.MUTED, false); continue; }
            c.drawItem(st, x + 4, yy + 2);
            if (st.isDamageable()) {
                int left = st.getMaxDamage() - st.getDamage();
                float f = left / (float) st.getMaxDamage();
                int col = f > 0.5f ? 0xFF7CFFB0 : f > 0.2f ? 0xFFFFD66B : 0xFFFF6B6B;
                String t = String.valueOf((int) (f * 100)) + "%";
                c.drawText(tr, t, x + 24, yy + 3, col, false);
                c.fill(x + 24, yy + 13, x + 24 + 26, yy + 15, 0x33FFFFFF);
                c.fill(x + 24, yy + 13, x + 24 + (int) (26 * f), yy + 15, col);
            }
        }
    }

    // ───────── Target HUD ─────────
    private static void target(DrawContext c, MinecraftClient mc, TextRenderer tr) {
        LivingEntity t = KillEffect.target;
        if (t == null || System.currentTimeMillis() - KillEffect.targetTime > 4000) { hpAnim = -1; return; }
        float hp = t.getHealth(), max = Math.max(1f, t.getMaxHealth());
        hpAnim = hpAnim < 0 ? hp : MathHelper.lerp(0.15f, hpAnim, hp);
        int w = 120, h = 34, x = c.getScaledWindowWidth() / 2 + 24, y = c.getScaledWindowHeight() / 2 + 18;
        Ui.panel(c, x, y, w, h, 5);
        String name = t.getName().getString();
        c.drawText(tr, name, x + 8, y + 6, Ui.TEXT, false);
        String hs = String.format("%.1f", hp);
        c.drawText(tr, hs, x + w - 8 - tr.getWidth(hs), y + 6, Ui.ACCENT_2, false);
        int bx = x + 8, bw = w - 16, by = y + 21;
        Ui.rr(c, bx, by, bw, 5, 2, 0x33FFFFFF);
        Ui.rr(c, bx, by, Math.max(2, (int) (bw * MathHelper.clamp(hpAnim / max, 0f, 1f))), 5, 2, hp / max > 0.5f ? Ui.ACCENT : hp / max > 0.25f ? 0xFFFFD66B : 0xFFFF6B6B);
    }
}
