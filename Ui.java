package dev.lotexcore.gui;

import net.minecraft.client.gui.DrawContext;

/** Мелкие помощники отрисовки: скруглённые прямоугольники и цвета в стиле LotexCore. */
public final class Ui {
    public static final int BG       = 0xF0101116;
    public static final int PANEL    = 0xFF171921;
    public static final int ROW      = 0xFF1B1D26;
    public static final int ROW_ON   = 0xFF222534;
    public static final int LINE     = 0x22FFFFFF;
    public static final int TEXT     = 0xFFE9EBEE;
    public static final int MUTED    = 0xFF6F7480;
    public static final int ACCENT   = 0xFF8F9BFF;   // хромово-синий акцент
    public static final int ACCENT_2 = 0xFFC9D2E6;
    public static final int GLASS    = 0xB30B0C10;

    private Ui() {}

    public static int alpha(int color, float a) {
        int al = Math.max(0, Math.min(255, (int) (((color >>> 24) & 0xFF) * a)));
        return (al << 24) | (color & 0xFFFFFF);
    }

    /** Скруглённый прямоугольник (радиус до 4 px) без текстур. */
    public static void rr(DrawContext c, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        r = Math.min(r, Math.min(w, h) / 2);
        if (r <= 0) { c.fill(x, y, x + w, y + h, color); return; }
        c.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            int inset = (int) Math.round(r - Math.sqrt(r * r - (r - i - 0.5) * (r - i - 0.5)));
            c.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            c.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
    }

    public static void panel(DrawContext c, int x, int y, int w, int h, int r) {
        rr(c, x - 1, y - 1, w + 2, h + 2, r + 1, LINE);
        rr(c, x, y, w, h, r, GLASS);
    }

    public static String time(int ticks) {
        int s = ticks / 20;
        return s >= 3600 ? "**:**" : (s / 60) + ":" + String.format("%02d", s % 60);
    }

    public static String roman(int n) {
        String[] r = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        return n >= 0 && n < r.length ? r[n] : String.valueOf(n);
    }
}
