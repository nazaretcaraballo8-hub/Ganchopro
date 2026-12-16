package com.ganchopro.client;

import com.ganchopro.GanchoPro;
import com.ganchopro.HookManager;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.MathHelper;

import java.nio.file.Files;
import java.nio.file.Path;

/** Ajustes del jugador (se guardan en config/ganchopro.json). */
public final class ClientSettings {
    public static double range = HookManager.DEF_RANGE;
    public static double speed = HookManager.DEF_SPEED;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("ganchopro.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static class Data {
        double range = HookManager.DEF_RANGE;
        double speed = HookManager.DEF_SPEED;
    }

    private ClientSettings() {}

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Data d = GSON.fromJson(Files.readString(FILE), Data.class);
                if (d != null) {
                    range = MathHelper.clamp(d.range, HookManager.MIN_RANGE, HookManager.MAX_RANGE);
                    speed = MathHelper.clamp(d.speed, HookManager.MIN_SPEED, HookManager.MAX_SPEED);
                }
            }
        } catch (Exception e) {
            GanchoPro.LOGGER.warn("No se pudo leer la configuracion de Gancho Pro", e);
        }
    }

    public static void save() {
        try {
            Data d = new Data();
            d.range = range;
            d.speed = speed;
            Files.writeString(FILE, GSON.toJson(d));
        } catch (Exception e) {
            GanchoPro.LOGGER.warn("No se pudo guardar la configuracion de Gancho Pro", e);
        }
    }

    public static void reset() {
        range = HookManager.DEF_RANGE;
        speed = HookManager.DEF_SPEED;
    }

    /** Envia los ajustes actuales al servidor. */
    public static void send() {
        if (!ClientPlayNetworking.canSend(GanchoPro.SETTINGS_PACKET)) return;
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeDouble(range);
        buf.writeDouble(speed);
        ClientPlayNetworking.send(GanchoPro.SETTINGS_PACKET, buf);
    }
}
