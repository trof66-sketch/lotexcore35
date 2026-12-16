package dev.lotexcore.render;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.lotexcore.LotexCore;
import dev.lotexcore.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.CameraSubmersionType;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;

/** Сфера с панорамной текстурой вокруг камеры. Текстуры зеркальны по ширине, поэтому шва нет. */
public final class SkyRenderer {
    private static final Identifier[] TEX = {
            Identifier.of(LotexCore.ID, "textures/sky/clouds.png"),
            Identifier.of(LotexCore.ID, "textures/sky/space.png"),
            Identifier.of(LotexCore.ID, "textures/sky/nebula.png")
    };
    private static final int SLICES = 64, STACKS = 32;
    private static final float R = 90f;

    private SkyRenderer() {}

    public static boolean shouldRender(Camera camera) {
        MinecraftClient mc = MinecraftClient.getInstance();
        return Modules.SKY.enabled && mc.world != null
                && mc.world.getRegistryKey() == World.OVERWORLD
                && camera.getSubmersionType() == CameraSubmersionType.NONE;
    }

    public static void draw(Camera camera) {
        MinecraftClient mc = MinecraftClient.getInstance();
        float time = (mc.world.getTime() + mc.getRenderTickCounter().getTickDelta(false)) / 20f;
        float spin = time * 0.004f;   // очень медленное вращение неба

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        RenderSystem.setShaderTexture(0, TEX[Math.min(Modules.SKY.mode, TEX.length - 1)]);

        Matrix4fStack mv = RenderSystem.getModelViewStack();
        mv.pushMatrix();
        mv.identity();
        mv.rotate(camera.getRotation().conjugate(new Quaternionf()));   // только поворот камеры, без позиции

        BufferBuilder b = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        for (int i = 0; i < STACKS; i++) {
            float la0 = (float) Math.PI * (i / (float) STACKS - 0.5f), la1 = (float) Math.PI * ((i + 1) / (float) STACKS - 0.5f);
            float v0 = 1f - i / (float) STACKS, v1 = 1f - (i + 1) / (float) STACKS;
            for (int j = 0; j < SLICES; j++) {
                float lo0 = (float) (2 * Math.PI * j / SLICES), lo1 = (float) (2 * Math.PI * (j + 1) / SLICES);
                float u0 = j / (float) SLICES + spin, u1 = (j + 1) / (float) SLICES + spin;
                vtx(b, la0, lo0, u0, v0);
                vtx(b, la0, lo1, u1, v0);
                vtx(b, la1, lo1, u1, v1);
                vtx(b, la1, lo0, u0, v1);
            }
        }
        BufferRenderer.drawWithGlobalProgram(b.end());

        mv.popMatrix();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static void vtx(BufferBuilder b, float lat, float lon, float u, float v) {
        float c = (float) Math.cos(lat);
        b.vertex(R * c * (float) Math.sin(lon), R * (float) Math.sin(lat), -R * c * (float) Math.cos(lon))
                .texture(u, v).color(255, 255, 255, 255);
    }
}
