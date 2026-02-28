package com.example.integrated.listeners;

import com.example.integrated.IntegratedPlugin;
import com.example.integrated.data.PlayerData;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;

public class CollectionListener implements Listener {
    private final IntegratedPlugin plugin;

    public CollectionListener(IntegratedPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getDatabaseManager().getPlayerData(player);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        plugin.getDatabaseManager().unloadPlayerData(player.getUniqueId());
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.isCancelled()) return;

        Player player = event.getPlayer();
        Block block = event.getBlock();
        Material blockType = block.getType();

        if (block.hasMetadata("player_placed")) return;

        if (isOre(blockType) || isStone(blockType)) {
            plugin.getCollectionManager().handleBlockBreak(player, blockType, 1);
        }
    }

    @EventHandler
    public void onPlayerFish(PlayerFishEvent event) {
        if (event.isCancelled()) return;

        if (event.getState() == PlayerFishEvent.State.CAUGHT_FISH) {
            if (event.getCaught() instanceof org.bukkit.entity.Item) {
                org.bukkit.entity.Item item = (org.bukkit.entity.Item) event.getCaught();
                Player player = event.getPlayer();
                Material itemType = item.getItemStack().getType();

                if (isFish(itemType)) {
                    plugin.getCollectionManager().handleFishCatch(player, itemType, 1);
                }
            }
        }
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getEntity().getKiller() == null) return;

        Player player = event.getEntity().getKiller();

        for (ItemStack drop : event.getDrops()) {
            Material itemType = drop.getType();
            if (isMobDrop(itemType)) {
                plugin.getCollectionManager().handleHuntingKill(player, itemType, drop.getAmount());
            }
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if (event.isCancelled()) return;
        event.getBlock().setMetadata("player_placed", new FixedMetadataValue(plugin, true));
    }

    private boolean isOre(Material material) {
        return material.name().contains("ORE") ||
                material == Material.ANCIENT_DEBRIS ||
                material == Material.DEEPSLATE;
    }

    private boolean isStone(Material material) {
        return material == Material.STONE ||
                material == Material.COBBLESTONE ||
                material == Material.ANDESITE ||
                material == Material.DIORITE ||
                material == Material.GRANITE;
    }

    private boolean isFish(Material material) {
        return material == Material.COD ||
                material == Material.SALMON ||
                material == Material.TROPICAL_FISH ||
                material == Material.PUFFERFISH;
    }

    private boolean isMobDrop(Material material) {
        return material == Material.ROTTEN_FLESH ||
                material == Material.BONE ||
                material == Material.STRING ||
                material == Material.SPIDER_EYE ||
                material == Material.GUNPOWDER ||
                material == Material.ENDER_PEARL ||
                material == Material.BLAZE_ROD ||
                material == Material.GHAST_TEAR;
    }
}