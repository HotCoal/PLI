package com.example.integrated.listeners;

import com.example.integrated.IntegratedPlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public class MenuListener implements Listener {

    private final IntegratedPlugin plugin;

    public MenuListener(IntegratedPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;

        String title = event.getView().getTitle();

        if (isOurMenu(title)) {
            event.setCancelled(true);

            if (event.getCurrentItem() == null) return;

            Player player = (Player) event.getWhoClicked();

            if (title.contains("Главное меню")) {
                handleMainMenuClick(player, event.getSlot());
            } else if (title.contains("Коллекции")) {
                handleCollectionMenuClick(player, event.getSlot(), title);
            } else if (title.contains("Навыки") && !title.contains("Уровень")) {
                handleSkillsMenuClick(player, event.getSlot());
            }
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (isOurMenu(event.getView().getTitle())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (isOurMenu(event.getView().getTitle())) {
            // Очистка данных при закрытии
        }
    }

    private boolean isOurMenu(String title) {
        return title.contains("Главное меню") ||
                title.contains("Навыки") ||
                title.contains("Коллекции") ||
                title.contains("Меню спавна");
    }

    private void handleMainMenuClick(Player player, int slot) {
        switch (slot) {
            case 11:
                plugin.getMenuManager().openSkillsMenu(player);
                break;
            case 13:
                plugin.getMenuManager().openCollectionMainMenu(player);
                break;
            case 15:
                if (plugin.getMobSpawnManager() != null) {
                    player.performCommand("spawnmob");
                }
                break;
            case 22:
                player.closeInventory();
                break;
        }
    }

    private void handleCollectionMenuClick(Player player, int slot, String title) {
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
                plugin.getMenuManager().openMainMenu(player);
                break;
        }
    }

    private void handleSkillsMenuClick(Player player, int slot) {
        switch (slot) {
            case 11:
                plugin.getMenuManager().openSkillLevelMenu(player, "combat", 0);
                break;
            case 13:
                plugin.getMenuManager().openSkillLevelMenu(player, "mining", 0);
                break;
            case 15:
                plugin.getMenuManager().openSkillLevelMenu(player, "woodcutting", 0);
                break;
            case 22:
                plugin.getMenuManager().openMainMenu(player);
                break;
        }
    }
}