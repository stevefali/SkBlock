package com.steve.skblock.game.quest.type;

import com.steve.skblock.game.quest.QuestRewardAction;
import org.bukkit.entity.EntityType;

import java.util.List;

public class BaseMobListQuest extends BaseQuest {

    private final List<EntityType> entityTypes;

    public BaseMobListQuest(
            String id,
            String title,
            String description,
            List<EntityType> entityTypes,
            int targetAmount,
            int reward,
            QuestRewardAction questRewardAction,
            String nextQuestId) {

        super(id, title, description, targetAmount, reward, questRewardAction, nextQuestId);
        this.entityTypes = entityTypes;
    }

    public List<EntityType> getEntityTypes() {
        return this.entityTypes;
    }
}
