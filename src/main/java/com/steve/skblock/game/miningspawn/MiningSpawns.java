package com.steve.skblock.game.miningspawn;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;

import java.util.List;

public class MiningSpawns {
    public static final List<Material> MINING_SPAWN_BLOCKS = List.of(Material.GOLD_ORE);

    public static final List<EntityType> STANDARD_MOBS = List.of(
            EntityType.SKELETON,
            EntityType.ZOMBIE,
            EntityType.CREEPER,
            EntityType.SPIDER,
            EntityType.ENDERMAN,
            EntityType.WITCH,
            EntityType.ZOMBIE_VILLAGER,
            EntityType.SLIME,
            EntityType.SILVERFISH
    );

    public static final List<EntityType> NETHER_MOBS = List.of(
            EntityType.SKELETON,
            EntityType.ENDERMAN,
            EntityType.PIGLIN,
            EntityType.HOGLIN,
            EntityType.WITHER_SKELETON,
            EntityType.MAGMA_CUBE,
            EntityType.BLAZE
    );

}
