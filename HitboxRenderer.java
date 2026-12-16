package dev.lotexcore.render;

import dev.lotexcore.module.Modules;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Combat Hitbox: боксы целей. Красный — цель в радиусе удара (3 блока), голубой — дальше. Только визуал. */
public final class HitboxRenderer {
    private HitboxRenderer() {}

    public static void render(WorldRenderContext ctx) {
        if (!Modules.HITBOX.enabled) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null || ctx.consumers() == null) return;

        MatrixStack ms = ctx.matrixStack();
        Vec3d cam = ctx.camera().getPos();
        float td = ctx.tickCounter().getTickDelta(true);
        VertexConsumer vc = ctx.consumers().getBuffer(RenderLayer.getLines());
        boolean all = Modules.HITBOX.mode == 1;
        Vec3d eye = mc.player.getEyePos();

        for (Entity e : mc.world.getEntities()) {
            if (e == mc.player || !(e instanceof LivingEntity) || e.isInvisibleTo(mc.player) && !(e instanceof PlayerEntity)) continue;
            if (!all && !(e instanceof PlayerEntity)) continue;
            if (e.squaredDistanceTo(mc.player) > 48 * 48) continue;

            Box box = e.getBoundingBox()
                    .offset(e.getLerpedPos(td).subtract(e.getPos()))
                    .expand(e.getTargetingMargin());
            double dist = Math.sqrt(distSq(box, eye));
            boolean inReach = dist <= 3.0;

            float r = inReach ? 1f : 0.55f, g = inReach ? 0.18f : 0.85f, b = inReach ? 0.22f : 1f;
            VertexRendering.drawBox(ms, vc, box.offset(-cam.x, -cam.y, -cam.z), r, g, b, 1f);
        }
    }

    /** Квадрат расстояния от точки до ближайшей точки коробки. */
    private static double distSq(Box b, Vec3d p) {
        double dx = Math.max(Math.max(b.minX - p.x, 0), p.x - b.maxX);
        double dy = Math.max(Math.max(b.minY - p.y, 0), p.y - b.maxY);
        double dz = Math.max(Math.max(b.minZ - p.z, 0), p.z - b.maxZ);
        return dx * dx + dy * dy + dz * dz;
    }
}
