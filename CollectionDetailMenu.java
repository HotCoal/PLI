package com.example.integrated.menus;

import com.example.integrated.IntegratedPlugin;
import com.example.integrated.data.PlayerData;
import com.example.integrated.utils.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;  // <- ВАЖНО: добавить этот импорт

public class CollectionDetailMenu {

    private final IntegratedPlugin plugin;
    private final Player player;
    private final Material material;
    private final String collectionType;
    private final PlayerData playerData;

    public CollectionDetailMenu(IntegratedPlugin plugin, Player player, Material material) {
        this(plugin, player, material, "mining");
    }

    public CollectionDetailMenu(IntegratedPlugin plugin, Player player, Material material, String collectionType) {
        this.plugin = plugin;
        this.player = player;
        this.material = material;
        this.collectionType = collectionType;
        this.playerData = plugin.getDatabaseManager().getPlayerData(player);
    }

    public void open() {
        Inventory menu = Bukkit.createInventory(null, 54, getMenuTitle());

        fillBorder(menu);
        menu.setItem(22, createMainItem());
        menu.setItem(29, createStatsItem());
        menu.setItem(31, createRewardsItem());
        menu.setItem(33, createProgressItem());
        menu.setItem(49, createBackButton());

        player.openInventory(menu);
    }

    private String getMenuTitle() {
        String icon = getCollectionIcon();
        return icon + " " + getMaterialDisplayName();
    }

    private String getCollectionIcon() {
        switch (collectionType) {
            case "mining": return "⛏";
            case "fishing": return "🎣";
            case "farming": return "🌾";
            case "woodcutting": return "🪓";
            case "hunting": return "🏹";
            default: return "✦";
        }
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

    private ItemStack createMainItem() {
        int amount = getCurrentAmount();

        return ItemBuilder.of(material)
                .name("§6§l" + getMaterialDisplayName())
                .lore(
                        "§7Собрано: §e" + formatNumber(amount) + " §7шт.",
                        "§7Редкость: " + getRarityColor(amount),
                        "",
                        "§e⚡ Нажмите для информации"
                )
                .amount(Math.min(amount, 64))
                .build();
    }

    private ItemStack createStatsItem() {
        return ItemBuilder.of(Material.BOOK)
                .name("§6§lСтатистика")
                .lore(
                        "§7Всего собрано: §e" + formatNumber(getCurrentAmount()),
                        "§7Прогресс: " + createProgressBar(getProgressToNextThreshold())
                )
                .build();
    }

    private ItemStack createRewardsItem() {
        return ItemBuilder.of(Material.CHEST)
                .name("§6§lНаграды")
                .lore(
                        "§7Награды за сбор:",
                        getRewardLine(10),
                        getRewardLine(50),
                        getRewardLine(100),
                        getRewardLine(500),
                        getRewardLine(1000),
                        "",
                        "§e⚡ Нажмите для получения"
                )
                .build();
    }

    private ItemStack createProgressItem() {
        return ItemBuilder.of(Material.COMPASS)
                .name("§6§lПрогресс")
                .lore(
                        "§7Уровень коллекции: §e" + playerData.getCollectionLevel(collectionType),
                        "§7Всего предметов: §e" + formatNumber(playerData.getTotalCollectionAmount(collectionType))
                )
                .build();
    }

    private ItemStack createBackButton() {
        return ItemBuilder.of(Material.ARROW)
                .name("§c§l← Назад")
                .lore("§7Вернуться в главное меню")
                .build();
    }

    private int getCurrentAmount() {
        return playerData.getCollectionData(collectionType).getOrDefault(material, 0);
    }

    private String getMaterialDisplayName() {
        String name = material.name().toLowerCase().replace("_", " ");
        return name.substring(0, 1).toUpperCase() + name.substring(1);
    }

    private String getRarityColor(int amount) {
        if (amount >= 10000) return "§5Легендарная";
        if (amount >= 5000) return "§6Эпическая";
        if (amount >= 1000) return "§dРедкая";
        if (amount >= 100) return "§aОбычная";
        if (amount > 0) return "§7Распространенная";
        return "§8Не собрано";
    }

    private int getNextThreshold() {
        int[] thresholds = {10, 50, 100, 250, 500, 1000, 2500, 5000, 10000};
        int current = getCurrentAmount();

        for (int threshold : thresholds) {
            if (threshold > current) return threshold;
        }
        return -1;
    }

    private double getProgressToNextThreshold() {
        int current = getCurrentAmount();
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
            bar.append(i < filled ? "§a●" : "§7○");
        }
        bar.append("§8]");

        return bar.toString();
    }

    private String getRewardLine(int threshold) {
        int current = getCurrentAmount();
        String color = current >= threshold ? "§a✔" : "§8✗";
        return "  " + color + " §7" + threshold + " шт: §f" + getRewardName(threshold);
    }

    private String getRewardName(int threshold) {
        switch (threshold) {
            case 10: return "Сундук";
            case 50: return "Опыт x5";
            case 100: return "Железный слиток";
            case 500: return "Алмаз";
            case 1000: return "Зачарованный алмаз";
            default: return "Сокровище";
        }
    }

    private String formatNumber(int number) {
        if (number >= 1000000) return String.format("%.1fM", number / 1000000.0);
        if (number >= 1000) return String.format("%.1fK", number / 1000.0);
        return String.valueOf(number);
    }

    public void handleClick(int slot) {
        switch (slot) {
            case 31:
                claimRewards();
                break;
            case 49:
                goBack();
                break;
        }
    }

    private void claimRewards() {
        int amount = getCurrentAmount();
        int[] thresholds = {10, 50, 100, 250, 500, 1000, 2500, 5000, 10000};

        int claimed = 0;
        for (int threshold : thresholds) {
            if (amount >= threshold) {
                claimed++;
            }
        }

        player.sendMessage("§aПолучено " + claimed + " наград!");
        open();
    }

    private void goBack() {
        switch (collectionType) {
            case "mining":
                plugin.getMenuManager().openMiningCollection(player);
                break;
            case "fishing":
                plugin.getMenuManager().openFishingCollection(player);
                break;
            default:
                plugin.getMenuManager().openCollectionMainMenu(player);
                break;
        }
    }
}