package dev.lotexcore.mixin;

import dev.lotexcore.LotexCore;
import dev.lotexcore.module.Modules;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Zoom: плавно уменьшает FOV, пока зажата клавиша. */
@Mixin(GameRenderer.class)
public class GameRendererMixin {
    private static float lotexcore$k = 1f;

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void lotexcore$zoom(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        float target = 1f;
        if (Modules.ZOOM.enabled && LotexCore.zoomKey != null && LotexCore.zoomKey.isPressed())
            target = 1f / (float) (2 << Modules.ZOOM.mode);       // 2x / 4x / 8x
        lotexcore$k = MathHelper.lerp(0.22f, lotexcore$k, target);
        if (Math.abs(lotexcore$k - 1f) > 0.002f) cir.setReturnValue(cir.getReturnValue() * lotexcore$k);
    }
}
