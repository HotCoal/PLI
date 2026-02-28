package com.example.integrated.menus;

import com.example.integrated.IntegratedPlugin;
import com.example.integrated.data.PlayerData;
import com.example.integrated.utils.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.Arrays;
import java.util.List;

public class MiningCollectionMenu {

    private final IntegratedPlugin plugin;
    private final Player player;
    private final PlayerData playerData;

    private static final List<Material> MINING_ITEMS = Arrays.asList(
            Material.COAL, Material.CHARCOAL, Material.RAW_IRON, Material.IRON_INGOT,
            Material.RAW_COPPER, Material.COPPER_INGOT, Material.RAW_GOLD, Material.GOLD_INGOT,
            Material.DIAMOND, Material.EMERALD, Material.LAPIS_LAZULI, Material.REDSTONE,
            Material.QUARTZ, Material.AMETHYST_SHARD, Material.NETHERITE_SCRAP, Material.NETHERITE_INGOT,
            Material.COAL_ORE, Material.IRON_ORE, Material.COPPER_ORE, Material.GOLD_ORE,
            Material.DIAMOND_ORE, Material.EMERALD_ORE, Material.ANCIENT_DEBRIS
    );

    public MiningCollectionMenu(IntegratedPlugin plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
        this.playerData = plugin.getDatabaseManager().getPlayerData(player);
    }

    public void open() {
        Inventory menu = Bukkit.createInventory(null, 54, "§7§l⛏ Коллекция Майнинг");

        fillBorder(menu);
        menu.setItem(4, createInfoItem());
        placeCollectionItems(menu);
        menu.setItem(49, createBackButton());

        player.openInventory(menu);
    }

    private void fillBorder(Inventory menu) {
        ItemStack border = ItemBuilder.of(Material.GRAY_STAINED_GLASS_PANE)
                .name("§8").build();

        for (int i = 0; i < 9; i++) {
            menu.setItem(i, border);
            menu.setItem(45 + i, border);
        }
        for (int i = 1; i <= 4; i++) {
            menu.setItem(i * 9, border);
            menu.setItem(i * 9 + 8, border);
        }
    }

    private ItemStack createInfoItem() {
        int totalItems = playerData.getTotalCollectionAmount("mining");
        int uniqueItems = getUniqueItemsCount();

        return ItemBuilder.of(Material.DIAMOND_PICKAXE)
                .name("§7§l⛏ Коллекция Майнинг")
                .lore(
                        "§7Добывайте руды и минералы!",
                        "",
                        "§7Собрано уникальных: §e" + uniqueItems + " §7/ " + MINING_ITEMS.size(),
                        "§7Всего добыто: §e" + formatNumber(totalItems) + " §7шт.",
                        "",
                        "§e⚡ Добывайте руды чтобы заполнить коллекцию!"
                )
                .build();
    }

    private void placeCollectionItems(Inventory menu) {
        int[] slots = {
                19, 20, 21, 22, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34,
                37, 38, 39, 40, 41, 42, 43
        };

        for (int i = 0; i < Math.min(MINING_ITEMS.size(), slots.length); i++) {
            Material material = MINING_ITEMS.get(i);
            menu.setItem(slots[i], createCollectionItem(material));
        }
    }

    private ItemStack createCollectionItem(Material material) {
        int amount = playerData.getMiningCollectionAmount(material);
        String displayName = getItemDisplayName(material);

        String star = "";
        if (amount >= 1000) star = "§6§l✨ ";
        else if (amount >= 500) star = "§e§l★ ";

        return ItemBuilder.of(material)
                .name(star + displayName)
                .lore(
                        "§7Добыто: §e" + formatNumber(amount) + " §7шт.",
                        "§7Редкость: " + getRarityColor(material, amount),
                        "",
                        "§e⚡ Нажмите для детальной информации"
                )
                .amount(Math.min(amount, 64))
                .build();
    }

    private ItemStack createBackButton() {
        return ItemBuilder.of(Material.ARROW)
                .name("§c§l← Назад")
                .lore("§7Вернуться в главное меню")
                .build();
    }

    private String getItemDisplayName(Material material) {
        switch (material) {
            case COAL: return "§8Уголь";
            case CHARCOAL: return "§8Древесный уголь";
            case RAW_IRON: return "§7Сырое железо";
            case IRON_INGOT: return "§7Железный слиток";
            case RAW_COPPER: return "§6Сырая медь";
            case COPPER_INGOT: return "§6Медный слиток";
            case RAW_GOLD: return "§6Сырое золото";
            case GOLD_INGOT: return "§6Золотой слиток";
            case DIAMOND: return "§bАлмаз";
            case EMERALD: return "§aИзумруд";
            case LAPIS_LAZULI: return "§9Лазурит";
            case REDSTONE: return "§cРедстоун";
            case QUARTZ: return "§fКварц";
            case AMETHYST_SHARD: return "§dАметист";
            case NETHERITE_SCRAP: return "§8Незеритовый обломок";
            case NETHERITE_INGOT: return "§8Незеритовый слиток";
            case ANCIENT_DEBRIS: return "§8Древний обломок";
            default: return "§f" + formatMaterialName(material.name());
        }
    }

    private String getRarityColor(Material material, int amount) {
        if (material == Material.DIAMOND || material == Material.EMERALD) {
            return amount > 0 ? "§bРедкая" : "§8Не найдено";
        }
        if (material == Material.NETHERITE_INGOT || material == Material.ANCIENT_DEBRIS) {
            return amount > 0 ? "§5Легендарная" : "§8Не найдено";
        }
        if (amount >= 1000) return "§dРедкая";
        if (amount >= 100) return "§aОбычная";
        if (amount > 0) return "§7Распространенная";
        return "§8Не добыто";
    }

    private int getUniqueItemsCount() {
        int count = 0;
        for (Material material : MINING_ITEMS) {
            if (playerData.getMiningCollectionAmount(material) > 0) count++;
        }
        return count;
    }

    private String formatMaterialName(String name) {
        String[] words = name.toLowerCase().split("_");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (word.length() > 0) {
                result.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1)).append(" ");
            }
        }
        return result.toString().trim();
    }

    private String formatNumber(int number) {
        if (number >= 1000000) return String.format("%.1fM", number / 1000000.0);
        if (number >= 1000) return String.format("%.1fK", number / 1000.0);
        return String.valueOf(number);
    }

    public void handleClick(int slot) {
        int[] itemSlots = {
                19, 20, 21, 22, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34,
                37, 38, 39, 40, 41, 42, 43
        };

        for (int i = 0; i < itemSlots.length; i++) {
            if (slot == itemSlots[i] && i < MINING_ITEMS.size()) {
                Material material = MINING_ITEMS.get(i);
                new CollectionDetailMenu(plugin, player, material, "mining").open();
                return;
            }
        }

        if (slot == 49) {
            plugin.getMenuManager().openCollectionMainMenu(player);
        }
    }
}