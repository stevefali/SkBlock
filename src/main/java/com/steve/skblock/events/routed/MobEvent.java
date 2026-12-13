package com.steve.skblock.events.routed;


import com.steve.skblock.game.SessionRegistry;
import com.steve.skblock.game.SkyblockSession;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTameEvent;
import org.bukkit.event.entity.EntityTransformEvent;

public class MobEvent implements Listener {

    private final SessionRegistry sessionRegistry;


    public MobEvent(SessionRegistry sessionRegistry) {
        this.sessionRegistry = sessionRegistry;
    }

    @EventHandler(ignoreCancelled = true)
    public void onCreatureSpawn(CreatureSpawnEvent event) {

        SkyblockSession skyblockSession = sessionRegistry.getSession(event.getEntity().getWorld());
        if (skyblockSession != null) {
            skyblockSession.onCreatureSpawn(event);
            return;
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onCreatureDie(EntityDeathEvent event) {
        SkyblockSession skyblockSession = sessionRegistry.getSession(event.getEntity().getWorld());
        if (skyblockSession != null) {
            skyblockSession.onCreatureDie(event);
            return;
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onTameMob(EntityTameEvent event) {
        SkyblockSession skyblockSession = sessionRegistry.getSession(event.getEntity().getWorld());
        if (skyblockSession != null) {
            skyblockSession.onMobTamed(event);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onTransform(EntityTransformEvent event) {
        if (event.getTransformReason() != EntityTransformEvent.TransformReason.CURED
                && event.getTransformReason() != EntityTransformEvent.TransformReason.INFECTION
                && event.getTransformReason() != EntityTransformEvent.TransformReason.FROZEN) {
            return;
        }
        SkyblockSession skyblockSession = sessionRegistry.getSession(event.getEntity().getWorld());
        if (skyblockSession != null) {
            skyblockSession.onEntityTransform(event);
        }
    }

}
