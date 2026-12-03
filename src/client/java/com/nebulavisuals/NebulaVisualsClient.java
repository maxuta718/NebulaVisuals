package com.nebulavisuals;

import com.nebulavisuals.config.VisualSettings;
import com.nebulavisuals.friend.FriendManager;
import com.nebulavisuals.gui.NebulaClickGuiScreen;
import com.nebulavisuals.hud.HudRenderer;
import com.nebulavisuals.hud.PvpHudOverlay;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NebulaVisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "nebulavisuals";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        LOGGER.info("NebulaVisuals initialized for Minecraft 1.21.11");

        FriendManager.addFriend("FriendNick");

        HudRenderCallback.EVENT.register(HudRenderer::render);
        HudRenderCallback.EVENT.register(PvpHudOverlay::render);

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nebulavisuals.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.nebulavisuals.main"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null && client.player != null) {
                    client.setScreen(new NebulaClickGuiScreen());
                }
                LOGGER.debug(
                        "Menu key pressed | FriendHitboxes={} | NoCrystalParticles={}",
                        VisualSettings.friendHitboxesEnabled,
                        VisualSettings.noCrystalParticlesEnabled
                );
            }
        });
    }
}
