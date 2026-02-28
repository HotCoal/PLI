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

import java.util.*;

public class SkillLevelMenu {

    private final IntegratedPlugin plugin;
    private final Player player;
    private final String skillType;
    private final PlayerSkills playerSkills;

    private static final Map<String, SkillInfo> SKILL_INFO = new HashMap<>();

    static {
        SKILL_INFO.put("combat", new SkillInfo("Бой", "§c", Material.DIAMOND_SWORD));
        SKILL_INFO.put("mining", new SkillInfo("Шахтерство", "§7", Material.DIAMOND_PICKAXE));
        SKILL_INFO.put("woodcutting", new SkillInfo("Рубка", "§6", Material.DIAMOND_AXE));
        SKILL_INFO.put("farming", new SkillInfo("Фермерство", "§a", Material.IRON_HOE));
        SKILL_INFO.put("fishing", new SkillInfo("Рыбалка", "§b", Material.FISHING_ROD));
        SKILL_INFO.put("enchanting", new SkillInfo("Чародейство", "§d", Material.ENCHANTING_TABLE));
    }

    private static class SkillInfo {
        final String name;
        final String color;
        final Material icon;

        SkillInfo(String name, String color, Material icon) {
            this.name = name;
            this.color = color;
            this.icon = icon;
        }
    }

    private static final Map<Integer, String> LEVEL_REWARDS = new HashMap<>();

    static {
        LEVEL_REWARDS.put(5, "§fУдочка");
        LEVEL_REWARDS.put(10, "§aОпыт x10");
        LEVEL_REWARDS.put(15, "§fЗачарованная книга");
        LEVEL_REWARDS.put(20, "§6Золотой слиток");
        LEVEL_REWARDS.put(25, "§bАлмаз");
        LEVEL_REWARDS.put(30, "§5Титул «Мастер»");
        LEVEL_REWARDS.put(35, "§dЗачарованный алмаз");
        LEVEL_REWARDS.put(40, "§6Незеритовый слиток");
        LEVEL_REWARDS.put(45, "§cТитул «Эксперт»");
        LEVEL_REWARDS.put(50, "§5§lТитул «Легенда»");
        LEVEL_REWARDS.put(60, "§6Зачарованная книга V");
        LEVEL_REWARDS.put(70, "§dТитул «Мистик»");
        LEVEL_REWARDS.put(80, "§cТитул «Берсерк»");
        LEVEL_REWARDS.put(90, "§bТитул «Мудрец»");
        LEVEL_REWARDS.put(100, "§6§lТитул «Бог»");
    }

    public SkillLevelMenu(IntegratedPlugin plugin, Player player, String skillType) {
        this.plugin = plugin;
        this.player = player;
        this.skillType = skillType;
        this.playerSkills = plugin.getSkillManager().getPlayerSkills(player);
    }

