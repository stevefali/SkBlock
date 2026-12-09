package com.steve.skblock.events.routed;

import com.steve.skblock.game.SessionRegistry;
import com.steve.skblock.game.SkyblockSession;
import net.minecraft.core.Vec3i;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.vehicle.VehicleMoveEvent;

public class PassengerEvent implements Listener {

    private final SessionRegistry sessionRegistry;

    public PassengerEvent(SessionRegistry sessionRegistry) {
        this.sessionRegistry = sessionRegistry;
    }


    @EventHandler(ignoreCancelled = true)
    public void onMinecartTravel(VehicleMoveEvent event) {
        if (event.getFrom().getBlockX() == event.getTo().getBlockX() && event.getFrom().getBlockZ() == event.getTo().getBlockZ()) {
            return;
        }

        for (Entity passenger : event.getVehicle().getPassengers()) {
            if (passenger instanceof Player player) {
                SkyblockSession skyblockSession = sessionRegistry.getSession(player.getWorld());
                if (skyblockSession != null) {
                    Vec3i toPosition = new Vec3i(event.getTo().getBlockX(), event.getTo().getBlockY(), event.getTo().getBlockZ());
                    skyblockSession.onVehicleChangeBlock(event.getVehicle(), toPosition);
                }
            }
        }
    }

}
