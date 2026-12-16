package dev.lotexcore;

import dev.lotexcore.fx.KillEffect;
import dev.lotexcore.gui.ClickGui;
import dev.lotexcore.hud.Hud;
import dev.lotexcore.module.Modules;
import dev.lotexcore.render.HitboxRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LotexCore implements ClientModInitializer {
    public static final String ID = "lotexcore";
    public static final String NAME = "LotexCore";
    public static final Logger LOG = LoggerFactory.getLogger(NAME);

    public static KeyBinding menuKey;
    public static KeyBinding zoomKey;
    private static boolean rsDown, titled;

    @Override
    public void onInitializeClient() {
        Modules.load();

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.lotexcore.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "key.categories.lotexcore"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.lotexcore.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "key.categories.lotexcore"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menuKey.wasPressed()) {
                if (mc.currentScreen == null) mc.setScreen(new ClickGui());
            }
            // запасной путь: напрямую читаем Right Shift, даже если привязку клавиш сбило другое
            boolean rs = GLFW.glfwGetKey(mc.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            if (rs && !rsDown && mc.currentScreen == null && mc.world != null) mc.setScreen(new ClickGui());
            rsDown = rs;
            if (!titled) { titled = true; GLFW.glfwSetWindowTitle(mc.getWindow().getHandle(), "LotexCore 1.21.4"); }
            Modules.tick(mc);
            KillEffect.tick(mc);
            dev.lotexcore.hud.Crosshair.tickCombo(mc);
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient) { KillEffect.onAttack(entity); dev.lotexcore.hud.Crosshair.onAttack(); }
            return ActionResult.PASS;
        });

        HudRenderCallback.EVENT.register(Hud::render);
        WorldRenderEvents.AFTER_ENTITIES.register(HitboxRenderer::render);

        Runtime.getRuntime().addShutdownHook(new Thread(Modules::save));
        LOG.info("LotexCore загружен. Меню — Right Shift.");
    }
}