    public void openMenu(Player player, int page) {
        SkillInfo info = SKILL_INFO.get(skillType);
        if (info == null) {
            player.sendMessage("§cОшибка: навык не найден!");
            return;
        }

        int currentLevel = getSkillLevel();
        int currentXP = getSkillXP();
        int xpForNextLevel = plugin.getSkillManager().getXPForNextLevel(currentLevel);

        // Защита от деления на ноль
        if (xpForNextLevel <= 0) xpForNextLevel = 1;

        double progress = (double) currentXP / xpForNextLevel;

        Inventory menu = Bukkit.createInventory(null, 54,
                info.color + "§l" + info.name + " §8(Ур. " + currentLevel + ")");

        fillBorder(menu);
        menu.setItem(4, createSkillInfoItem(info, currentLevel));
        menu.setItem(22, createProgressItem(currentLevel, currentXP, xpForNextLevel, progress, info.color));
        menu.setItem(40, createStatsItem());
        menu.setItem(37, createRewardsInfoItem(currentLevel));
        placeRewards(menu, page, currentLevel);

        menu.setItem(49, createBackButton());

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

    private ItemStack createSkillInfoItem(SkillInfo info, int level) {
        List<String> lore = new ArrayList<>();
        lore.add("§7Текущий уровень: " + info.color + level + " §7/ 100");
        lore.add("");
        lore.add("§7Бонусы:");

        switch (skillType) {
            case "combat":
                lore.add("§7  • Урон: +" + (level * 2) + "%");
                lore.add("§7  • Защита: +" + level + "%");
                lore.add("§7  • Шанс крита: +" + Math.min(level, 30) + "%");
                break;
            case "mining":
                lore.add("§7  • Скорость копания: +" + (level * 2) + "%");
                lore.add("§7  • Шанс двойной добычи: +" + Math.min(level, 50) + "%");
                break;
            case "woodcutting":
                lore.add("§7  • Скорость рубки: +" + (level * 2) + "%");
                lore.add("§7  • Шанс двойной древесины: +" + Math.min(level, 50) + "%");
                break;
            default:
                lore.add("§7  • Бонусы скоро будут");
        }

        return ItemBuilder.of(info.icon)
                .name(info.color + "§l" + info.name)
                .lore(lore)
                .flag(ItemFlag.HIDE_ATTRIBUTES)
                .build();
    }

    private ItemStack createProgressItem(int level, int currentXP, int nextLevelXP,
                                         double progress, String color) {
        return ItemBuilder.of(Material.EXPERIENCE_BOTTLE)
                .name("§a§lПрогресс")
                .lore(Arrays.asList(
                        "§7Опыт: §e" + formatNumber(currentXP) + " §7/ §e" + formatNumber(nextLevelXP),
                        "§7Прогресс: " + createProgressBar(progress, color),
                        "§8" + Math.round(progress * 100) + "%",
                        "",
                        "§7До уровня: §e" + formatNumber(nextLevelXP - currentXP) + " §7опыта"
                ))
                .build();
    }

    private ItemStack createStatsItem() {
        int totalLevel = playerSkills.getTotalLevel();

        return ItemBuilder.of(Material.BOOK)
                .name("§6§lСтатистика")
                .lore(Arrays.asList(
                        "§7Общий уровень: §e" + totalLevel,
                        "§7Всего опыта: §e" + formatNumber(playerSkills.getTotalXP())
                ))
                .build();
    }

    private ItemStack createRewardsInfoItem(int currentLevel) {
        return ItemBuilder.of(Material.CHEST)
                .name("§6§lНаграды за уровни")
                .lore(Arrays.asList(
                        "§7Награды доступны на уровнях:",
                        "§7  • 5, 10, 15, 20, 25, 30",
                        "§7  • 35, 40, 45, 50, 60, 70",
                        "§7  • 80, 90, 100",
                        "",
                        "§e⚡ Нажмите на пузырьки опыта",
                        "§e⚡ чтобы получить награды"
                ))
                .build();
    }

    private void placeRewards(Inventory menu, int page, int currentLevel) {
        int startLevel = page * 28 + 1;
        int[] slots = {
                19, 20, 21, 22, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34
        };

        for (int i = 0; i < slots.length; i++) {
            int level = startLevel + i;
            if (level > 100) break;

            boolean unlocked = currentLevel >= level;
            boolean hasReward = LEVEL_REWARDS.containsKey(level);
            String reward = LEVEL_REWARDS.getOrDefault(level, "§7Обычная награда");

            menu.setItem(slots[i], createRewardItem(level, reward, unlocked, hasReward));
        }
    }

    private ItemStack createRewardItem(int level, String reward, boolean unlocked, boolean hasReward) {
        if (!hasReward) {
            return ItemBuilder.of(Material.GRAY_STAINED_GLASS_PANE)
                    .name(" ")
                    .build();
        }

        Material material;
        List<String> lore = new ArrayList<>();
        lore.add("§7Награда: " + reward);
        lore.add("");

        if (unlocked) {
            material = Material.EXPERIENCE_BOTTLE;
            lore.add("§a⚡ ДОСТУПНО");
            lore.add("");
            lore.add("§e⚡ Нажмите, чтобы получить");
        } else {
            material = Material.GRAY_STAINED_GLASS_PANE;
            lore.add("§c✗ Требуется уровень " + level);
        }

        return ItemBuilder.of(material)
                .name("§6§lУровень " + level)
                .lore(lore)
                .amount(Math.min(level, 64))
                .build();
    }

    private ItemStack createBackButton() {
        return ItemBuilder.of(Material.ARROW)
                .name("§c§l← Назад")
                .lore(Arrays.asList("§7Вернуться к списку навыков"))
                .build();
    }

    private int getSkillLevel() {
        switch (skillType) {
            case "combat": return playerSkills.getCombatLevel();
            case "mining": return playerSkills.getMiningLevel();
            case "woodcutting": return playerSkills.getWoodcuttingLevel();
            case "farming": return playerSkills.getFarmingLevel();
            case "fishing": return playerSkills.getFishingLevel();
            case "enchanting": return playerSkills.getEnchantingLevel();
            default: return 1;
        }
    }

    private int getSkillXP() {
        switch (skillType) {
            case "combat": return playerSkills.getCombatXP();
            case "mining": return playerSkills.getMiningXP();
            case "woodcutting": return playerSkills.getWoodcuttingXP();
            case "farming": return playerSkills.getFarmingXP();
            case "fishing": return playerSkills.getFishingXP();
            case "enchanting": return playerSkills.getEnchantingXP();
            default: return 0;
        }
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
        // Отладка
        player.sendMessage("§7Клик в SkillLevelMenu на слот: " + slot);

        // Кнопка назад
        if (slot == 49) {
            player.sendMessage("§eВозврат в меню навыков");
            plugin.getMenuManager().openSkillsMenu(player);
            return;
        }

        // Проверяем слоты с наградами
        int[] rewardSlots = {19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34};
        for (int rewardSlot : rewardSlots) {
            if (slot == rewardSlot) {
                int level = getLevelFromSlot(slot, rewardSlots);
                if (level > 0) {
                    if (getSkillLevel() >= level) {
                        player.sendMessage("§aПолучена награда за " + level + " уровень!");
                        // Здесь будет вызов RewardManager
                    } else {
                        player.sendMessage("§cВам нужен " + level + " уровень для этой награды!");
                    }
                }
                openMenu(player, 0);
                return;
            }
        }
    }

    private int getLevelFromSlot(int slot, int[] slots) {
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] == slot) {
                return i + 1;
            }
        }
        return 0;
    }
}