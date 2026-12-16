package dev.lotexcore.module;

import net.minecraft.client.MinecraftClient;

/** Базовый модуль. ЛКМ в меню — вкл/выкл, ПКМ — переключить режим. */
public class Module {
    public final String name;
    public final String description;
    public final Category category;
    public final String[] modes;
    public boolean enabled;
    public int mode;

    public Module(String name, String description, Category category, String... modes) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.modes = modes;
    }

    public void toggle() { setEnabled(!enabled); }

    public void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        if (value) onEnable(); else onDisable();
    }

    public void cycleMode() { if (modes.length > 0) mode = (mode + 1) % modes.length; }
    public String modeName() { return modes.length == 0 ? "" : modes[Math.min(mode, modes.length - 1)]; }
    public boolean hasModes() { return modes.length > 1; }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick(MinecraftClient mc) {}
}
