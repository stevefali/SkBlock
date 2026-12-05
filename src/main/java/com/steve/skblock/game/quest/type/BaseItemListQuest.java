package com.steve.skblock.game.quest.type;

import com.steve.skblock.game.quest.QuestRewardAction;
import org.bukkit.Material;

import java.util.List;

public class BaseItemListQuest extends BaseQuest {

    List<Material> materials;

    public BaseItemListQuest(
            String id,
            String title,
            String description,
            List<Material> materials,
            int targetAmount,
            int reward,
            QuestRewardAction questRewardAction,
            String nextQuestId) {
        super(id, title, description, targetAmount, reward, questRewardAction, nextQuestId);

        this.materials = materials;
    }


    public List<Material> getMaterials() {
        return this.materials;
    }

}
