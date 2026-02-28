package com.example.integrated.menus;

import com.example.integrated.IntegratedPlugin;
import com.example.integrated.data.PlayerData;
import com.example.integrated.utils.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class FishingCollectionDetailMenu {

    private final IntegratedPlugin plugin;
    private final Player player;
    private final Material material;
    private final PlayerData playerData;

    private static final Map<Material, String> FISH_NAMES = new HashMap<>();

    static {
        FISH_NAMES.put(Material.COD, "Треска");
        FISH_NAMES.put(Material.SALMON, "Лосось");
        FISH_NAMES.put(Material.TROPICAL_FISH, "Тропическая рыба");
        FISH_NAMES.put(Material.PUFFERFISH, "Рыба-шар");
        FISH_NAMES.put(Material.NAME_TAG, "Бирка");
        FISH_NAMES.put(Material.SADDLE, "Седло");
        FISH_NAMES.put(Material.NAUTILUS_SHELL, "Раковина наутилуса");
        FISH_NAMES.put(Material.HEART_OF_THE_SEA, "Сердце моря");
        FISH_NAMES.put(Material.PRISMARINE_SHARD, "Призмариновый осколок");
        FISH_NAMES.put(Material.PRISMARINE_CRYSTALS, "Кристалл призмарина");
        FISH_NAMES.put(Material.LILY_PAD, "Кувшинка");
        FISH_NAMES.put(Material.INK_SAC, "Чернильный мешок");
    }

    public FishingCollectionDetailMenu(IntegratedPlugin plugin, Player player, Material material) {
        this.plugin = plugin;
        this.player = player;
        this.material = material;
        this.playerData = plugin.getDatabaseManager().getPlayerData(player);
    }

    public void open() {
        Inventory menu = Bukkit.createInventory(null, 54, "§b§l🎣 " + getMaterialDisplayName());

        fillBorder(menu);
        menu.setItem(22, createMainItem());
        menu.setItem(29, createStatsItem());
        menu.setItem(31, createRewardsItem());
        menu.setItem(33, createFishingInfoItem());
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

    private ItemStack createMainItem() {
        int amount = playerData.getFishingCollectionAmount(material);

        return ItemBuilder.of(material)
                .name("§6§l" + getMaterialDisplayName())
                .lore(
                        "§7Поймано: §e" + formatNumber(amount) + " §7шт.",
                        "§7Редкость: " + getRarityColor(amount),
                        "",
                        "§7Совет: " + getFishingTip()
                )
                .amount(Math.min(amount, 64))
                .build();
    }

    private ItemStack createStatsItem() {
        return ItemBuilder.of(Material.CLOCK)
                .name("§6§lСтатистика")
                .lore(
                        "§7Всего поймано: §e" + formatNumber(playerData.getFishingCollectionAmount(material)),
                        "§7Прогресс: " + createProgressBar(getProgressToNextThreshold())
                )
                .build();
    }

    private ItemStack createRewardsItem() {
        int amount = playerData.getFishingCollectionAmount(material);

        return ItemBuilder.of(Material.CHEST)
                .name("§6§lНаграды")
                .lore(
                        "§7Награды за ловлю:",
                        getRewardLine(amount, 10, "Удочка"),
                        getRewardLine(amount, 50, "Опыт x10"),
                        getRewardLine(amount, 100, "Зачарованная удочка"),
                        getRewardLine(amount, 250, "Седло"),
                        getRewardLine(amount, 500, "Раковина наутилуса"),
                        "",
                        "§e⚡ Нажмите для получения"
                )
                .build();
    }

    private ItemStack createFishingInfoItem() {
        return ItemBuilder.of(Material.FISHING_ROD)
                .name("§6§lИнформация")
                .lore(
                        "§7Как поймать:",
                        "§7  • Используйте удочку",
                        "§7  • Ловите в водоемах",
                        "§7  • Шанс зависит от удачи"
                )
                .build();
    }

    private ItemStack createBackButton() {
        return ItemBuilder.of(Material.ARROW)
                .name("§c§l← Назад")
                .lore("§7Вернуться к коллекции")
                .build();
    }

    private String getMaterialDisplayName() {
        return FISH_NAMES.getOrDefault(material,
                formatMaterialName(material.name()));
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

    private String getRarityColor(int amount) {
        if (amount >= 10000) return "§5Легендарная";
        if (amount >= 5000) return "§6Эпическая";
        if (amount >= 1000) return "§dРедкая";
        if (amount >= 100) return "§aОбычная";
        if (amount > 0) return "§7Распространенная";
        return "§8Не поймано";
    }

    private String getFishingTip() {
        if (material == Material.TROPICAL_FISH) {
            return "Ловится в теплых океанах";
        }
        if (material == Material.NAME_TAG || material == Material.SADDLE) {
            return "Требуется удача моря";
        }
        if (material == Material.NAUTILUS_SHELL || material == Material.HEART_OF_THE_SEA) {
            return "Ловится в глубоком океане";
        }
        return "Ловится в любом водоеме";
    }

    private int getNextThreshold() {
        int[] thresholds = {10, 50, 100, 250, 500, 1000, 2500, 5000, 10000};
        int current = playerData.getFishingCollectionAmount(material);

        for (int threshold : thresholds) {
            if (threshold > current) return threshold;
        }
        return -1;
    }

    private double getProgressToNextThreshold() {
        int current = playerData.getFishingCollectionAmount(material);
        int next = getNextThreshold();
        if (next == -1) return 1.0;

        int prev = 0;
        int[] thresholds = {10, 50, 100, 250, 500, 1000, 2500, 5000, 10000};
        for (int threshold : thresholds) {
            if (threshold >= current) break;
            prev = threshold;
        }

        return (double)(current - prev) / (next - prev);
    }

    private String createProgressBar(double progress) {
        int bars = 20;
        int filled = (int) Math.round(progress * bars);

        StringBuilder bar = new StringBuilder("§8[");
        for (int i = 0; i < bars; i++) {
            bar.append(i < filled ? "§b●" : "§7○");
        }
        bar.append("§8]");

        return bar.toString();
    }

    private String getRewardLine(int current, int threshold, String reward) {
        String color = current >= threshold ? "§a✔" : "§8✗";
        return "  " + color + " §7" + threshold + " шт: §f" + reward;
    }

    private String formatNumber(int number) {
        if (number >= 1000000) return String.format("%.1fM", number / 1000000.0);
        if (number >= 1000) return String.format("%.1fK", number / 1000.0);
        return String.valueOf(number);
    }

    public void handleClick(int slot) {
        if (slot == 49) {
            plugin.getMenuManager().openFishingCollection(player);
        }
    }
}