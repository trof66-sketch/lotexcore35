package dev.lotexcore.gui;

import dev.lotexcore.LotexCore;
import dev.lotexcore.module.Category;
import dev.lotexcore.module.Module;
import dev.lotexcore.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Меню LotexCore. Открывается и закрывается на Right Shift. ЛКМ — вкл/выкл, ПКМ — сменить режим. */
public class ClickGui extends Screen {
    private static final int W = 440, H = 250, ROW_H = 26, GAP = 8;

    private Category tab = Category.VISUALS;
    private float scroll, scrollTarget;
    private final long opened = System.nanoTime();
    private int px, py;

    public ClickGui() { super(Text.literal(LotexCore.NAME)); }

    @Override public boolean shouldPause() { return false; }

    @Override protected void init() {
        px = (width - W) / 2;
        py = (height - H) / 2;
    }

    @Override public void renderBackground(DrawContext c, int mx, int my, float d) {
        c.fill(0, 0, width, height, 0x66000000);   // только затемнение, без размытия
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        renderBackground(c, mx, my, delta);
        float t = MathHelper.clamp((System.nanoTime() - opened) / 180_000_000f, 0f, 1f);
        float ease = 1f - (1f - t) * (1f - t) * (1f - t);
        TextRenderer tr = textRenderer;

        int oy = (int) ((1f - ease) * 10);
        c.getMatrices().push();
        c.getMatrices().translate(0, oy, 0);

        Ui.rr(c, px - 1, py - 1, W + 2, H + 2, 9, Ui.alpha(Ui.LINE, ease));
        Ui.rr(c, px, py, W, H, 8, Ui.alpha(Ui.BG, ease));

        // шапка: логотип-ромб и название (аватарки нет)
        for (int i = 0; i < 5; i++) c.fill(px + 20 - i, py + 17 + i, px + 21 + i, py + 18 + i, Ui.alpha(Ui.ACCENT, ease));
        for (int i = 0; i < 4; i++) c.fill(px + 16 + i, py + 22 + i, px + 25 - i, py + 23 + i, Ui.alpha(Ui.ACCENT, ease));
        c.drawText(tr, LotexCore.NAME, px + 32, py + 17, Ui.alpha(Ui.TEXT, ease), false);

        // вкладки
        int tx = px + 32 + tr.getWidth(LotexCore.NAME) + 22;
        for (Category cat : Category.values()) {
            boolean on = cat == tab;
            int col = on ? Ui.TEXT : Ui.MUTED;
            c.drawText(tr, cat.title, tx, py + 17, Ui.alpha(col, ease), false);
            if (on) c.fill(tx, py + 28, tx + tr.getWidth(cat.title), py + 29, Ui.alpha(Ui.ACCENT, ease));
            tx += tr.getWidth(cat.title) + 16;
        }
        c.fill(px + 14, py + 36, px + W - 14, py + 37, Ui.LINE);

        // список модулей (2 колонки) со скроллом
        List<Module> mods = Modules.of(tab);
        int listTop = py + 44, listBottom = py + H - 24, colW = (W - 28 - GAP) / 2;
        int rows = (mods.size() + 1) / 2;
        float maxScroll = Math.max(0, rows * (ROW_H + 6) - (listBottom - listTop));
        scrollTarget = MathHelper.clamp(scrollTarget, 0, maxScroll);
        scroll = MathHelper.lerp(0.25f, scroll, scrollTarget);

        c.enableScissor(px, listTop, px + W, listBottom);
        String hover = null;
        for (int i = 0; i < mods.size(); i++) {
            Module m = mods.get(i);
            int x = px + 14 + (i % 2) * (colW + GAP);
            int y = listTop + (i / 2) * (ROW_H + 6) - (int) scroll;
            boolean hot = mx >= x && mx < x + colW && my >= y && my < y + ROW_H && my >= listTop && my < listBottom;
            if (hot) hover = m.description + (m.hasModes() ? "   ·   ПКМ — режим" : "");

            Ui.rr(c, x, y, colW, ROW_H, 6, Ui.alpha(m.enabled ? Ui.ROW_ON : Ui.ROW, ease));
            if (hot) Ui.rr(c, x, y, colW, ROW_H, 6, 0x10FFFFFF);
            c.drawText(tr, m.name, x + 10, y + 9, m.enabled ? Ui.TEXT : 0xFF8A8F9B, false);

            // режим (если есть) и переключатель
            int sw = 24, sx = x + colW - sw - 8;
            if (m.hasModes()) {
                String ms = m.modeName();
                c.drawText(tr, ms, sx - 8 - tr.getWidth(ms), y + 9, m.enabled ? Ui.ACCENT_2 : Ui.MUTED, false);
            }
            Ui.rr(c, sx, y + 8, sw, 11, 5, m.enabled ? Ui.ACCENT : 0xFF2A2D38);
            int kx = m.enabled ? sx + sw - 10 : sx + 1;
            Ui.rr(c, kx, y + 9, 9, 9, 4, 0xFFF4F5F8);
        }
        c.disableScissor();

        // подвал
        c.fill(px + 14, py + H - 22, px + W - 14, py + H - 21, Ui.LINE);
        String foot = hover != null ? hover : "Right Shift — закрыть   ·   ЛКМ — вкл/выкл   ·   ПКМ — режим";
        c.drawText(tr, foot, px + 14, py + H - 15, Ui.MUTED, false);
        String v = "v1.0";
        c.drawText(tr, v, px + W - 14 - tr.getWidth(v), py + H - 15, Ui.MUTED, false);

        c.getMatrices().pop();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        TextRenderer tr = textRenderer;
        int oy = 0;
        // вкладки
        int tx = px + 32 + tr.getWidth(LotexCore.NAME) + 22;
        for (Category cat : Category.values()) {
            int w = tr.getWidth(cat.title);
            if (mx >= tx - 4 && mx <= tx + w + 4 && my >= py + 10 && my <= py + 32) {
                if (tab != cat) { tab = cat; scroll = scrollTarget = 0; }
                return true;
            }
            tx += w + 16;
        }
        // модули
        List<Module> mods = Modules.of(tab);
        int listTop = py + 44, listBottom = py + H - 24, colW = (W - 28 - GAP) / 2;
        if (my < listTop || my >= listBottom) return super.mouseClicked(mx, my, button);
        for (int i = 0; i < mods.size(); i++) {
            int x = px + 14 + (i % 2) * (colW + GAP);
            int y = listTop + (i / 2) * (ROW_H + 6) - (int) scroll;
            if (mx >= x && mx < x + colW && my >= y && my < y + ROW_H) {
                Module m = mods.get(i);
                if (button == 0) m.toggle();
                else if (button == 1) m.cycleMode();
                else if (button == 2) m.toggle();
                Modules.save();
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        scrollTarget -= (float) v * 24f;
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT || key == GLFW.GLFW_KEY_ESCAPE) { close(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override public void close() { Modules.save(); super.close(); }
}
