package com.steve.skblock.game;

import com.steve.MegaNPCs.api.NpcInteractionEvent;
import com.steve.skblock.Skblock;
import com.steve.skblock.game.data.SkyblockDataStore;
import com.steve.skblock.game.generator.BlockGenerators;
import com.steve.skblock.game.generator.GeneratorType;
import com.steve.skblock.game.quest.SkyblockQuest;
import com.steve.skblock.game.quest.type.*;
import com.steve.skblock.sidebar.SkyblockSidebar;
import com.steve.skblock.util.NameFormatter;
import com.steve.skblock.util.TitlesUtils;
import net.minecraft.core.Vec3i;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.Levelled;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.*;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.FurnaceSmeltEvent;
import org.bukkit.event.inventory.SmithItemEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.world.StructureGrowEvent;
import org.bukkit.event.world.TimeSkipEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static com.steve.skblock.game.miningspawn.MiningSpawns.NETHER_MOBS;
import static com.steve.skblock.game.miningspawn.MiningSpawns.STANDARD_MOBS;
import static com.steve.skblock.worlds.SkyblockWorldFactory.WORLD_NAME_PREFIX;

public class SkyblockSession {

    private final UUID worldId;
    private final UUID worldOwnerPlayerId;
    private final SkyblockDataStore skyblockDataStore;

    private int skyblockScore;
    private boolean scoreDirty = false;

    private SkyblockProgress skyblockProgress;
    private boolean progressDirty = false;

    private BossBar bossBar;

    private static final Plugin plugin = JavaPlugin.getPlugin(Skblock.class);

    private static final String NETHER_KEY = "skyblock:sky_nether";

    private static final List<Material> miningSpawnBlocks = List.of(
            Material.GOLD_ORE,
            Material.DEEPSLATE_GOLD_ORE,
            Material.DEEPSLATE_DIAMOND_ORE,
            Material.NETHER_QUARTZ_ORE,
            Material.NETHER_GOLD_ORE,
            Material.ANCIENT_DEBRIS,
            Material.DIAMOND_ORE
    );

    private static final Set<Vec3i> vehicleQuestBlocks = new HashSet<>();


//    private final ShopMenu shopMenu;

//    private final EnumSet<GeneratorType> unlockedGenerators = EnumSet.of(GeneratorType.DEFAULT);


    public SkyblockSession(World world, SkyblockDataStore skyblockDataStore) {
        if (!world.getName().startsWith(WORLD_NAME_PREFIX)) {
            throw new IllegalArgumentException(
                    "Error: Skyblock world " + world.getName() + "'s name is invalid for Skyblock worlds"
            );
        }

        this.worldId = world.getUID();
        this.worldOwnerPlayerId = UUID.fromString(StringUtils.substringAfter(world.getName(), WORLD_NAME_PREFIX));
        this.skyblockDataStore = skyblockDataStore;

        this.skyblockScore = skyblockDataStore.loadSkyblockScore(worldOwnerPlayerId);
        this.skyblockProgress = skyblockDataStore.loadProgress(worldOwnerPlayerId);
        bossBar = Bukkit.createBossBar("", BarColor.BLUE, BarStyle.SOLID);
        updateBossBar();
        showBossBar(getPlayer());

//        shopMenu = new ShopMenu(9 * 3, this);
    }

    public void saveAll() {
        skyblockDataStore.saveSkyblockScore(worldOwnerPlayerId, skyblockScore);
        skyblockDataStore.saveProgress(worldOwnerPlayerId, skyblockProgress);
        scoreDirty = false;
        progressDirty = false;
    }

    public void saveDirty() {
        if (scoreDirty) {
            skyblockDataStore.saveSkyblockScore(worldOwnerPlayerId, skyblockScore);
            scoreDirty = false;
        }
        if (progressDirty) {
            skyblockDataStore.saveProgress(worldOwnerPlayerId, skyblockProgress);
            progressDirty = true;
        }
    }

    public void addScore(int amount) {
        this.skyblockScore += amount;
        this.scoreDirty = true;
        SkyblockSidebar.setSkyblockScoreLine(worldOwnerPlayerId, this.skyblockScore);
    }

