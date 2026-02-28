package com.example.integrated.menus;

import com.example.integrated.IntegratedPlugin;
import com.example.integrated.data.PlayerData;
import com.example.integrated.utils.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

public class MainMenu {

    private final IntegratedPlugin plugin;

    public MainMenu(IntegratedPlugin plugin) {
        this.plugin = plugin;
    }

    public void openMenu(Player player) {
        Inventory menu = Bukkit.createInventory(null, 27, "§8⚡ Главное меню");

        fillBorder(menu);

        // Центрированные кнопки
        menu.setItem(11, createSkillsItem(player));     // Левая центральная
        menu.setItem(13, createCollectionsItem(player)); // Центр
        menu.setItem(15, createMobsItem(player));       // Правая центральная

        // Статистика в голове
        menu.setItem(4, createStatsItem(player));

        // Информация внизу по центру
        menu.setItem(22, createInfoItem(player));

        player.openInventory(menu);
    }

    public void openCollectionMenu(Player player) {
        Inventory menu = Bukkit.createInventory(null, 54, "§8✦ Коллекции ✦");

        fillBorder(menu);

        // Основные кнопки коллекций
        menu.setItem(20, createFarmingCollectionItem(player));    // Левая
        menu.setItem(22, createMiningCollectionItem(player));     // Центр
        menu.setItem(24, createWoodcuttingCollectionItem(player)); // Правая
        menu.setItem(30, createFishingCollectionItem(player));    // Ниже левая
        menu.setItem(32, createHuntingCollectionItem(player));    // Ниже правая

        // Статистика сверху
        menu.setItem(4, createCollectionStatsItem(player));

        // Кнопка назад в центре внизу
        menu.setItem(49, createBackToMainItem());

        player.openInventory(menu);
    }

    private void fillBorder(Inventory menu) {
        ItemStack border = ItemBuilder.of(Material.BLACK_STAINED_GLASS_PANE)
                .name(" ") // Пустое имя
                .build();

        for (int i = 0; i < menu.getSize(); i++) {
            menu.setItem(i, border);
        }
    }

    private ItemStack createSkillsItem(Player player) {
        var skills = plugin.getSkillManager().getPlayerSkills(player);
        int totalLevel = skills.getCombatLevel() + skills.getMiningLevel() + skills.getWoodcuttingLevel();

        return ItemBuilder.of(Material.GOLDEN_SWORD)
                .name("§6§l⚔ Навыки")
                .lore(
                        "§7Прокачивайте свои навыки!",
                        "",
                        "§7Ваш уровень: §e" + totalLevel,
                        "",
                        "§e⚡ Нажмите, чтобы открыть"
                )
                .flag(ItemFlag.HIDE_ATTRIBUTES)
                .build();
    }

    private ItemStack createCollectionsItem(Player player) {
        PlayerData playerData = plugin.getDatabaseManager().getPlayerData(player);
        int totalItems = playerData.getTotalCollectionAmount("mining") +
                playerData.getTotalCollectionAmount("fishing");

        return ItemBuilder.of(Material.DIAMOND)
                .name("§b§l✦ Коллекции")
                .lore(
                        "§7Собирайте ресурсы!",
                        "",
                        "§7Собрано: §e" + formatNumber(totalItems) + " §7шт.",
                        "",
                        "§e⚡ Нажмите, чтобы открыть"
                )
                .build();
    }

    private ItemStack createMobsItem(Player player) {
        return ItemBuilder.of(Material.ZOMBIE_HEAD)
                .name("§5§l👾 Мобы")
                .lore(
                        "§7Встречайте уникальных мобов!",
                        "",
                        "§e⚡ Нажмите, чтобы открыть"
                )
                .build();
    }

    private ItemStack createStatsItem(Player player) {
        PlayerData playerData = plugin.getDatabaseManager().getPlayerData(player);
        var skills = plugin.getSkillManager().getPlayerSkills(player);

        int totalLevel = skills.getCombatLevel() + skills.getMiningLevel() + skills.getWoodcuttingLevel();
        int totalItems = playerData.getTotalCollectionAmount("mining") +
                playerData.getTotalCollectionAmount("fishing");

        return ItemBuilder.of(Material.PLAYER_HEAD)
                .skullOwner(player.getName())
                .name("§6§l" + player.getName())
                .lore(
                        "§7Общий уровень: §e" + totalLevel,
                        "§7Собрано предметов: §e" + formatNumber(totalItems),
                        "",
                        "§7Навыки: §c" + skills.getCombatLevel() + " §7⛏ " + skills.getMiningLevel() + " §7🪓 " + skills.getWoodcuttingLevel()
                )
                .build();
    }

