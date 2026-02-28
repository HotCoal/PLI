package com.example.integrated.menus;

import com.example.integrated.IntegratedPlugin;
import com.example.integrated.data.PlayerSkills;
import com.example.integrated.utils.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;

public class SkillsMenu {

    private final IntegratedPlugin plugin;
    private final Player player;
    private final PlayerSkills playerSkills;

    private static final List<SkillInfo> SKILLS = Arrays.asList(
            new SkillInfo("combat", "Бой", "§c", Material.WOODEN_SWORD, 20),
            new SkillInfo("mining", "Шахтерство", "§7", Material.WOODEN_PICKAXE, 22),
            new SkillInfo("woodcutting", "Рубка", "§6", Material.WOODEN_AXE, 24),
            new SkillInfo("farming", "Фермерство", "§a", Material.WOODEN_HOE, 29),
            new SkillInfo("fishing", "Рыбалка", "§b", Material.FISHING_ROD, 31),
            new SkillInfo("enchanting", "Чародейство", "§d", Material.ENCHANTING_TABLE, 33)
    );

    private static class SkillInfo {
        final String id;
        final String name;
        final String color;
        final Material icon;
        final int slot;

        SkillInfo(String id, String name, String color, Material icon, int slot) {
            this.id = id;
            this.name = name;
            this.color = color;
            this.icon = icon;
            this.slot = slot;
        }
    }

    public SkillsMenu(IntegratedPlugin plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
        this.playerSkills = plugin.getSkillManager().getPlayerSkills(player);
    }

    public void openMenu(Player player) {
        Inventory menu = Bukkit.createInventory(null, 54, "§8§l⚡ Навыки");

        fillBorder(menu);
        menu.setItem(4, createPlayerInfoItem(player));

        for (SkillInfo skill : SKILLS) {
            menu.setItem(skill.slot, createSkillItem(skill));
        }

        menu.setItem(49, createStatsItem());
        menu.setItem(50, createBackButton());

        player.openInventory(menu);
    }

    private void fillBorder(Inventory menu) {
        ItemStack border = ItemBuilder.of(Material.BLACK_STAINED_GLASS_PANE)
                .name(" ")
                .build();

        for (int i = 0; i < menu.getSize(); i++) {
            menu.setItem(i, border);
        }
    }

    private ItemStack createPlayerInfoItem(Player player) {
        int totalLevel = calculateTotalLevel();

        return ItemBuilder.of(Material.PLAYER_HEAD)
                .skullOwner(player.getName())
                .name("§6§l" + player.getName())
                .lore(Arrays.asList(
                        "§7Общий уровень: §e" + totalLevel,
                        "§7Всего опыта: §e" + formatNumber(calculateTotalXP())
                ))
                .build();
    }

    private ItemStack createSkillItem(SkillInfo skill) {
        int level = getSkillLevel(skill.id);
        int xp = getSkillXP(skill.id);
        int nextLevelXP = plugin.getSkillManager().getXPForNextLevel(level);
        double progress = (double) xp / nextLevelXP;

        return ItemBuilder.of(skill.icon)
                .name(skill.color + "§l" + skill.name)
                .lore(Arrays.asList(
                        "§7Уровень: " + skill.color + level + " §7/ 100",
                        "§7Опыт: §e" + formatNumber(xp) + " §7/ §e" + formatNumber(nextLevelXP),
                        "§7Прогресс: " + createProgressBar(progress, skill.color),
                        "",
                        "§e⚡ Нажмите, чтобы открыть"
                ))
                .amount(Math.min(level, 64))
                .flag(ItemFlag.HIDE_ATTRIBUTES)
                .build();
    }

    private ItemStack createStatsItem() {
        int totalLevel = calculateTotalLevel();

        return ItemBuilder.of(Material.BOOK)
                .name("§6§lОбщая статистика")
                .lore(Arrays.asList(
                        "§7Всего уровней: §e" + totalLevel + " §7/ 600",
                        "§7Средний уровень: §e" + calculateAverageLevel(),
                        "",
                        "§7Бонусы:",
                        "§7  • Урон: +" + calculateTotalDamageBonus() + "%",
                        "§7  • Защита: +" + calculateTotalDefenseBonus() + "%",
                        "§7  • Скорость: +" + calculateTotalSpeedBonus() + "%"
                ))
                .build();
    }

