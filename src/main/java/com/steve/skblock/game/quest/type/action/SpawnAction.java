package com.steve.skblock.game.quest.type.action;

import com.steve.skblock.game.quest.QuestRewardAction;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class SpawnAction implements QuestRewardAction {

    private final String message;
    private final EntityType entityType;
    private final int quantity;

    public SpawnAction(String message, EntityType entityType, int quantity) {
        this.message = message;
        this.entityType = entityType;
        this.quantity = quantity;
    }

    @Override
    public String getMessage() {
        return this.message;
    }

    @Override
    public void performAction(Player player) {
        Vector playerDirection = player.getFacing().getDirection();
        Location entityLocation = player.getLocation().add(playerDirection).add(new Vector(0, 1, 0));
        for (int i = 0; i < quantity; i++) {
            player.getWorld().spawnEntity(entityLocation, entityType);
        }
    }
}
