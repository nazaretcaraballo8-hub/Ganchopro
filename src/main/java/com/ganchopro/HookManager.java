package com.ganchopro;

import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/** Guarda los ajustes de cada jugador y mueve a los jugadores que estan usando el gancho. */
public final class HookManager {
    public static final double MIN_RANGE = 5, MAX_RANGE = 100, DEF_RANGE = 30;
    public static final double MIN_SPEED = 0.3, MAX_SPEED = 3.0, DEF_SPEED = 1.0;

    private static final class Settings {
        double range = DEF_RANGE;
        double speed = DEF_SPEED;
    }

    private static final class Active {
        final ServerWorld world;
        final Vec3d target;
        final double speed;
        Vec3d last;
        int ticks = 0;
        int stuck = 0;

        Active(ServerWorld world, Vec3d target, double speed, Vec3d start) {
            this.world = world;
            this.target = target;
            this.speed = speed;
            this.last = start;
        }
    }

    private static final Map<UUID, Settings> SETTINGS = new HashMap<>();
    private static final Map<UUID, Active> ACTIVE = new HashMap<>();

    private HookManager() {}

    public static void setSettings(ServerPlayerEntity player, double range, double speed) {
        Settings s = SETTINGS.computeIfAbsent(player.getUuid(), id -> new Settings());
        s.range = MathHelper.clamp(range, MIN_RANGE, MAX_RANGE);
        s.speed = MathHelper.clamp(speed, MIN_SPEED, MAX_SPEED);
    }

    public static double getRange(ServerPlayerEntity player) {
        return SETTINGS.getOrDefault(player.getUuid(), new Settings()).range;
    }

    public static double getSpeed(ServerPlayerEntity player) {
        return SETTINGS.getOrDefault(player.getUuid(), new Settings()).speed;
    }

    public static boolean isActive(ServerPlayerEntity player) {
        return ACTIVE.containsKey(player.getUuid());
    }

    public static void start(ServerPlayerEntity player, Vec3d target) {
        ACTIVE.put(player.getUuid(),
                new Active((ServerWorld) player.getWorld(), target, getSpeed(player), player.getPos()));
    }

    public static void release(ServerPlayerEntity player) {
        ACTIVE.remove(player.getUuid());
    }

    public static void forget(ServerPlayerEntity player) {
        ACTIVE.remove(player.getUuid());
        SETTINGS.remove(player.getUuid());
    }

    public static void tick(MinecraftServer server) {
        Iterator<Map.Entry<UUID, Active>> it = ACTIVE.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Active> entry = it.next();
            Active a = entry.getValue();
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(entry.getKey());

            if (p == null || !p.isAlive() || p.getWorld() != a.world || p.isSneaking()) {
                it.remove();
                continue;
            }

            Vec3d eye = p.getEyePos();
            Vec3d diff = a.target.subtract(eye);
            double dist = diff.length();

            // Llegamos, nos quedamos atascados o paso demasiado tiempo -> soltar.
            Vec3d pos = p.getPos();
            if (pos.squaredDistanceTo(a.last) < 0.0025) {
                a.stuck++;
            } else {
                a.stuck = 0;
            }
            a.last = pos;

            if (dist < Math.max(2.0, a.speed) || a.stuck > 8 || ++a.ticks > 400) {
                it.remove();
                continue;
            }

            Vec3d velocity = diff.normalize().multiply(Math.min(a.speed, dist));
            p.setVelocity(velocity);
            p.velocityModified = true;
            p.fallDistance = 0;

            // Cuerda de particulas desde la mano hasta el objetivo.
            if (server.getTicks() % 2 == 0) {
                Vec3d hand = eye.add(0, -0.4, 0);
                Vec3d line = a.target.subtract(hand);
                int steps = (int) Math.max(1, Math.min(40, line.length()));
                for (int i = 1; i <= steps; i++) {
                    Vec3d pt = hand.add(line.multiply(i / (double) steps));
                    a.world.spawnParticles(ParticleTypes.CRIT, pt.x, pt.y, pt.z, 1, 0, 0, 0, 0);
                }
            }
        }
    }
}
