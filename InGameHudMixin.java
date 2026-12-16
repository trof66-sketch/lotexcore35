package dev.lotexcore.mixin;

import dev.lotexcore.hud.Crosshair;
import dev.lotexcore.module.Modules;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Прячет ванильный прицел, когда включён Crosshair LotexCore. */
@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true, require = 0)
    private void lotexcore$crosshair(DrawContext c, RenderTickCounter t, CallbackInfo ci) {
        if (Modules.CROSSHAIR.enabled) { Crosshair.render(c); ci.cancel(); }
        else if (Modules.COMBO.enabled || Modules.HITMARKER.enabled) Crosshair.render(c); // только комбо/хитмаркер
    }
}
