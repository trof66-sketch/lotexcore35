package dev.lotexcore.mixin;

import dev.lotexcore.render.SkyRenderer;
import net.minecraft.client.render.*;
import net.minecraft.client.render.Fog;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Custom Sky: после ванильного неба дорисовываем свой купол с текстурой. */
@Mixin(WorldRenderer.class)
public abstract class WorldRendererMixin {
    @Shadow @Final private DefaultFramebufferSet framebufferSet;

    @Inject(method = "renderSky", at = @At("RETURN"), require = 0)
    private void lotexcore$sky(FrameGraphBuilder builder, Camera camera, float tickDelta, Fog fog, CallbackInfo ci) {
        if (!SkyRenderer.shouldRender(camera)) return;
        FramePass pass = builder.createPass("lotexcore_sky");
        this.framebufferSet.mainFramebuffer = pass.transfer(this.framebufferSet.mainFramebuffer);
        pass.setRenderer(() -> SkyRenderer.draw(camera));
    }
}
