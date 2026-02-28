package com.example.integrated.managers;

import com.example.integrated.IntegratedPlugin;
import com.example.integrated.menus.*;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.*;

public class MenuManager {

    private final IntegratedPlugin plugin;
    private final Map<UUID, String> openMenus = new HashMap<>();
    private final Map<UUID, Stack<String>> navigationHistory = new HashMap<>();

    public MenuManager(IntegratedPlugin plugin) {
        this.plugin = plugin;
    }

    // ========== ГЛАВНОЕ МЕНЮ ==========

    public void openMainMenu(Player player) {
        plugin.getLogger().info("openMainMenu вызван для игрока: " + player.getName());
        com.example.integrated.menus.MainMenu menu = new com.example.integrated.menus.MainMenu(plugin);
        menu.openMenu(player);
        trackMenu(player, "main");
    }

    // ========== МЕНЮ НАВЫКОВ ==========

    public void openSkillsMenu(Player player) {
        plugin.getLogger().info("openSkillsMenu вызван для игрока: " + player.getName());
        player.sendMessage("§aОткрываю меню навыков...");

        SkillsMenu menu = new SkillsMenu(plugin, player);
        menu.openMenu(player);
        trackMenu(player, "skills");
    }

    public void openSkillLevelMenu(Player player, String skillType, int page) {
        plugin.getLogger().info("openSkillLevelMenu вызван для игрока: " + player.getName() + ", навык: " + skillType);
        player.sendMessage("§aОткрываю меню навыка: " + skillType);

        if (skillType == null || skillType.isEmpty()) {
            player.sendMessage("§cОшибка: неизвестный тип навыка");
            return;
        }

        SkillLevelMenu menu = new SkillLevelMenu(plugin, player, skillType);
        menu.openMenu(player, page);
        trackMenu(player, "skill_" + skillType);
    }

    // ========== МЕНЮ КОЛЛЕКЦИЙ ==========

    public void openCollectionMainMenu(Player player) {
        plugin.getLogger().info("openCollectionMainMenu вызван для игрока: " + player.getName());
        com.example.integrated.menus.MainMenu menu = new com.example.integrated.menus.MainMenu(plugin);
        menu.openCollectionMenu(player);
        trackMenu(player, "collections_main");
    }

    public void openMiningCollection(Player player) {
        plugin.getLogger().info("openMiningCollection вызван для игрока: " + player.getName());
        MiningCollectionMenu menu = new MiningCollectionMenu(plugin, player);
        menu.open();
        trackMenu(player, "collection_mining");
    }

    public void openFishingCollection(Player player) {
        plugin.getLogger().info("openFishingCollection вызван для игрока: " + player.getName());
        FishingCollectionMenu menu = new FishingCollectionMenu(plugin, player);
        menu.open();
        trackMenu(player, "collection_fishing");
    }

    public void openFarmingCollection(Player player) {
        player.sendMessage("§eКоллекция фермерства в разработке!");
    }

    public void openWoodcuttingCollection(Player player) {
        player.sendMessage("§eКоллекция рубки леса в разработке!");
    }

    public void openHuntingCollection(Player player) {
        player.sendMessage("§eКоллекция охоты в разработке!");
    }

    // ========== ДЕТАЛЬНЫЕ МЕНЮ ==========

    public void openCollectionDetail(Player player, Material material, String collectionType) {
        plugin.getLogger().info("openCollectionDetail вызван для игрока: " + player.getName() + ", материал: " + material);

        if ("mining".equals(collectionType)) {
            CollectionDetailMenu menu = new CollectionDetailMenu(plugin, player, material);
            menu.open();
            trackMenu(player, "detail_" + collectionType + "_" + material.name());
        } else if ("fishing".equals(collectionType)) {
            FishingCollectionDetailMenu menu = new FishingCollectionDetailMenu(plugin, player, material);
            menu.open();
            trackMenu(player, "detail_" + collectionType + "_" + material.name());
        }
    }

    public void openRecipesMenu(Player player) {
        plugin.getLogger().info("openRecipesMenu вызван для игрока: " + player.getName());
        RecipesMenu menu = new RecipesMenu(plugin, player);
        menu.open();
        trackMenu(player, "recipes");
    }

    // ========== НАВИГАЦИЯ ==========

    private void trackMenu(Player player, String menuId) {
        UUID uuid = player.getUniqueId();
        navigationHistory.computeIfAbsent(uuid, k -> new Stack<>()).push(menuId);
        openMenus.put(uuid, menuId);

        plugin.getLogger().info("Меню отслежено: " + player.getName() + " открыл " + menuId);
    }

    public boolean goBack(Player player) {
        UUID uuid = player.getUniqueId();
        Stack<String> history = navigationHistory.get(uuid);

        plugin.getLogger().info("goBack вызван для игрока: " + player.getName() + ", история: " + history);

        if (history == null || history.size() < 2) {
            plugin.getLogger().info("История пуста, открываю главное меню");
            openMainMenu(player);
            return true;
        }

        history.pop(); // Удаляем текущее меню
        String previousMenu = history.peek(); // Смотрим предыдущее

        plugin.getLogger().info("Возврат к предыдущему меню: " + previousMenu);
        return navigateToMenu(player, previousMenu);
    }

    private boolean navigateToMenu(Player player, String menuId) {
        plugin.getLogger().info("navigateToMenu: " + player.getName() + " -> " + menuId);

        if (menuId == null) {
            openMainMenu(player);
            return true;
        }

        if (menuId.equals("main")) {
            openMainMenu(player);
        } else if (menuId.equals("skills")) {
            openSkillsMenu(player);
        } else if (menuId.startsWith("skill_")) {
            String skillType = menuId.substring(6);
            openSkillLevelMenu(player, skillType, 0);
        } else if (menuId.equals("collections_main")) {
            openCollectionMainMenu(player);
        } else if (menuId.startsWith("collection_")) {
            String collectionType = menuId.substring(11);
            switch (collectionType) {
                case "mining":
                    openMiningCollection(player);
                    break;
                case "fishing":
                    openFishingCollection(player);
                    break;
                default:
                    openCollectionMainMenu(player);
                    break;
            }
        } else if (menuId.equals("recipes")) {
            openRecipesMenu(player);
        } else {
            openMainMenu(player);
        }
        return true;
    }

    // ========== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ==========

    public String getCurrentMenu(Player player) {
        return openMenus.get(player.getUniqueId());
    }

    public void closeMenu(Player player) {
        UUID uuid = player.getUniqueId();
        player.closeInventory();
        openMenus.remove(uuid);
        navigationHistory.remove(uuid);

        plugin.getLogger().info("Меню закрыто для игрока: " + player.getName());
    }

    public void clearPlayerData(Player player) {
        UUID uuid = player.getUniqueId();
        openMenus.remove(uuid);
        navigationHistory.remove(uuid);
    }

    public void shutdown() {
        openMenus.clear();
        navigationHistory.clear();
        plugin.getLogger().info("MenuManager выключен");
    }

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("open_menus", openMenus.size());
        stats.put("navigation_history", navigationHistory.size());
        return stats;
    }
}