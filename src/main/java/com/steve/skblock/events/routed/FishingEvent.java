package com.steve.skblock.events.routed;

import com.steve.skblock.game.SessionRegistry;
import com.steve.skblock.game.SkyblockSession;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;

public class FishingEvent implements Listener {

    private final SessionRegistry sessionRegistry;

    public FishingEvent(SessionRegistry sessionRegistry) {
        this.sessionRegistry = sessionRegistry;
    }

    @EventHandler(ignoreCancelled = true)
    public void onFishing(PlayerFishEvent event) {
        SkyblockSession skyblockSession = sessionRegistry.getSession(event.getPlayer().getWorld());
        if (skyblockSession != null) {
            skyblockSession.onPlayerFish(event);
        }

    }

}
