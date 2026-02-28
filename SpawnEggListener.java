package com.example.integrated.listeners;

import com.example.integrated.IntegratedPlugin;
import com.example.integrated.entities.CustomSpawnEgg;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class SpawnEggListener implements Listener {

    private final IntegratedPlugin plugin;

    public SpawnEggListener(IntegratedPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR &&
                event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (item != null && CustomSpawnEgg.isCustomSpawnEgg(item)) {
            event.setCancelled(true);

            Location spawnLoc = getSpawnLocation(player, event);

            if (spawnLoc == null) {
                player.sendMessage("§cНет места для спавна моба!");
                return;
            }

            // Исправлено: передаем ItemStack напрямую
            boolean success = CustomSpawnEgg.spawnMobFromEgg(item, spawnLoc);

            if (success) {
                player.sendMessage("§aМоб призван!");
                player.playSound(player.getLocation(),
                        org.bukkit.Sound.ENTITY_ENDER_EYE_DEATH, 0.8f, 1.2f);
            } else {
                player.sendMessage("§cНе удалось призвать моба!");
            }
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;

        String title = event.getView().getTitle();

        if (title.equals("§8Выберите яйцо призыва")) {
            CustomSpawnEgg.handleGUIClick(event);
        }
    }

    private Location getSpawnLocation(Player player, PlayerInteractEvent event) {
        if (event.getClickedBlock() != null) {
            Block clicked = event.getClickedBlock();
            BlockFace face = event.getBlockFace();
            return clicked.getRelative(face).getLocation().add(0.5, 0, 0.5);
        }

        Location eyeLoc = player.getEyeLocation();
        Location spawnLoc = eyeLoc.clone().add(eyeLoc.getDirection().multiply(3));

        if (isSafeSpawnLocation(spawnLoc)) {
            return spawnLoc;
        }

        return findSafeSpawnLocation(player);
    }

    private boolean isSafeSpawnLocation(Location loc) {
        if (!loc.clone().add(0, -1, 0).getBlock().getType().isSolid()) {
            return false;
        }

        if (!loc.getBlock().isPassable() ||
                !loc.clone().add(0, 1, 0).getBlock().isPassable()) {
            return false;
        }

        return true;
    }

    private Location findSafeSpawnLocation(Player player) {
        Location playerLoc = player.getLocation();

        for (int radius = 1; radius <= 5; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.abs(dx) != radius && Math.abs(dz) != radius) continue;

                    Location check = playerLoc.clone().add(dx, 0, dz);

                    for (int y = 0; y < 5; y++) {
                        Location test = check.clone().add(0, y, 0);
                        if (isSafeSpawnLocation(test)) {
                            return test;
                        }
                    }
                }
            }
        }

        return null;
    }
}