package com.steve.skblock.game.quest.type;

import com.steve.skblock.game.quest.QuestRewardAction;
import org.bukkit.entity.EntityType;

import java.util.List;

public class VehicleTravelQuest extends BaseQuest {

    List<EntityType> vehicles;

    public VehicleTravelQuest(
            String id,
            String title,
            String description,
            List<EntityType> vehicles,
            int targetAmount,
            int reward,
            QuestRewardAction questRewardAction,
            String nextQuestId) {
        super(id, title, description, targetAmount, reward, questRewardAction, nextQuestId);

        this.vehicles = vehicles;
    }

    public List<EntityType> getVehicles() {
        return this.vehicles;
    }
}
