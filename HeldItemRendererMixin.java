package dev.lotexcore.mixin;

import dev.lotexcore.module.Modules;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Swing Animation: заменяет ванильный поворот руки при ударе. */
@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "applySwingOffset", at = @At("HEAD"), cancellable = true)
    private void lotexcore$swing(MatrixStack m, Arm arm, float p, CallbackInfo ci) {
        if (!Modules.SWING.enabled || p <= 0f) return;
        float s = arm == Arm.RIGHT ? 1f : -1f;
        float pi = (float) Math.PI;
        float sin = MathHelper.sin(p * pi);                       // 0 → 1 → 0, плавная дуга
        float ease = MathHelper.sin(MathHelper.sqrt(p) * pi);

        switch (Modules.SWING.mode) {
            case 0 -> { // Smooth: мягкий взмах сверху вниз
                m.translate(s * 0.10f * sin, -0.06f * sin, -0.18f * sin);
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(s * (45f - 18f * sin)));
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(s * -22f * ease));
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-70f * ease));
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(s * -45f));
            }
            case 1 -> { // Slash: диагональный рубящий удар
                m.translate(s * -0.12f * sin, 0.08f * sin, -0.25f * sin);
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(s * (45f + 30f * ease)));
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(s * -55f * ease));
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-95f * ease));
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(s * -45f));
            }
            case 2 -> { // Spin: оборот предмета вокруг своей оси
                m.translate(0f, -0.05f * sin, -0.3f * sin);
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(s * 45f));
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(360f * MathHelper.sin(p * pi / 2f) * 1f));
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(s * -45f));
            }
            case 3 -> { // Poke: быстрый укол вперёд
                m.translate(0f, 0.02f * sin, -0.55f * sin);
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-12f * sin));
            }
            default -> { // Whip: резкий хлёст с отдачей
                float w = MathHelper.sin(p * pi * 2f) * (1f - p);
                m.translate(s * 0.15f * w, 0.05f * sin, -0.2f * sin);
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(s * (45f - 40f * w)));
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(s * -35f * w));
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-60f * sin));
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(s * -45f));
            }
        }
        ci.cancel();
    }
}
