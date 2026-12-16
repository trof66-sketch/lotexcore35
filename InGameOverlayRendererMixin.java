package dev.lotexcore.mixin;

import dev.lotexcore.module.Modules;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Low Fire: огонь на экране опускается вниз и не закрывает обзор. */
@Mixin(InGameOverlayRenderer.class)
public class InGameOverlayRendererMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"), require = 0)
    private static void lotexcore$lowFire(MatrixStack m, VertexConsumerProvider p, CallbackInfo ci) {
        if (Modules.LOWFIRE.enabled) m.translate(0f, -0.3f, 0f);
    }
}
