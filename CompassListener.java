package com.example.integrated.listeners;

import com.example.integrated.IntegratedPlugin;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class CompassListener implements Listener {

    private final IntegratedPlugin plugin;
    private static final String COMPASS_KEY = "integrated_compass";

    public CompassListener(IntegratedPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            giveCompass(event.getPlayer());
        }, 10L);
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            giveCompass(event.getPlayer());
        }, 5L);
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (item != null && isIntegratedCompass(item)) {
            if (event.getAction() == Action.RIGHT_CLICK_AIR ||
                    event.getAction() == Action.RIGHT_CLICK_BLOCK) {
                event.setCancelled(true);
                plugin.getMenuManager().openMainMenu(player);
            }
        }
    }

    @EventHandler
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        if (isIntegratedCompass(event.getItemDrop().getItemStack())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerSwapHandItems(PlayerSwapHandItemsEvent event) {
        if (isIntegratedCompass(event.getOffHandItem()) ||
                isIntegratedCompass(event.getMainHandItem())) {
            event.setCancelled(true);
        }
    }

    public void giveCompass(Player player) {
        if (hasIntegratedCompass(player)) return;

        ItemStack compass = new ItemStack(Material.COMPASS);
        ItemMeta meta = compass.getItemMeta();

        if (meta != null) {
            meta.setDisplayName("§6§lМеню");
            meta.setLore(java.util.Arrays.asList(
                    "§7ПКМ - открыть главное меню"
            ));

            meta.getPersistentDataContainer().set(
                    new org.bukkit.NamespacedKey(plugin, COMPASS_KEY),
                    PersistentDataType.BOOLEAN, true
            );

            compass.setItemMeta(meta);
        }

        player.getInventory().setItem(8, compass);
    }

    private boolean hasIntegratedCompass(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (isIntegratedCompass(item)) return true;
        }
        return false;
    }

    private boolean isIntegratedCompass(ItemStack item) {
        if (item == null || item.getType() != Material.COMPASS || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;

        return meta.getPersistentDataContainer().has(
                new org.bukkit.NamespacedKey(plugin, COMPASS_KEY),
                PersistentDataType.BOOLEAN
        );
    }

    public void refreshAllCompasses() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            giveCompass(player);
        }
    }
}