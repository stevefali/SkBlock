package com.steve.skblock.game.quest.type;

import com.steve.skblock.game.quest.QuestRewardAction;
import org.bukkit.entity.EntityType;

import java.util.List;

public class HuntingQuest extends BaseMobListQuest {

    public HuntingQuest(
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
