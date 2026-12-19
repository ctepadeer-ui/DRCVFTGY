package com.petrovich.mod.time;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TimeHistoryManager {
    private static final int MAX_HISTORY_TICKS = 220; // 11 seconds (20 ticks/sec)
    private static final Map<UUID, Deque<PlayerTimeSnapshot>> HISTORY = new HashMap<>();
    private static final Map<UUID, PlayerTimeSnapshot> FUTURE_ANCHOR = new HashMap<>();

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote) {
            return;
        }
        if (!(event.player instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        UUID id = player.getUniqueID();

        Deque<PlayerTimeSnapshot> deque = HISTORY.computeIfAbsent(id, k -> new ArrayDeque<>());
        deque.addLast(capture(player));
        while (deque.size() > MAX_HISTORY_TICKS) {
            deque.removeFirst();
        }
    }

    public static PlayerTimeSnapshot capture(EntityPlayerMP player) {
        return new PlayerTimeSnapshot(
            player.posX, player.posY, player.posZ,
            player.rotationYaw, player.rotationPitch,
            player.getHealth(),
            player.getFoodStats().getFoodLevel(),
            player.getFoodStats().getSaturationLevel(),
            player.motionX, player.motionY, player.motionZ
        );
    }

    public static boolean rewind(EntityPlayerMP player, int seconds, boolean saveFuture) {
        Deque<PlayerTimeSnapshot> deque = HISTORY.get(player.getUniqueID());
        if (deque == null || deque.size() < 20) {
            return false;
        }

        if (saveFuture) {
            FUTURE_ANCHOR.put(player.getUniqueID(), capture(player));
        }

        int targetTicksBack = Math.min(seconds * 20, deque.size() - 1);
        PlayerTimeSnapshot[] arr = deque.toArray(new PlayerTimeSnapshot[0]);
        PlayerTimeSnapshot target = arr[arr.length - 1 - targetTicksBack];

        applySnapshot(player, target);
        return true;
    }

    public static boolean fastForward(EntityPlayerMP player) {
        PlayerTimeSnapshot future = FUTURE_ANCHOR.remove(player.getUniqueID());
        if (future != null) {
            applySnapshot(player, future);
            return true;
        }
        // Fallback: dash forward as a "time leap" along look vector
        double boost = 14.0;
        double dx = player.getLookVec().x * boost;
        double dy = Math.max(0.0, player.getLookVec().y * 6.0);
        double dz = player.getLookVec().z * boost;
        double nx = player.posX + dx;
        double ny = player.posY + dy;
        double nz = player.posZ + dz;
        player.connection.setPlayerLocation(nx, ny, nz, player.rotationYaw, player.rotationPitch);
        player.fallDistance = 0F;
        spawnTimeParticles(player);
        return true;
    }

    private static void applySnapshot(EntityPlayerMP player, PlayerTimeSnapshot s) {
        spawnTimeParticles(player);
        player.connection.setPlayerLocation(s.x, s.y, s.z, s.yaw, s.pitch);
        player.setHealth(Math.max(1.0F, Math.min(s.health, player.getMaxHealth())));
        player.getFoodStats().setFoodLevel(s.foodLevel);
        player.motionX = s.motionX;
        player.motionY = s.motionY;
        player.motionZ = s.motionZ;
        player.fallDistance = 0F;
        player.velocityChanged = true;
        spawnTimeParticles(player);
    }

    private static void spawnTimeParticles(EntityPlayerMP player) {
        if (player.world instanceof WorldServer) {
            WorldServer ws = (WorldServer) player.world;
            ws.spawnParticle(EnumParticleTypes.PORTAL, player.posX, player.posY + 1.0, player.posZ, 30, 0.5, 0.8, 0.5, 0.25);
            ws.spawnParticle(EnumParticleTypes.END_ROD, player.posX, player.posY + 1.0, player.posZ, 15, 0.4, 0.7, 0.4, 0.08);
        }
    }
}