    private ItemStack createInfoItem(Player player) {
        return ItemBuilder.of(Material.COMPASS)
                .name("§e§lИнформация")
                .lore(
                        "§7Добро пожаловать!",
                        "§7Версия: " + plugin.getDescription().getVersion(),
                        "",
                        "§7Используйте /help для списка команд"
                )
                .build();
    }

    private ItemStack createMiningCollectionItem(Player player) {
        PlayerData playerData = plugin.getDatabaseManager().getPlayerData(player);
        int total = playerData.getTotalCollectionAmount("mining");

        return ItemBuilder.of(Material.DIAMOND_PICKAXE)
                .name("§7⛏ Майнинг")
                .lore(
                        "§7Добывайте руды!",
                        "",
                        "§7Собрано: §e" + formatNumber(total) + " §7шт.",
                        "",
                        "§e⚡ Нажмите, чтобы открыть"
                )
                .flag(ItemFlag.HIDE_ATTRIBUTES)
                .build();
    }

    private ItemStack createFarmingCollectionItem(Player player) {
        return ItemBuilder.of(Material.IRON_HOE)
                .name("§a🌾 Фермерство")
                .lore(
                        "§7Скоро будет доступно!",
                        "",
                        "§7В разработке"
                )
                .flag(ItemFlag.HIDE_ATTRIBUTES)
                .build();
    }

    private ItemStack createWoodcuttingCollectionItem(Player player) {
        return ItemBuilder.of(Material.IRON_AXE)
                .name("§6🪓 Рубка")
                .lore(
                        "§7Скоро будет доступно!",
                        "",
                        "§7В разработке"
                )
                .flag(ItemFlag.HIDE_ATTRIBUTES)
                .build();
    }

    private ItemStack createFishingCollectionItem(Player player) {
        PlayerData playerData = plugin.getDatabaseManager().getPlayerData(player);
        int total = playerData.getTotalCollectionAmount("fishing");

        return ItemBuilder.of(Material.FISHING_ROD)
                .name("§b🎣 Рыбалка")
                .lore(
                        "§7Ловите рыбу!",
                        "",
                        "§7Поймано: §e" + formatNumber(total) + " §7шт.",
                        "",
                        "§e⚡ Нажмите, чтобы открыть"
                )
                .flag(ItemFlag.HIDE_ATTRIBUTES)
                .build();
    }

    private ItemStack createHuntingCollectionItem(Player player) {
        return ItemBuilder.of(Material.BOW)
                .name("§c🏹 Охота")
                .lore(
                        "§7Скоро будет доступно!",
                        "",
                        "§7В разработке"
                )
                .flag(ItemFlag.HIDE_ATTRIBUTES)
                .build();
    }

    private ItemStack createCollectionStatsItem(Player player) {
        PlayerData playerData = plugin.getDatabaseManager().getPlayerData(player);
        int totalAll = playerData.getTotalCollectionAmount("mining") +
                playerData.getTotalCollectionAmount("fishing");

        return ItemBuilder.of(Material.CLOCK)
                .name("§6§lСтатистика")
                .lore(
                        "§7Всего собрано: §e" + formatNumber(totalAll) + " §7шт."
                )
                .build();
    }

    private ItemStack createBackToMainItem() {
        return ItemBuilder.of(Material.ARROW)
                .name("§c§l← Назад")
                .lore("§7Вернуться в главное меню")
                .build();
    }

    private String formatNumber(int number) {
        if (number >= 1000000) return String.format("%.1fM", number / 1000000.0);
        if (number >= 1000) return String.format("%.1fK", number / 1000.0);
        return String.valueOf(number);
    }

    public void handleMainMenuClick(Player player, int slot) {
        switch (slot) {
            case 11:
                plugin.getMenuManager().openSkillsMenu(player);
                break;
            case 13:
                openCollectionMenu(player);
                break;
            case 15:
                if (plugin.getMobSpawnManager() != null) {
                    player.performCommand("spawnmob");
                }
                break;
            case 4:
                player.closeInventory();
                player.sendMessage("§7Это ваша статистика!");
                break;
            case 22:
                player.closeInventory();
                player.sendMessage("§7Версия плагина: " + plugin.getDescription().getVersion());
                break;
        }
    }

    public void handleCollectionMenuClick(Player player, int slot) {
        switch (slot) {
            case 20:
                plugin.getMenuManager().openFarmingCollection(player);
                break;
            case 22:
                plugin.getMenuManager().openMiningCollection(player);
                break;
            case 24:
                plugin.getMenuManager().openWoodcuttingCollection(player);
                break;
            case 30:
                plugin.getMenuManager().openFishingCollection(player);
                break;
            case 32:
                plugin.getMenuManager().openHuntingCollection(player);
                break;
            case 49:
                openMenu(player);
                break;
        }
    }
}