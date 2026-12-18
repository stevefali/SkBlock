package com.steve.skblock.menu.shop;

import com.steve.skblock.game.SkyblockSession;
import com.steve.skblock.game.generator.GeneratorType;
import com.steve.skblock.menu.InventoryMenu;
import com.steve.skblock.menu.MenuItem;
import com.steve.skblock.util.NameFormatter;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Map;

public class ShopMenu extends InventoryMenu {

    private final SkyblockSession skyblockSession;

    private static final List<ShopItem> ITEMS = List.of(
            new ShopItem(1, new ItemStack(Material.WHEAT_SEEDS, 1), new ItemStack(Material.OAK_LOG, 16), GeneratorType.DEFAULT),
            new ShopItem(2, new ItemStack(Material.WATER_BUCKET, 1), new ItemStack(Material.BREAD, 16), GeneratorType.DEFAULT),
            new ShopItem(3, new ItemStack(Material.APPLE, 1), new ItemStack(Material.OAK_LOG, 32), GeneratorType.DEFAULT),
            new ShopItem(4, new ItemStack(Material.POTATO, 1), new ItemStack(Material.SPRUCE_LOG, 32), GeneratorType.DEFAULT),
            new ShopItem(5, new ItemStack(Material.BROWN_MUSHROOM, 1), new ItemStack(Material.SPRUCE_LOG, 64), GeneratorType.DEFAULT),
            new ShopItem(6, new ItemStack(Material.LAVA_BUCKET, 1), new ItemStack(Material.APPLE, 32), GeneratorType.DEFAULT),
            new ShopItem(7, new ItemStack(Material.SPRUCE_SAPLING, 1), new ItemStack(Material.OAK_LOG, 64), GeneratorType.DEFAULT),

            new ShopItem(8, new ItemStack(Material.CARROT, 1), new ItemStack(Material.CACTUS, 32), GeneratorType.SAND),
            new ShopItem(10, new ItemStack(Material.RABBIT_SPAWN_EGG, 1), new ItemStack(Material.IRON_INGOT, 64), GeneratorType.SAND),
            new ShopItem(11, new ItemStack(Material.SUGAR_CANE, 1), new ItemStack(Material.SAND, 64), GeneratorType.SAND),
            new ShopItem(12, new ItemStack(Material.CACTUS, 1), new ItemStack(Material.BREAD, 32), GeneratorType.SAND),

            new ShopItem(13, new ItemStack(Material.WHITE_WOOL, 1), new ItemStack(Material.JUNGLE_LOG, 64), GeneratorType.GRASS_BLOCK),
            new ShopItem(14, new ItemStack(Material.PUMPKIN_SEEDS, 1), new ItemStack(Material.IRON_INGOT, 32), GeneratorType.GRASS_BLOCK),
            new ShopItem(15, new ItemStack(Material.CHICKEN_SPAWN_EGG, 1), new ItemStack(Material.IRON_INGOT, 64), GeneratorType.GRASS_BLOCK),
            new ShopItem(16, new ItemStack(Material.MELON_SEEDS, 1), new ItemStack(Material.IRON_INGOT, 32), GeneratorType.GRASS_BLOCK),
            new ShopItem(17, new ItemStack(Material.GRAVEL, 1), new ItemStack(Material.COBBLESTONE, 32), GeneratorType.GRASS_BLOCK),
            new ShopItem(19, new ItemStack(Material.JUNGLE_SAPLING, 1), new ItemStack(Material.SPRUCE_LOG, 64), GeneratorType.GRASS_BLOCK),
            new ShopItem(20, new ItemStack(Material.SHEEP_SPAWN_EGG, 1), new ItemStack(Material.IRON_INGOT, 64), GeneratorType.GRASS_BLOCK),
            new ShopItem(21, new ItemStack(Material.OCELOT_SPAWN_EGG, 1), new ItemStack(Material.IRON_INGOT, 64), GeneratorType.GRASS_BLOCK),

            new ShopItem(22, new ItemStack(Material.DARK_OAK_SAPLING, 1), new ItemStack(Material.JUNGLE_LOG, 64), GeneratorType.TERRACOTTA),
            new ShopItem(23, new ItemStack(Material.SPIDER_SPAWN_EGG, 1), new ItemStack(Material.IRON_INGOT, 64), GeneratorType.TERRACOTTA),
            new ShopItem(24, new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 1), new ItemStack(Material.GOLD_BLOCK, 16), GeneratorType.TERRACOTTA),
            new ShopItem(25, new ItemStack(Material.COBWEB, 4), new ItemStack(Material.DARK_OAK_LOG, 12), GeneratorType.TERRACOTTA),

