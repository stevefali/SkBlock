package com.steve.skblock.game.quest.type;

import com.steve.skblock.game.quest.QuestRewardAction;
import org.bukkit.Material;

import java.util.List;

public class CampfireCookQuest extends BaseItemListQuest {

    public CampfireCookQuest(
            String id,
            String title,
            String description,
            List<Material> materials,
            int targetAmount,
            int reward,
            QuestRewardAction questRewardAction,
            String nextQuestId) {
        super(id, title, description, materials, targetAmount, reward, questRewardAction, nextQuestId);
    }
}
