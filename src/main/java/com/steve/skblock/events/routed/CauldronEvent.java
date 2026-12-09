package com.steve.skblock.events.routed;

import com.steve.skblock.game.SessionRegistry;
import com.steve.skblock.game.SkyblockSession;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.CauldronLevelChangeEvent;

public class CauldronEvent implements Listener {

    private final SessionRegistry sessionRegistry;


    public CauldronEvent(SessionRegistry sessionRegistry) {
        this.sessionRegistry = sessionRegistry;
    }


    @EventHandler(ignoreCancelled = true)
    public void onCauldronFill(CauldronLevelChangeEvent event) {
        SkyblockSession skyblockSession = sessionRegistry.getSession(event.getNewState().getWorld());
        if (skyblockSession != null) {
            skyblockSession.onCauldronLevelChange(event);
        }
    }

}
