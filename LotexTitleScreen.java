package dev.lotexcore.gui;

import dev.lotexcore.LotexCore;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Path;
import java.util.List;

/** Главное меню LotexCore: объёмный логотип, 3D-кнопки с параллаксом, свои обои (перетащите картинку в окно). */
public class LotexTitleScreen extends Screen {
    private static final long BORN = System.nanoTime();
    private final String[] labels = {"Одиночная игра", "Сетевая игра", "Настройки", "Выход"};
    private float mx, my;               // сглаженное смещение мыши [-1..1]
    private final float[] lift = new float[4];
    private String toast; private long toastTime;

    public LotexTitleScreen() { super(Text.literal(LotexCore.NAME)); }

    @Override protected void applyBlur() {}
    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override public void renderBackground(DrawContext c, int a, int b, float d) {}

    private int bw() { return 190; }
    private int bx() { return (width - bw()) / 2; }
    private int by(int i) { return height / 2 - 4 + i * 30; }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        float t = (System.nanoTime() - BORN) / 1e9f;
        float fade = MathHelper.clamp(t / 0.8f, 0f, 1f);
        float tx = (mouseX / (float) width - .5f) * 2, ty = (mouseY / (float) height - .5f) * 2;
        mx = MathHelper.lerp(0.08f, mx, tx); my = MathHelper.lerp(0.08f, my, ty);

        // обои + звёзды (параллакс: фон двигается меньше, звёзды больше)
        Wallpaper.draw(c, width, height, mx * 0.6f, my * 0.6f, 1.12f);
        c.fill(0, 0, width, height, 0x55000008);
        Stars.draw(c, width, height, t, 0f, -mx * 14, -my * 10, 0.9f);
        // виньетка
        for (int i = 0; i < 6; i++) c.fill(0, i * 14, width, i * 14 + 14, (int) (28 - i * 4) << 24);
        for (int i = 0; i < 6; i++) c.fill(0, height - i * 14 - 14, width, height - i * 14, (int) (28 - i * 4) << 24);

        // ───── объёмный логотип LOTEXCORE ─────
        String name = "LOTEXCORE";
        float scale = Math.min(9f, width / (float) (textRenderer.getWidth(name) + 20));
        int tw = textRenderer.getWidth(name);
        float bob = MathHelper.sin(t * 1.4f) * 2f;
        float cx = width / 2f, cy = height / 2f - 76 + bob;
        int layers = 14;
        for (int i = layers; i >= 0; i--) {
            float k = i / (float) layers;                         // 1 — самый глубокий слой
            float ox = -mx * 7f * k * 1.6f + k * 2.2f;
            float oy = -my * 5f * k * 1.6f + k * 4.2f;
            int col; int a = (int) (255 * fade);
            if (i == 0) col = (a << 24) | 0xF4F6FA;               // лицевая грань
            else { int sh = (int) (170 - 130 * k); col = (a << 24) | (sh * 0x010000) | ((sh + 10) * 0x000100) | Math.min(255, sh + 40); }
            c.getMatrices().push();
            c.getMatrices().translate(cx + ox, cy + oy, 0);
            c.getMatrices().scale(scale, scale, 1f);
            c.drawText(textRenderer, name, -tw / 2, 0, col, false);
            c.getMatrices().pop();
        }
        // блик на лицевой грани
        float sweep = ((t * 0.35f) % 1.6f) - 0.3f;
        int gx = (int) (cx - tw * scale / 2 + sweep * tw * scale);
        c.enableScissor(Math.max(0, gx), 0, Math.max(0, gx + 10), height);
        c.getMatrices().push();
        c.getMatrices().translate(cx, cy, 0); c.getMatrices().scale(scale, scale, 1f);
        c.drawText(textRenderer, name, -tw / 2, 0, 0xFF8F9BFF, false);
        c.getMatrices().pop();
        c.disableScissor();

        String sub = "V I S U A L   C L I E N T";
        c.drawText(textRenderer, sub, (width - textRenderer.getWidth(sub)) / 2 - (int) (mx * 3), (int) cy + (int) (9 * scale) + 12, Ui.alpha(0xFF9AA2B8, fade), false);

        // ───── 3D-кнопки ─────
        for (int i = 0; i < 4; i++) {
            int x = bx() + (int) (mx * 4), y = by(i) + (int) (my * 3), w = bw(), h = 22;
            boolean hot = mouseX >= bx() && mouseX < bx() + w && mouseY >= by(i) && mouseY < by(i) + h;
            lift[i] = MathHelper.lerp(0.25f, lift[i], hot ? 1f : 0f);
            int up = (int) (lift[i] * 3);
            int depth = 4;
            // толща (нижняя грань)
            Ui.rr(c, x, y + depth, w, h, 6, Ui.alpha(0xFF090A10, fade));
            Ui.rr(c, x - 1, y - up - 1, w + 2, h + 2, 7, Ui.alpha(hot ? 0x88B7C0FF : 0x30FFFFFF, fade));
            Ui.rr(c, x, y - up, w, h, 6, Ui.alpha(hot ? 0xF0232638 : 0xE0141620, fade));
            // верхний блик
            c.fill(x + 6, y - up + 1, x + w - 6, y - up + 2, Ui.alpha(0x30FFFFFF, fade));
            int tc = hot ? 0xFFFFFFFF : 0xFFC9CEDA;
            c.drawText(textRenderer, labels[i], x + (w - textRenderer.getWidth(labels[i])) / 2, y - up + 7, Ui.alpha(tc, fade), false);
        }

        // подписи
        c.drawText(textRenderer, "LotexCore 1.0  ·  Minecraft 1.21.4", 8, height - 14, 0xFF6F7480, false);
        String w = Wallpaper.isCustom() ? "Обои: свои  ·  R — сбросить" : "Перетащите картинку в окно игры, чтобы поставить свои обои";
        c.drawText(textRenderer, w, width - 8 - textRenderer.getWidth(w), height - 14, 0xFF6F7480, false);
        c.drawText(textRenderer, "Right Shift — меню модулей в игре", 8, 8, 0xFF555A68, false);

        if (toast != null && System.currentTimeMillis() - toastTime < 3000)
            c.drawCenteredTextWithShadow(textRenderer, toast, width / 2, height - 32, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double x, double y, int btn) {
        if (btn != 0) return false;
        for (int i = 0; i < 4; i++) {
            if (x >= bx() && x < bx() + bw() && y >= by(i) && y < by(i) + 22) {
                switch (i) {
                    case 0 -> client.setScreen(new SelectWorldScreen(this));
                    case 1 -> client.setScreen(new MultiplayerScreen(this));
                    case 2 -> client.setScreen(new OptionsScreen(this, client.options));
                    default -> client.scheduleStop();
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_R) { Wallpaper.reset(); say("Обои сброшены"); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void onFilesDropped(List<Path> paths) {
        if (paths.isEmpty()) return;
        say(Wallpaper.set(paths.get(0)) ? "Обои установлены" : "Не удалось открыть файл — нужна картинка PNG или JPG");
    }

    private void say(String s) { toast = s; toastTime = System.currentTimeMillis(); }
}
