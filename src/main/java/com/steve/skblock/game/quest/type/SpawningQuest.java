package com.steve.skblock.game.quest.type;

import com.steve.skblock.game.quest.QuestRewardAction;
import org.bukkit.entity.EntityType;

import java.util.List;

public class SpawningQuest extends BaseMobListQuest {

    /**
     * For quests requiring players to trigger spawns from mining ores
     */
    public SpawningQuest(
            String id,
            String title,
            String description,
            List<EntityType> entityTypes,
            int targetAmount,
            int reward,
            QuestRewardAction questRewardAction,
            String nextQuestId) {
        super(id, title, description, entityTypes, targetAmount, reward, questRewardAction, nextQuestId);
    }
}
