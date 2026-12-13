package com.steve.skblock.game.quest.type;

import com.steve.skblock.game.quest.QuestRewardAction;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

public class TravelIglooQuest extends BaseQuest {

    public TravelIglooQuest(
            String id,
            String title,
            String description,
            int targetAmount,
            int reward,
            QuestRewardAction questRewardAction,
            String nextQuestId) {
        super(id, title, description, targetAmount, reward, questRewardAction, nextQuestId);
    }

    public BoundingBox getRegionBox() {
        return BoundingBox.of(new Vector(95, 59, -2), new Vector(99, 56, -5));
    }
}
