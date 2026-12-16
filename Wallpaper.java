package dev.lotexcore.gui;

import dev.lotexcore.LotexCore;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/** Свои обои для меню: .minecraft/config/lotexcore/wallpaper.png. Любой PNG/JPG, хоть 4K. */
public final class Wallpaper {
    private static final Identifier DEFAULT = Identifier.of(LotexCore.ID, "textures/sky/space.png");
    private static final Identifier CUSTOM = Identifier.of(LotexCore.ID, "wallpaper_custom");
    private static boolean loaded, hasCustom;
    private static int tw, th;

    private Wallpaper() {}

    public static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("lotexcore").resolve("wallpaper.png"); }

    public static void ensureLoaded() {
        if (loaded) return;
        loaded = true;
        try {
            Path f = file();
            if (!Files.exists(f)) return;
            NativeImage img = NativeImage.read(Files.newInputStream(f));
            tw = img.getWidth(); th = img.getHeight();
            NativeImageBackedTexture tex = new NativeImageBackedTexture(img);
            MinecraftClient.getInstance().getTextureManager().registerTexture(CUSTOM, tex);
            hasCustom = true;
        } catch (Exception e) { LotexCore.LOG.warn("Не удалось загрузить обои", e); hasCustom = false; }
    }

    /** Принимает любую картинку (PNG/JPG/BMP...), конвертирует в PNG и перезагружает. */
    public static boolean set(Path source) {
        try {
            BufferedImage bi = ImageIO.read(source.toFile());
            if (bi == null) return false;
            Files.createDirectories(file().getParent());
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            ImageIO.write(bi, "png", bo);
            Files.write(file(), bo.toByteArray());
            MinecraftClient.getInstance().getTextureManager().destroyTexture(CUSTOM);
            loaded = false; hasCustom = false;
            ensureLoaded();
            return hasCustom;
        } catch (Exception e) { LotexCore.LOG.warn("Не удалось установить обои", e); return false; }
    }

    public static void reset() {
        try { Files.deleteIfExists(file()); } catch (Exception ignored) {}
        MinecraftClient.getInstance().getTextureManager().destroyTexture(CUSTOM);
        loaded = true; hasCustom = false;
    }

    public static boolean isCustom() { return hasCustom; }

    /** Рисует обои «cover» на весь экран с небольшим смещением (параллакс). */
    public static void draw(DrawContext c, int w, int h, float ox, float oy, float zoom) {
        ensureLoaded();
        Identifier id; int iw, ih, u0 = 0;
        if (hasCustom) { id = CUSTOM; iw = tw; ih = th; }
        else { id = DEFAULT; iw = 1024; ih = 512; }   // левая половина бесшовной панорамы
        int texW = hasCustom ? tw : 2048, texH = hasCustom ? th : 512;

        float screenAspect = w / (float) h, imgAspect = iw / (float) ih;
        // область текстуры, видимая при «cover» + запас на параллакс и зум
        float rw, rh;
        if (imgAspect > screenAspect) { rh = ih; rw = ih * screenAspect; } else { rw = iw; rh = iw / screenAspect; }
        rw /= zoom; rh /= zoom;
        float maxX = iw - rw, maxY = ih - rh;
        float u = Math.max(0, Math.min(maxX, maxX / 2 + ox * maxX / 2));
        float v = Math.max(0, Math.min(maxY, maxY / 2 + oy * maxY / 2));
        c.drawTexture(RenderLayer::getGuiTextured, id, 0, 0, u + u0, v, w, h, Math.round(rw), Math.round(rh), texW, texH);
    }
}
