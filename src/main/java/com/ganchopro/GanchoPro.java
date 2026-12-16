package com.ganchopro;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GanchoPro implements ModInitializer {
    public static final String MOD_ID = "ganchopro";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final Identifier SETTINGS_PACKET = new Identifier(MOD_ID, "settings");

    public static final Item GANCHO_PRO = new GanchoProItem(new FabricItemSettings().maxCount(1));

    @Override
    public void onInitialize() {
        Registry.register(Registries.ITEM, new Identifier(MOD_ID, "gancho_pro"), GANCHO_PRO);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> entries.add(GANCHO_PRO));

        // El cliente envia sus ajustes (alcance y velocidad) al servidor.
        ServerPlayNetworking.registerGlobalReceiver(SETTINGS_PACKET, (server, player, handler, buf, sender) -> {
            double range = buf.readDouble();
            double speed = buf.readDouble();
            server.execute(() -> HookManager.setSettings(player, range, speed));
        });

        ServerTickEvents.END_SERVER_TICK.register(HookManager::tick);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> HookManager.forget(handler.player));
    }
}