    public void advanceQuest(int amount) {
        if (getCurrentQuest() instanceof QuestlineCompletedQuest) {
            return;
        }
        skyblockProgress.setCurrentQuestProgress(skyblockProgress.getCurrentQuestProgress() + amount);
        Player player = getPlayer();
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 1.5f, 2.5f);

        SkyblockQuest currentQuest = getCurrentQuest();
        if (skyblockProgress.getCurrentQuestProgress() >= currentQuest.getTargetAmount()) {
            completeQuest(skyblockProgress, currentQuest);
        }
        SkyblockSidebar.updateQuestSidebarLines(worldOwnerPlayerId, this);
        progressDirty = true;
        updateBossBar();
    }

    public void onBlockBreak(BlockBreakEvent event) {
//        Player player = event.getPlayer();

//        if (getCurrentQuest() instanceof HarvestQuest harvestQuest && event.getBlock().getType() == harvestQuest.getMaterial()) {
//            advanceQuest(1);
//        }
        Material type = event.getBlock().getType();

        if (miningSpawnBlocks.contains(type)) {
            rollMiningSpawn(type, event.getBlock().getLocation());
        }

        //      TODO: Remove this!!
        if (event.getBlock().getType() == Material.ORANGE_WOOL) {
//            addScore(1);
            advanceQuest(1);
        }

//        plugin.getLogger().info("Block Break Event: " + event.getBlock().getType().name());
//
//        plugin.getLogger().info("*******************");
//        if (event.getBlock().getType() == Material.CACTUS) {
//            plugin.getLogger().info("cactus dropped");
//        }
    }

    public void onBlockDropItem(BlockDropItemEvent event) {
        if (getCurrentQuest() instanceof HarvestQuest harvestQuest) {
            List<Material> droppedMaterials = event.getItems().stream().map(item -> item.getItemStack().getType()).toList();
            if (droppedMaterials.contains(harvestQuest.getMaterial())) {
                int questItemCount = 0;
                for (Item drop : event.getItems()) {
                    if (drop.getItemStack().getType() == harvestQuest.getMaterial()) {
                        questItemCount += drop.getItemStack().getAmount();
                    }
                }
                questItemCount += dependentCount(event.getBlock(), event.getBlockState().getType());
                advanceQuest(questItemCount);
            }
        }
    }

    public void onTreeGrow(StructureGrowEvent event) {
        if (getCurrentQuest() instanceof GrowTreeQuest growTreeQuest) {
            if (growTreeQuest.getTreeTypes().contains(event.getSpecies())) {
                advanceQuest(1);
            }
        }
    }

    public void onGenerateBlock(BlockFormEvent event) {
//        String biomeName = event.getBlock().getBiome().toString().split(":")[1];
        NamespacedKey biomeKey = event.getBlock().getBiome().getKey();
        GeneratorType generatorType = BlockGenerators.GENERATOR_BIOMES.getOrDefault(biomeKey, GeneratorType.DEFAULT);
        if (!skyblockProgress.isGeneratorUnlocked(generatorType)) {
            generatorType = GeneratorType.DEFAULT;
        }

        Material generatedBlock = BlockGenerators.GENERATORS.get(generatorType).getRandomEntry();
        event.getNewState().setType(generatedBlock);

    }

    public void onMiningSpawn(EntityType entityType, int amount) {
        if (getCurrentQuest() instanceof MiningSpawnQuest miningSpawnQuest && miningSpawnQuest.getEntityTypes().contains(entityType)) {
            advanceQuest(amount);
        }
    }

    public void onNpcInteract(NpcInteractionEvent event) {
        if (getCurrentQuest() instanceof TalkToRandyQuest) {
            event.setCancelled(true);
            advanceQuest(1);
        }
    }

    public void onItemCrafted(ItemStack craftedItemStack) {
        if (getCurrentQuest() instanceof CraftingQuest craftingQuest && craftedItemStack.getType() == craftingQuest.getMaterial()) {
            advanceQuest(craftedItemStack.getAmount());
        }
    }

    public void onBlockPlaced(BlockPlaceEvent event) {
        if (getCurrentQuest() instanceof PlacingQuest placingQuest && event.getBlockPlaced().getType() == placingQuest.getMaterial()) {
            advanceQuest(1);
        }
    }

    public void onCreatureSpawn(CreatureSpawnEvent event) {
        if (event.getEntity() instanceof PiglinAbstract piglinAbstract
                && piglinAbstract.getLocation().getBlock().getBiome().getKey().toString().equals(NETHER_KEY)) {
            piglinAbstract.setImmuneToZombification(true);
        } else if (event.getEntity() instanceof Hoglin hoglin
                && hoglin.getLocation().getBlock().getBiome().getKey().toString().equals(NETHER_KEY)) {
            hoglin.setImmuneToZombification(true);
        }
        if (getCurrentQuest() instanceof SpawningQuest spawningQuest && spawningQuest.getEntityTypes().contains(event.getEntityType())) {
            advanceQuest(1);
        }
    }

    public void onItemSmelt(FurnaceSmeltEvent event) {
        if (getCurrentQuest() instanceof SmeltingQuest smeltingQuest && event.getResult().getType() == smeltingQuest.getMaterial()) {
            advanceQuest(event.getResult().getAmount());
        }
        if (getCurrentQuest() instanceof SmeltAnyQuest smeltAnyQuest && smeltAnyQuest.getMaterials().contains(event.getResult().getType())) {
            advanceQuest(event.getResult().getAmount());
        }
    }

    public void onEntityBreed(EntityBreedEvent event) {
        if (getCurrentQuest() instanceof BreedingQuest breedingQuest && event.getEntity().getType() == breedingQuest.getEntityType()) {
            advanceQuest(1);
        }
    }

    public void onPlayerSleep(TimeSkipEvent event) {
        if (getCurrentQuest() instanceof SleepQuest sleepQuest) {
            if (event.getSkipAmount() >= 1200) {
                advanceQuest(1);
            }
        }
    }

    public void onCropGrow(BlockGrowEvent event) {
        if (getCurrentQuest() instanceof GrowCropQuest growCropQuest && event.getNewState().getType() == growCropQuest.getMaterial()) {
            advanceQuest(1);
        }
    }

    public void onCreatureDie(EntityDeathEvent event) {
        if (getCurrentQuest() instanceof HuntingQuest huntingQuest && huntingQuest.getEntityTypes().contains(event.getEntity().getType())) {
            Player killer = event.getEntity().getKiller();
            if (killer != null) {
                advanceQuest(1);
            }
        }

        if (getCurrentQuest() instanceof MobDropsQuest mobDropsQuest) {
            for (ItemStack drop : event.getDrops()) {
                if (mobDropsQuest.getMaterials().contains(drop.getType())) {
                    advanceQuest(drop.getAmount());
                }
            }
        }
    }

    public void onMobTamed(EntityTameEvent event) {
        if (getCurrentQuest() instanceof TamingQuest tamingQuest && event.getEntity().getType() == tamingQuest.getEntityType()) {
            advanceQuest(1);
        }
    }

    public void onPlayerFish(PlayerFishEvent event) {
        if (getCurrentQuest() instanceof FishingQuest fishingQuest) {
            if (event.getState() == PlayerFishEvent.State.CAUGHT_FISH && event.getCaught() != null) {
                Item caughtItem = (Item) event.getCaught();
                if (fishingQuest.getMaterials().contains(caughtItem.getItemStack().getType())) {
                    advanceQuest(1);
                }
            }
        }
    }

    public void onVehicleChangeBlock(Vehicle vehicle, Vec3i position) {
        if (getCurrentQuest() instanceof VehicleTravelQuest vehicleTravelQuest && vehicleTravelQuest.getVehicles().contains(vehicle.getType())) {
            if (vehicleQuestBlocks.contains(position)) {
                return;
            }
            vehicleQuestBlocks.add(position);
            advanceQuest(1);
        }
    }

    public void onCauldronLevelChange(CauldronLevelChangeEvent event) {
        if (getCurrentQuest() instanceof CauldronFillQuest cauldronFillQuest) {
            if (event.getReason() != CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL) {
                return;
            }
            BlockState blockState = event.getNewState();
            if (blockState.getBlockData() instanceof Levelled levelled && levelled.getLevel() < levelled.getMaximumLevel()) {
                return;
            }
            if (blockState.getType() == cauldronFillQuest.getMaterial()) {
                advanceQuest(1);
            }
        }
    }

    public void onPiglinBarter(PiglinBarterEvent event) {
        if (getCurrentQuest() instanceof PiglinBarterAnyQuest) {
            advanceQuest(1);
        }
    }

    public void onItemSmithed(SmithItemEvent event) {
        if (getCurrentQuest() instanceof SmithingQuest smithingQuest && event.getCurrentItem().getType() == smithingQuest.getMaterial()) {
            advanceQuest(event.getCurrentItem().getAmount());
        }
    }

    public void onEntityTransform(EntityTransformEvent event) {
        if (getCurrentQuest() instanceof CureQuest && event.getTransformReason() == EntityTransformEvent.TransformReason.CURED) {
            advanceQuest(1);
        }
        if (getCurrentQuest() instanceof ZombifyVillagerQuest && event.getTransformReason() == EntityTransformEvent.TransformReason.INFECTION) {
            advanceQuest(1);
        }
        if (getCurrentQuest() instanceof CreateStrayQuest && event.getTransformReason() == EntityTransformEvent.TransformReason.FROZEN) {
            advanceQuest(1);
        }
//        plugin.getLogger().info("Entity Transformed: " + event.getTransformedEntity().getType().name() + ", " + event.getTransformReason().name());
    }

    public void onCampfireCook(BlockCookEvent event) {
        if (getCurrentQuest() instanceof CampfireCookQuest campfireCookQuest && campfireCookQuest.getMaterials().contains(event.getResult().getType())) {
            Material blockType = event.getBlock().getType();
            if (blockType == Material.CAMPFIRE || blockType == Material.SOUL_CAMPFIRE) {
                advanceQuest(event.getResult().getAmount());
            }
        }
    }

    public void onPlayerFallInVoid(EntityDamageEvent event) {
        event.setCancelled(true);
        Location respawn = getPlayer().getRespawnLocation();
        if (respawn == null) {
            respawn = new Location(getWorld(), 0, 65, 0);
        }
        getPlayer().teleport(respawn);
        getPlayer().setFallDistance(0);
        if (skyblockScore > 0) {
            addScore(-2);
        }
    }


    private int dependentCount(Block brokenBlock, Material material) {
        if (!isDependentColumn(material)) {
            return 0;
        }

        int dependents = 0;
        Block oneAbove = brokenBlock.getRelative(BlockFace.UP);
        while (oneAbove.getType() == material) {
            dependents++;
            oneAbove = oneAbove.getRelative(BlockFace.UP);
        }
        return dependents;
    }

    private boolean isDependentColumn(Material material) {
        return material == Material.CACTUS
                || material == Material.SUGAR_CANE
                || material == Material.BAMBOO;
    }

    public World getWorld() {
        World world = Bukkit.getWorld(worldId);
        if (world == null) {
            throw new NullPointerException("World with id " + worldId + " is null!");
        }
        return world;
    }

    public int getSkyblockScore() {
        return this.skyblockScore;
    }

    public SkyblockProgress getSkyblockProgress() {
        return this.skyblockProgress;
    }

    private void completeQuest(SkyblockProgress currentProgress, SkyblockQuest currentQuest) {
        Player player = Bukkit.getPlayer(worldOwnerPlayerId);
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
        TitlesUtils.sendSubtitle(player, "§6Completed: " + currentQuest.getDescription(), 7, 60, 7);
        addScore(currentQuest.getReward());
        if (currentQuest.getRewardAction() != null) {
            currentQuest.performRewardAction(player);
            if (currentQuest.getRewardMessage() != null) {
                player.sendMessage(currentQuest.getRewardMessage());
            }
        }
        if (currentQuest instanceof VehicleTravelQuest) {
            vehicleQuestBlocks.clear();
        }

        Bukkit.getScheduler().runTaskLater(
                plugin, () -> {
                    skyblockProgress.onQuestComplete(currentQuest.getNextQuestId());
                    SkyblockSidebar.updateQuestSidebarLines(worldOwnerPlayerId, this);
                    updateBossBar();
                }, 20L
        );
    }

    public void showBossBar(Player player) {
        bossBar.addPlayer(player);
    }

    public void updateBossBar() {
        SkyblockQuest currentQuest = getCurrentQuest();
        if (currentQuest == null) {
            return;
        }
        String progress = (currentQuest instanceof QuestlineCompletedQuest)
                ? ""
                : " §l(" + skyblockProgress.getCurrentQuestProgress() + "/" + currentQuest.getTargetAmount() + ")";
//        String progress = " §l(" + skyblockProgress.getCurrentQuestProgress() + "/" + currentQuest.getTargetAmount() + ")";
        bossBar.setTitle("§3§l" + currentQuest.getDescription() + progress);

        double bossbarProgress = (double) skyblockProgress.getCurrentQuestProgress() / currentQuest.getTargetAmount();
        if (bossbarProgress > 1.0 || getCurrentQuest() instanceof QuestlineCompletedQuest) {
            bossbarProgress = 1.0;
        }
        bossBar.setProgress(bossbarProgress);
    }

    public void hideBossBar() {
        bossBar.removePlayer(getPlayer());
    }

    public SkyblockQuest getCurrentQuest() {
        return Skblock.getQuestRegistry().getQuest(skyblockProgress.getCurrentQuestId());
    }

    private Player getPlayer() {
        return Bukkit.getPlayer(worldOwnerPlayerId);
    }

    /**
     * THIS SHOULD ONLY BE USED FOR FORCE-SETTING THE SCORE!
     */
    public void forceSetScore(int score) {
        this.skyblockScore = score;
        saveAll();
    }

    public void unlockGenerator(GeneratorType generatorType) {
        this.skyblockProgress.unlockGenerator(generatorType);
        saveAll();
        getPlayer().sendMessage("§aNew generator type unlocked: " + NameFormatter.format(generatorType.name()));
        getPlayer().sendMessage("§aYou have unlocked new items in the Skyblock Shop!");
    }

    public void onUnload() {
        bossBar.removeAll();
        bossBar = null;
    }

    public void rollMiningSpawn(Material generatedBlock, Location blockLocation) {
        int rand = ThreadLocalRandom.current().nextInt(3);
        if (rand == 0) {
            List<EntityType> mobList;
            int amount = 0;

            switch (generatedBlock) {
                case GOLD_ORE: {
                    mobList = STANDARD_MOBS;
                    amount = 1;
                    break;
                }
                case DEEPSLATE_GOLD_ORE: {
                    mobList = STANDARD_MOBS;
                    amount = getRand(2);
                    break;
                }
                case DEEPSLATE_DIAMOND_ORE: {
                    mobList = STANDARD_MOBS;
                    amount = getRand(3);
                    break;
                }
                case NETHER_QUARTZ_ORE, NETHER_GOLD_ORE: {
                    mobList = NETHER_MOBS;
                    amount = getRand(3);
                    break;
                }
                case ANCIENT_DEBRIS: {
                    mobList = NETHER_MOBS;
                    amount = getRand(4);
                    break;
                }
                case DIAMOND_ORE: {
                    mobList = STANDARD_MOBS;
                    amount = getRand(4);
                    break;
                }
                default: {
                    return;
                }
            }

            World world = blockLocation.getWorld();
            EntityType entityType = mobList.get(ThreadLocalRandom.current().nextInt(mobList.size()));
            for (int x = 0; x < amount; x++) {
                world.spawnEntity(blockLocation.add(new Vector(0, 1, 0)), entityType);
            }
            onMiningSpawn(entityType, amount);
        }

    }

    private int getRand(int max) {
        return ThreadLocalRandom.current().nextInt(max) + 1;
    }

}