    private ItemStack createBackButton() {
        return ItemBuilder.of(Material.ARROW)
                .name("§c§l← Назад")
                .lore(Arrays.asList("§7Вернуться в главное меню"))
                .build();
    }

    private int getSkillLevel(String skillId) {
        switch (skillId) {
            case "combat": return playerSkills.getCombatLevel();
            case "mining": return playerSkills.getMiningLevel();
            case "woodcutting": return playerSkills.getWoodcuttingLevel();
            case "farming": return playerSkills.getFarmingLevel();
            case "fishing": return playerSkills.getFishingLevel();
            case "enchanting": return playerSkills.getEnchantingLevel();
            default: return 1;
        }
    }

    private int getSkillXP(String skillId) {
        switch (skillId) {
            case "combat": return playerSkills.getCombatXP();
            case "mining": return playerSkills.getMiningXP();
            case "woodcutting": return playerSkills.getWoodcuttingXP();
            case "farming": return playerSkills.getFarmingXP();
            case "fishing": return playerSkills.getFishingXP();
            case "enchanting": return playerSkills.getEnchantingXP();
            default: return 0;
        }
    }

    private int calculateTotalLevel() {
        return playerSkills.getCombatLevel() +
                playerSkills.getMiningLevel() +
                playerSkills.getWoodcuttingLevel() +
                playerSkills.getFarmingLevel() +
                playerSkills.getFishingLevel() +
                playerSkills.getEnchantingLevel();
    }

    private int calculateTotalXP() {
        return playerSkills.getCombatXP() +
                playerSkills.getMiningXP() +
                playerSkills.getWoodcuttingXP() +
                playerSkills.getFarmingXP() +
                playerSkills.getFishingXP() +
                playerSkills.getEnchantingXP();
    }

    private double calculateAverageLevel() {
        return Math.round(calculateTotalLevel() / 6.0 * 10) / 10.0;
    }

    private int calculateTotalDamageBonus() {
        return playerSkills.getCombatLevel() * 2;
    }

    private int calculateTotalDefenseBonus() {
        return playerSkills.getCombatLevel();
    }

    private int calculateTotalSpeedBonus() {
        return (playerSkills.getMiningLevel() + playerSkills.getWoodcuttingLevel()) / 2;
    }

    private String createProgressBar(double progress, String color) {
        int bars = 20;
        int filled = (int) Math.round(progress * bars);

        StringBuilder bar = new StringBuilder("§8[");
        for (int i = 0; i < bars; i++) {
            bar.append(i < filled ? color + "●" : "§7○");
        }
        bar.append("§8]");
        return bar.toString();
    }

    private String formatNumber(int number) {
        if (number >= 1000000) return String.format("%.1fM", number / 1000000.0);
        if (number >= 1000) return String.format("%.1fK", number / 1000.0);
        return String.valueOf(number);
    }

    public void handleClick(Player player, int slot) {
        // Сообщение для отладки
        player.sendMessage("§7Клик на слот: " + slot);

        // Сначала проверяем все слоты навыков
        for (SkillInfo skill : SKILLS) {
            if (skill.slot == slot) {
                player.sendMessage("§aОткрываю навык: " + skill.name);
                plugin.getMenuManager().openSkillLevelMenu(player, skill.id, 0);
                return;
            }
        }

        // Проверяем кнопку назад (слот 50)
        if (slot == 50) {
            player.sendMessage("§eВозврат в главное меню");
            plugin.getMenuManager().openMainMenu(player);
            return;
        }

        // Статистика (слот 49) - ничего не делаем при клике
        if (slot == 49) {
            player.sendMessage("§7Это ваша статистика");
            return;
        }
    }
}