package dev.lotexcore.gui;

import dev.lotexcore.LotexCore;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

/** Заставка при запуске: галактика, прыжок через звёзды, Welcome → LotexCore. Пропуск — любая клавиша или клик. */
public class IntroScreen extends Screen {
    public static boolean shown;
    private static final float DURATION = 4.6f;

    private final Screen next;
    private final long start = System.nanoTime();

    public IntroScreen(Screen next) { super(Text.literal(LotexCore.NAME)); this.next = next; }

    private float t() { return (System.nanoTime() - start) / 1e9f; }
    private static float seg(float t, float a, float b) { return MathHelper.clamp((t - a) / (b - a), 0f, 1f); }

    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override protected void applyBlur() {}
    @Override public void renderBackground(DrawContext c, int mx, int my, float d) { c.fill(0, 0, width, height, 0xFF000005); }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        float t = t();
        if (t >= DURATION) { client.setScreen(next); return; }
        renderBackground(c, mx, my, delta);

        float fadeIn = seg(t, 0f, 0.7f), fadeOut = 1f - seg(t, DURATION - 0.8f, DURATION);
        float master = fadeIn * fadeOut;

        // туманность: глубокий фон, медленно «наезжает»
        Wallpaper.draw(c, width, height, MathHelper.sin(t * 0.3f) * 0.2f, 0f, 1.05f + t * 0.025f);
        c.fill(0, 0, width, height, Ui.alpha(0xFF000008, 1f - 0.55f * master + 0.2f));   // затемнение

        // звёзды: сначала прыжок, потом успокаиваются
        float warp = 1f - seg(t, 0.4f, 2.6f);
        Stars.draw(c, width, height, t, Math.max(0.0f, warp), 0, 0, master);

        // WELCOME — буквы проявляются по очереди
        String welcome = "W E L C O M E";
        float wa = seg(t, 1.0f, 1.8f);
        if (wa > 0) {
            int ww = textRenderer.getWidth(welcome);
            int a = (int) (255 * wa * fadeOut);
            c.drawText(textRenderer, welcome, (width - ww) / 2, height / 2 - 34, (a << 24) | 0xAEB6D0, false);
        }

        // LOTEXCORE — крупно, с мягким свечением
        String name = "LOTEXCORE";
        float na = seg(t, 1.7f, 2.9f);
        if (na > 0) {
            float scale = 6f + (1f - na) * 1.2f;
            int tw = textRenderer.getWidth(name);
            int shown = Math.max(1, (int) Math.ceil(name.length() * na));
            c.getMatrices().push();
            c.getMatrices().translate(width / 2f, height / 2f - 6, 0);
            c.getMatrices().scale(scale, scale, 1f);
            // свечение
            float pulse = 0.7f + 0.3f * MathHelper.sin(t * 3f);
            for (int g = 3; g >= 1; g--) {
                int ga = (int) (40 * pulse * na * fadeOut / g);
                for (int[] o : new int[][]{{g, 0}, {-g, 0}, {0, g}, {0, -g}})
                    c.drawText(textRenderer, name.substring(0, shown), -tw / 2 + o[0] / 2, o[1] / 2, (ga << 24) | 0x8F9BFF, false);
            }
            int a = (int) (255 * na * fadeOut);
            c.drawText(textRenderer, name.substring(0, shown), -tw / 2, 0, (a << 24) | 0xF1F3F8, false);
            c.getMatrices().pop();
        }

        // линия-вспышка под названием
        float la = seg(t, 2.6f, 3.4f);
        if (la > 0) {
            int lw = (int) (180 * la), y = height / 2 + 48;
            int a = (int) (200 * fadeOut);
            c.fill(width / 2 - lw, y, width / 2 + lw, y + 1, (a << 24) | 0x8F9BFF);
        }

        String hint = "нажмите любую клавишу, чтобы пропустить";
        c.drawText(textRenderer, hint, (width - textRenderer.getWidth(hint)) / 2, height - 16, Ui.alpha(0xFF555A68, master), false);
    }

    private boolean skip() { if (t() > 0.4f) { client.setScreen(next); } return true; }
    @Override public boolean keyPressed(int k, int s, int m) { return skip(); }
    @Override public boolean mouseClicked(double x, double y, int b) { return skip(); }
}
