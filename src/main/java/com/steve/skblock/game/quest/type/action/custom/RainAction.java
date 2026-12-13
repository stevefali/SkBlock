package com.steve.skblock.game.quest.type.action.custom;

import com.steve.skblock.game.quest.QuestRewardAction;
import org.bukkit.World;
import org.bukkit.entity.Player;

public class RainAction implements QuestRewardAction {

    @Override
    public String getMessage() {
        return null;
    }

    @Override
    public void performAction(Player player) {
        World world = player.getWorld();
        world.setStorm(true);
        world.setThundering(false);
        world.setWeatherDuration(72000);
    }
}
