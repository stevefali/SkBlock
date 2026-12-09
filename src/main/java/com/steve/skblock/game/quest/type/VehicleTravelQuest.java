package com.steve.skblock.game.quest.type;

import com.steve.skblock.game.quest.QuestRewardAction;
import org.bukkit.entity.EntityType;

public class VehicleTravelQuest extends BaseQuest {

    EntityType vehicle;

    public VehicleTravelQuest(
            String id,
            String title,
            String description,
            EntityType vehicle,
            int targetAmount,
            int reward,
            QuestRewardAction questRewardAction,
            String nextQuestId) {
        super(id, title, description, targetAmount, reward, questRewardAction, nextQuestId);

        this.vehicle = vehicle;
    }

    public EntityType getVehicle() {
        return this.vehicle;
    }
}
