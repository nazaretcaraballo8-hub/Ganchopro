package com.ganchopro.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class GanchoProClient implements ClientModInitializer {
    public static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        ClientSettings.load();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.ganchopro.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.ganchopro"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.player != null && client.currentScreen == null) {
                    client.setScreen(new GanchoProScreen(null));
                }
            }
        });

        // Al entrar a un mundo/servidor, mandar los ajustes guardados.
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> ClientSettings.send());
    }
}