            new ShopItem(26, new ItemStack(Material.ACACIA_SAPLING, 1), new ItemStack(Material.DARK_OAK_LOG, 64), GeneratorType.DEEPSLATE),
            new ShopItem(28, new ItemStack(Material.COW_SPAWN_EGG, 1), new ItemStack(Material.IRON_INGOT, 64), GeneratorType.DEEPSLATE),
            new ShopItem(29, new ItemStack(Material.LLAMA_SPAWN_EGG, 1), new ItemStack(Material.IRON_INGOT, 64), GeneratorType.DEEPSLATE),
            new ShopItem(30, new ItemStack(Material.ARMADILLO_SPAWN_EGG, 1), new ItemStack(Material.IRON_INGOT, 64), GeneratorType.DEEPSLATE),
            new ShopItem(31, new ItemStack(Material.SADDLE, 1), new ItemStack(Material.GOLD_INGOT, 64), GeneratorType.DEEPSLATE),
            new ShopItem(32, new ItemStack(Material.POINTED_DRIPSTONE, 1), new ItemStack(Material.ACACIA_LOG, 64), GeneratorType.DEEPSLATE),

            new ShopItem(33, new ItemStack(Material.WARPED_FUNGUS, 1), new ItemStack(Material.ACACIA_LOG, 64), GeneratorType.NETHERRACK),
            new ShopItem(34, new ItemStack(Material.CRIMSON_FUNGUS, 1), new ItemStack(Material.ACACIA_LOG, 64), GeneratorType.NETHERRACK),
            new ShopItem(35, new ItemStack(Material.NETHER_WART, 1), new ItemStack(Material.GOLD_INGOT, 16), GeneratorType.NETHERRACK),
            new ShopItem(37, new ItemStack(Material.BLAZE_SPAWN_EGG, 1), new ItemStack(Material.IRON_INGOT, 64), GeneratorType.NETHERRACK),
            new ShopItem(38, new ItemStack(Material.STRIDER_SPAWN_EGG, 1), new ItemStack(Material.IRON_INGOT, 64), GeneratorType.NETHERRACK),
            new ShopItem(39, new ItemStack(Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE, 1), new ItemStack(Material.DIAMOND_BLOCK, 1), GeneratorType.NETHERRACK),
            new ShopItem(40, new ItemStack(Material.WARPED_NYLIUM, 1), new ItemStack(Material.GOLD_INGOT, 1), GeneratorType.NETHERRACK),
            new ShopItem(41, new ItemStack(Material.CRIMSON_NYLIUM, 1), new ItemStack(Material.GOLD_INGOT, 1), GeneratorType.NETHERRACK),
            new ShopItem(42, new ItemStack(Material.GHAST_SPAWN_EGG, 1), new ItemStack(Material.IRON_INGOT, 32), GeneratorType.NETHERRACK),

            new ShopItem(43, new ItemStack(Material.SNOWBALL, 10), new ItemStack(Material.COPPER_INGOT, 1), GeneratorType.NETHERRACK),
            new ShopItem(44, new ItemStack(Material.ICE, 4), new ItemStack(Material.SNOW_BLOCK, 4), GeneratorType.NETHERRACK),
            new ShopItem(46, new ItemStack(Material.BLUE_ICE, 2), new ItemStack(Material.IRON_INGOT, 1), GeneratorType.NETHERRACK),
            new ShopItem(47, new ItemStack(Material.STRAY_SPAWN_EGG, 1), new ItemStack(Material.IRON_INGOT, 64), GeneratorType.NETHERRACK),
            new ShopItem(48, new ItemStack(Material.SOUL_SOIL, 1),  new ItemStack(Material.SOUL_SAND, 4), GeneratorType.NETHERRACK),

