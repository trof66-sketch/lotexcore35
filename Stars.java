package dev.lotexcore.gui;

import net.minecraft.client.gui.DrawContext;

import java.util.Random;

/** Звёздное поле: летящие звёзды (warp) и мерцающий фон. */
public final class Stars {
    private static final int N = 420;
    private static final float[] X = new float[N], Y = new float[N], Z = new float[N], S = new float[N];
    static {
        Random r = new Random(7);
        for (int i = 0; i < N; i++) { X[i] = r.nextFloat() * 2 - 1; Y[i] = r.nextFloat() * 2 - 1; Z[i] = r.nextFloat(); S[i] = 0.5f + r.nextFloat(); }
    }
    private Stars() {}

    /** warp 0 — спокойное небо, 1 — прыжок в гиперпространство. */
    public static void draw(DrawContext c, int w, int h, float t, float warp, float px, float py, float alpha) {
        float cx = w / 2f + px, cy = h / 2f + py;
        for (int i = 0; i < N; i++) {
            float z = 1f - ((Z[i] + t * (0.04f + warp * 0.5f) * S[i]) % 1f);   // 1 → 0: звезда приближается
            z = Math.max(z, 0.02f);
            float sx = cx + X[i] / z * h * 0.35f, sy = cy + Y[i] / z * h * 0.35f;
            if (sx < -4 || sy < -4 || sx > w + 4 || sy > h + 4) continue;
            float tw = 0.65f + 0.35f * (float) Math.sin(t * 2.2f + i);
            float b = Math.min(1f, (1.15f - z)) * tw * alpha;
            int a = (int) (255 * Math.max(0, Math.min(1, b)));
            int col = (a << 24) | (i % 5 == 0 ? 0x9FB4FF : i % 7 == 0 ? 0xFFD9B0 : 0xFFFFFF);
            int size = z < 0.25f ? 2 : 1;
            if (warp > 0.15f) {   // хвост
                int len = (int) (warp * 26 * (1f - z));
                float dx = (sx - cx), dy = (sy - cy), d = (float) Math.sqrt(dx * dx + dy * dy) + 0.001f;
                for (int k = 1; k <= len; k += 2) {
                    int ta = (int) (a * (1f - k / (float) (len + 1)) * 0.7f);
                    c.fill((int) (sx - dx / d * k), (int) (sy - dy / d * k), (int) (sx - dx / d * k) + size, (int) (sy - dy / d * k) + size, (ta << 24) | (col & 0xFFFFFF));
                }
            }
            c.fill((int) sx, (int) sy, (int) sx + size, (int) sy + size, col);
        }
    }
}
