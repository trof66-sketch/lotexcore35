package dev.lotexcore.mixin;

import dev.lotexcore.gui.IntroScreen;
import dev.lotexcore.gui.LotexTitleScreen;
import dev.lotexcore.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Подменяет ванильное главное меню на LotexCore; при первом запуске показывает заставку. */
@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true, require = 0)
    private Screen lotexcore$title(Screen screen) {
        if (screen != null && screen.getClass() == TitleScreen.class && Modules.MENU.enabled) {
            LotexTitleScreen title = new LotexTitleScreen();
            if (!IntroScreen.shown) { IntroScreen.shown = true; return new IntroScreen(title); }
            return title;
        }
        return screen;
    }
}
