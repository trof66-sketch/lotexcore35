package dev.lotexcore.hud;

import dev.lotexcore.gui.Ui;
import dev.lotexcore.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

/** Кастомные прицелы, хитмаркер и счётчик комбо. */
public final class Crosshair {
    public static long hitTime;       // когда последний раз ударили
    public static int combo;
    public static long lastComboHit;

    private static float gap = 3f;

    private Crosshair() {}

    public static void onAttack() {
        long now = System.currentTimeMillis();
        hitTime = now;
        combo = (now - lastComboHit < 2500) ? combo + 1 : 1;
        lastComboHit = now;
    }

    public static void tickCombo(MinecraftClient mc) {
        if (mc.player != null && mc.player.hurtTime > 0) combo = 0;
        if (System.currentTimeMillis() - lastComboHit > 2500) combo = 0;
    }

    public static void render(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || !mc.options.getPerspective().isFirstPerson()) return;
        int cx = c.getScaledWindowWidth() / 2, cy = c.getScaledWindowHeight() / 2;

        boolean onTarget = mc.targetedEntity != null;
        int col = onTarget ? 0xFFFF5A6A : Ui.ACCENT_2;
        float cd = mc.player.getAttackCooldownProgress(0f);

        // зазор «дышит»: шире при беге и в прыжке, сжимается при наведении на цель
        float want = 3f + (mc.player.isSprinting() ? 2f : 0f) + (!mc.player.isOnGround() ? 2f : 0f) - (onTarget ? 1f : 0f);
        gap = MathHelper.lerp(0.2f, gap, want);
        int g = Math.round(gap);

        boolean on = Modules.CROSSHAIR.enabled;
        if (on) switch (Modules.CROSSHAIR.mode) {
            case 0 -> { // Dot
                Ui.rr(c, cx - 2, cy - 2, 4, 4, 2, 0xFF000000 | (col & 0xFFFFFF));
                Ui.rr(c, cx - 1, cy - 1, 2, 2, 1, 0xFFFFFFFF);
            }
            case 1 -> { // Classic cross with gap
                int l = 5;
                bar(c, cx - g - l, cy - 1, l, 2, col); bar(c, cx + g, cy - 1, l, 2, col);
                bar(c, cx - 1, cy - g - l, 2, l, col); bar(c, cx - 1, cy + g, 2, l, col);
            }
            case 2 -> { // Circle
                ring(c, cx, cy, 6 + g / 2f, 1f, col, 1f);
                c.fill(cx, cy, cx + 1, cy + 1, 0xFFFFFFFF);
            }
            case 3 -> { // Cooldown ring: кольцо заполняется по мере перезарядки удара
                ring(c, cx, cy, 8, 1.2f, 0x33FFFFFF, 1f);
                ring(c, cx, cy, 8, 1.2f, cd >= 1f ? 0xFF7CFFB0 : col, cd);
                c.fill(cx - 1, cy - 1, cx + 1, cy + 1, 0xFFFFFFFF);
            }
            case 4 -> { // Diamond
                int r = 6 + g / 2;
                for (int i = 0; i <= r; i++) {
                    px(c, cx + i, cy - r + i, col); px(c, cx - i, cy - r + i, col);
                    px(c, cx + i, cy + r - i, col); px(c, cx - i, cy + r - i, col);
                }
            }
            default -> { // Chevron
                for (int i = 0; i < 6; i++) {
                    px(c, cx - 6 + i, cy - 7 + i + 0 - g / 2, col); px(c, cx + 6 - i, cy - 7 + i - g / 2, col);
                    px(c, cx - 6 + i, cy - 6 + i - g / 2, col); px(c, cx + 6 - i, cy - 6 + i - g / 2, col);
                }
                c.fill(cx - 1, cy - 1, cx + 1, cy + 1, 0xFFFFFFFF);
            }
        }

        // индикатор перезарядки под прицелом (для стилей без кольца)
        if (on && Modules.CROSSHAIR.mode != 3 && cd < 1f) {
            int w = 20, y = cy + 14;
            c.fill(cx - w / 2, y, cx + w / 2, y + 2, 0x44FFFFFF);
            c.fill(cx - w / 2, y, cx - w / 2 + (int) (w * cd), y + 2, col);
        }

        // хитмаркер
        if (Modules.HITMARKER.enabled) {
            float t = (System.currentTimeMillis() - hitTime) / 220f;
            if (t >= 0 && t < 1f) {
                int a = (int) ((1f - t) * 255), o = 4 + (int) (t * 4), l = 4;
                int hc = (a << 24) | 0xFFFFFF;
                for (int i = 0; i < l; i++) {
                    px(c, cx + o + i, cy + o + i, hc); px(c, cx - o - i, cy + o + i, hc);
                    px(c, cx + o + i, cy - o - i, hc); px(c, cx - o - i, cy - o - i, hc);
                }
            }
        }

        // комбо
        if (Modules.COMBO.enabled && combo > 1) {
            String s = "Combo x" + combo;
            int w = mc.textRenderer.getWidth(s) + 12;
            Ui.panel(c, cx - w / 2, cy + 28, w, 14, 5);
            c.drawText(mc.textRenderer, s, cx - w / 2 + 6, cy + 32, Ui.ACCENT_2, false);
        }
    }

    private static void bar(DrawContext c, int x, int y, int w, int h, int col) {
        c.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0x88000000);   // тёмная обводка
        c.fill(x, y, x + w, y + h, col);
    }
    private static void px(DrawContext c, int x, int y, int col) { c.fill(x, y, x + 1, y + 1, col); }

    /** Дуга/кольцо, frac — доля окружности от верхней точки по часовой стрелке. */
    private static void ring(DrawContext c, int cx, int cy, float r, float th, int col, float frac) {
        int steps = (int) (r * 14);
        for (int i = 0; i < steps * frac; i++) {
            double a = -Math.PI / 2 + 2 * Math.PI * i / steps;
            int x = (int) Math.round(cx + Math.cos(a) * r), y = (int) Math.round(cy + Math.sin(a) * r);
            c.fill(x, y, x + (int) Math.ceil(th), y + (int) Math.ceil(th), col);
        }
    }
}
