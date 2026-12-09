package com.luishugomod01.client.parasito;

import com.luishugomod01.entity.ParasitoSculkEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ParasitoSculkMountTracker {

    private static final Map<Integer, Integer> HOST_TO_PARASITO = new ConcurrentHashMap<>();

    private ParasitoSculkMountTracker() {
    }

    public static void tick(Minecraft client) {
        if (client == null || client.level == null) {
            HOST_TO_PARASITO.clear();
            return;
        }
        Map<Integer, Integer> active = new HashMap<>();
        for (Entity e : client.level.entitiesForRendering()) {
            if (e instanceof ParasitoSculkEntity p && p.isAlive()
                    && p.getEstado() == ParasitoSculkEntity.ESTADO_MONTADO
                    && p.getHostEntityId() != -1) {
                active.put(p.getHostEntityId(), p.getId());
            }
        }
        HOST_TO_PARASITO.keySet().retainAll(active.keySet());
        HOST_TO_PARASITO.putAll(active);
    }

    public static boolean hasMountedParasito(int hostEntityId) {
        return HOST_TO_PARASITO.containsKey(hostEntityId);
    }

    public static void reset() {
        HOST_TO_PARASITO.clear();
    }
}
