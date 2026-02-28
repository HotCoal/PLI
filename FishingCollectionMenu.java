package com.example.integrated.menus;

import com.example.integrated.IntegratedPlugin;
import com.example.integrated.data.PlayerData;
import com.example.integrated.utils.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;

public class FishingCollectionMenu {

    private final IntegratedPlugin plugin;
    private final Player player;
    private final PlayerData playerData;

    // Убрали SCUTE из списка
    private static final List<Material> FISHING_ITEMS = Arrays.asList(
            Material.COD, Material.SALMON, Material.TROPICAL_FISH, Material.PUFFERFISH,
            Material.NAME_TAG, Material.SADDLE, Material.NAUTILUS_SHELL, Material.HEART_OF_THE_SEA,
            Material.FISHING_ROD, Material.PRISMARINE_SHARD, Material.PRISMARINE_CRYSTALS,
            Material.LILY_PAD, Material.INK_SAC
    );

    public FishingCollectionMenu(IntegratedPlugin plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
        this.playerData = plugin.getDatabaseManager().getPlayerData(player);
    }

    public void open() {
        Inventory menu = Bukkit.createInventory(null, 54, "§b§l🎣 Коллекция Рыбалка");

        fillBorder(menu);
        menu.setItem(4, createInfoItem());
        placeCollectionItems(menu);
        menu.setItem(49, createBackButton());

        player.openInventory(menu);
    }

    private void fillBorder(Inventory menu) {
        ItemStack border = ItemBuilder.of(Material.LIGHT_BLUE_STAINED_GLASS_PANE)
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
        int totalItems = playerData.getTotalCollectionAmount("fishing");
        int uniqueItems = getUniqueItemsCount();

        return ItemBuilder.of(Material.FISHING_ROD)
                .name("§b§l🎣 Коллекция Рыбалка")
                .lore(
                        "§7Собирайте рыбу и сокровища!",
                        "",
                        "§7Собрано уникальных: §e" + uniqueItems + " §7/ " + FISHING_ITEMS.size(),
                        "§7Всего поймано: §e" + formatNumber(totalItems) + " §7шт.",
                        "",
                        "§e⚡ Ловите рыбу чтобы заполнить коллекцию!"
                )
                .build();
    }

    private void placeCollectionItems(Inventory menu) {
        int[] slots = {
                19, 20, 21, 22, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34,
                37, 38, 39, 40, 41, 42, 43
        };

        for (int i = 0; i < Math.min(FISHING_ITEMS.size(), slots.length); i++) {
            Material material = FISHING_ITEMS.get(i);
            menu.setItem(slots[i], createCollectionItem(material));
        }
    }

    private ItemStack createCollectionItem(Material material) {
        int amount = playerData.getFishingCollectionAmount(material);
        String displayName = getItemDisplayName(material);

        return ItemBuilder.of(material)
                .name(displayName)
                .lore(
                        "§7Поймано: §e" + formatNumber(amount) + " §7шт.",
                        "§7Редкость: " + getRarityColor(amount),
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
            case COD: return "§bТреска";
            case SALMON: return "§cЛосось";
            case TROPICAL_FISH: return "§6Тропическая рыба";
            case PUFFERFISH: return "§eРыба-шар";
            case NAME_TAG: return "§fБирка";
            case SADDLE: return "§6Седло";
            case NAUTILUS_SHELL: return "§bРаковина наутилуса";
            case HEART_OF_THE_SEA: return "§dСердце моря";
            case FISHING_ROD: return "§fУдочка";
            case PRISMARINE_SHARD: return "§bПризмариновый осколок";
            case PRISMARINE_CRYSTALS: return "§bКристалл призмарина";
            case LILY_PAD: return "§aКувшинка";
            case INK_SAC: return "§8Чернильный мешок";
            default: return "§f" + formatMaterialName(material.name());
        }
    }

    private String getRarityColor(int amount) {
        if (amount >= 1000) return "§dРедкая";
        if (amount >= 100) return "§aОбычная";
        if (amount > 0) return "§7Распространенная";
        return "§8Не поймано";
    }

    private int getUniqueItemsCount() {
        int count = 0;
        for (Material material : FISHING_ITEMS) {
            if (playerData.getFishingCollectionAmount(material) > 0) count++;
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
            if (slot == itemSlots[i] && i < FISHING_ITEMS.size()) {
                Material material = FISHING_ITEMS.get(i);
                new FishingCollectionDetailMenu(plugin, player, material).open();
                return;
            }
        }

        if (slot == 49) {
            plugin.getMenuManager().openCollectionMainMenu(player);
        }
    }
}