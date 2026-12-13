package com.steve.skblock.events.routed;

import com.steve.skblock.game.SessionRegistry;
import com.steve.skblock.game.SkyblockSession;
import net.minecraft.core.Vec3i;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockCookEvent;
import org.bukkit.event.block.BlockFormEvent;
import org.bukkit.event.block.CauldronLevelChangeEvent;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.entity.PiglinBarterEvent;
import org.bukkit.event.inventory.FurnaceSmeltEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.vehicle.VehicleMoveEvent;
import org.bukkit.event.world.StructureGrowEvent;
import org.bukkit.event.world.TimeSkipEvent;

public class MiscQuestEvents implements Listener {

    private final SessionRegistry sessionRegistry;

    public MiscQuestEvents(SessionRegistry sessionRegistry) {
        this.sessionRegistry = sessionRegistry;
    }


    @EventHandler(ignoreCancelled = true)
    public void onCauldronFill(CauldronLevelChangeEvent event) {
        SkyblockSession skyblockSession = sessionRegistry.getSession(event.getNewState().getWorld());
        if (skyblockSession != null) {
            skyblockSession.onCauldronLevelChange(event);
        }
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

    @EventHandler
    public void onPlayerSleep(TimeSkipEvent event) {
        if (event.getSkipReason() == TimeSkipEvent.SkipReason.NIGHT_SKIP) {
            SkyblockSession skyblockSession = sessionRegistry.getSession(event.getWorld());
            if (skyblockSession != null) {
                skyblockSession.onPlayerSleep(event);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onTreeGrow(StructureGrowEvent event) {
        SkyblockSession skyblockSession = sessionRegistry.getSession(event.getWorld());
        if (skyblockSession != null) {
            skyblockSession.onTreeGrow(event);
        }
    }

    @EventHandler
    public void onSmelt(FurnaceSmeltEvent event) {
        SkyblockSession skyblockSession = sessionRegistry.getSession(event.getBlock().getWorld());
        if (skyblockSession != null) {
            skyblockSession.onItemSmelt(event);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreedEntity(EntityBreedEvent event) {
        SkyblockSession skyblockSession = sessionRegistry.getSession(event.getEntity().getWorld());
        if (skyblockSession != null) {
            skyblockSession.onEntityBreed(event);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onFishing(PlayerFishEvent event) {
        SkyblockSession skyblockSession = sessionRegistry.getSession(event.getPlayer().getWorld());
        if (skyblockSession != null) {
            skyblockSession.onPlayerFish(event);
        }

    }


    @EventHandler(ignoreCancelled = true)
    public void onBlockForm(BlockFormEvent event) {
        if (event.getNewState().getType() != Material.COBBLESTONE) {
            return;
        }

        SkyblockSession skyblockSession = sessionRegistry.getSession(event.getBlock().getWorld());
        if (skyblockSession != null) {
            skyblockSession.onGenerateBlock(event);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPiglinBarter(PiglinBarterEvent event) {
        SkyblockSession skyblockSession = sessionRegistry.getSession(event.getEntity().getWorld());
        if (skyblockSession != null) {
            skyblockSession.onPiglinBarter(event);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockCook(BlockCookEvent event) {
        SkyblockSession skyblockSession = sessionRegistry.getSession(event.getBlock().getWorld());
        if (skyblockSession != null) {
            skyblockSession.onCampfireCook(event);
        }
    }


}