            new ShopItem(49, new ItemStack(Material.CHORUS_FLOWER, 1), new ItemStack(Material.ACACIA_LOG, 64), GeneratorType.END_STONE),
            new ShopItem(50, new ItemStack(Material.ENDERMAN_SPAWN_EGG, 1), new ItemStack(Material.IRON_INGOT, 64), GeneratorType.END_STONE),
            new ShopItem(51, new ItemStack(Material.GHAST_TEAR, 1), new ItemStack(Material.GOLD_BLOCK, 16), GeneratorType.END_STONE)


    );

    private final MenuItem backButton = new MenuItem(
            45,
            Material.BARRIER,
            "Exit",
            List.of(),
            event -> {
                Player player = (Player) event.getWhoClicked();
                player.closeInventory();
            }
    );

    public ShopMenu(int size, SkyblockSession skyblockSession, Player player) {
        super(size, "§lSkyblock Shop");

        this.skyblockSession = skyblockSession;
        addNormalItem(backButton);
        populate(player);
    }

    public void populate(Player player) {
        for (ShopItem shopItem : ITEMS) {
            this.putItem(shopItem.rawSlot(), getIconItem(player, shopItem), event -> onItemClick(event, shopItem));
        }
    }


    private ItemStack getIconItem(Player player, ShopItem shopItem) {

        boolean canPlayerAfford = canPlayerPayPrice(player, shopItem.price());

        ItemStack iconItem = new ItemStack(shopItem.item().getType(), shopItem.item().getAmount());

        ItemMeta itemMeta = getMeta(iconItem);

        String affordFormat = canPlayerAfford ? "§a" : "§7";
        String itemName = NameFormatter.format(iconItem.getType().name());
        String priceName = NameFormatter.format(shopItem.price().getType().name());
        if (!isUnlocked(shopItem)) {
            itemMeta.setDisplayName("§c§m" + iconItem.getAmount() + " " + itemName + "§r§c (Locked)");
            itemMeta.setLore(List.of(
                    "Price: " + affordFormat + shopItem.price().getAmount() + " " + priceName,
                    "§cThis item is locked.",
                    "Complete quests to unlock"
            ));
        } else {
            itemMeta.setDisplayName(affordFormat + iconItem.getAmount() + " " + itemName);
            itemMeta.setLore(List.of(
                    "Price: " + affordFormat + shopItem.price().getAmount() + " " + priceName,
                    canPlayerAfford ? "Click to purchase" : "You can't afford this item"
            ));
        }
        iconItem.setItemMeta(itemMeta);

        return iconItem;
    }

    public void onItemClick(InventoryClickEvent event, ShopItem shopItem) {
        event.setCancelled(true);
        Player player = (Player) event.getWhoClicked();

        if (!isUnlocked(shopItem)) {
            player.playSound(player, Sound.BLOCK_NOTE_BLOCK_DIDGERIDOO, 1.0f, 1.0f);
            player.sendMessage("This item is locked. Complete more quests to unlock it");
            return;
        }

        if (!canPlayerPayPrice(player, shopItem.price())) {
            player.playSound(player, Sound.BLOCK_NOTE_BLOCK_DIDGERIDOO, 1.0f, 1.0f);
            player.sendMessage("You can't afford this item. (Price: " + shopItem.price().getAmount() + " "
                    + NameFormatter.format(shopItem.price().getType().name()) + ")");
            return;
        }

        payItemPrice(player, shopItem.price());

        Map<Integer, ItemStack> overflow = player.getInventory().addItem(new ItemStack(shopItem.item().getType(), shopItem.item().getAmount()));
        for (ItemStack overflowStack : overflow.values()) {
            player.getWorld().dropItem(player.getLocation(), overflowStack);
        }

        player.playSound(player, Sound.BLOCK_NOTE_BLOCK_CHIME, 1.5f, 2.0f);
        player.sendMessage("§aYou purchased " + shopItem.item().getAmount() + " " + NameFormatter.format(shopItem.item().getType().name())
                + " for " + shopItem.price().getAmount() + " " + NameFormatter.format(shopItem.price().getType().name()));

        populate(player);
    }

    private boolean isUnlocked(ShopItem shopItem) {
        return skyblockSession.getSkyblockProgress().isGeneratorUnlocked(shopItem.unlockLevel());
    }


    private static ItemMeta getMeta(ItemStack itemStack) {
        return itemStack.hasItemMeta()
                ? itemStack.getItemMeta()
                : Bukkit.getItemFactory().getItemMeta(itemStack.getType());
    }

    private void addNormalItem(MenuItem menuItem) {
        ItemStack itemStack = new ItemStack(menuItem.material());
        ItemMeta itemMeta = getMeta(itemStack);
        itemMeta.setDisplayName(menuItem.displayName());
        itemMeta.setLore(menuItem.lore());
        itemStack.setItemMeta(itemMeta);
        this.putItem(menuItem.rawSlot(), itemStack, menuItem.interaction());
    }


    public static boolean canPlayerPayPrice(Player player, ItemStack price) {
        Map<Integer, ? extends ItemStack> matchedStacks = player.getInventory().all(price.getType());
        if (matchedStacks.isEmpty()) {
            return false;
        }

        int totalPossessed = 0;
        for (ItemStack stack : matchedStacks.values()) {
            totalPossessed += stack.getAmount();
        }
        return totalPossessed >= price.getAmount();
    }

    public static boolean payItemPrice(Player player, ItemStack price) {
        if (!canPlayerPayPrice(player, price)) {
            return false;
        }

        Map<Integer, ? extends ItemStack> matchedStacks = player.getInventory().all(price.getType());
        int priceRemaining = price.getAmount();
        for (Map.Entry<Integer, ? extends ItemStack> entry : matchedStacks.entrySet()) {
            if (priceRemaining <= 0) {
                return true;
            }
            ItemStack stack = (ItemStack) entry.getValue();
            if (stack.getAmount() <= priceRemaining) {
                player.getInventory().setItem(entry.getKey(), new ItemStack(Material.AIR));
                priceRemaining -= stack.getAmount();
            } else {
                player.getInventory().setItem(entry.getKey(), new ItemStack(price.getType(), stack.getAmount() - priceRemaining));
                priceRemaining = 0;
            }
        }
        return priceRemaining <= 0;
    }


}
