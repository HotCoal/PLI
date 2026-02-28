package com.example.integrated.managers;

import com.example.integrated.IntegratedPlugin;
import com.example.integrated.data.PlayerData;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.*;

public class CollectionManager {

    private final IntegratedPlugin plugin;
    private final Map<UUID, Long> lastCollectionTime = new HashMap<>();

    public CollectionManager(IntegratedPlugin plugin) {
        this.plugin = plugin;
    }

    public void handleBlockBreak(Player player, Material material, int amount) {
        if (amount <= 0) return;
        if (isSpamming(player)) return;

        PlayerData data = plugin.getDatabaseManager().getPlayerData(player);
        data.addMiningCollectionAmount(material, amount);

        checkMilestones(player, "mining", data.getMiningCollectionAmount(material));
    }

    public void handleFishCatch(Player player, Material material, int amount) {
        if (amount <= 0) return;
        if (isSpamming(player)) return;

        PlayerData data = plugin.getDatabaseManager().getPlayerData(player);
        data.addFishingCollectionAmount(material, amount);

        checkMilestones(player, "fishing", data.getFishingCollectionAmount(material));
    }

    public void handleFarmingHarvest(Player player, Material material, int amount) {
        if (amount <= 0) return;
        if (isSpamming(player)) return;

        PlayerData data = plugin.getDatabaseManager().getPlayerData(player);
        data.addFarmingCollectionAmount(material, amount);

        checkMilestones(player, "farming", data.getFarmingCollectionAmount(material));
    }

    public void handleWoodcutting(Player player, Material material, int amount) {
        if (amount <= 0) return;
        if (isSpamming(player)) return;

        PlayerData data = plugin.getDatabaseManager().getPlayerData(player);
        data.addWoodcuttingCollectionAmount(material, amount);

        checkMilestones(player, "woodcutting", data.getWoodcuttingCollectionAmount(material));
    }

    public void handleHuntingKill(Player player, Material material, int amount) {
        if (amount <= 0) return;
        if (isSpamming(player)) return;

        PlayerData data = plugin.getDatabaseManager().getPlayerData(player);
        data.addHuntingCollectionAmount(material, amount);

        checkMilestones(player, "hunting", data.getHuntingCollectionAmount(material));
    }

    private void checkMilestones(Player player, String type, int amount) {
        int[] thresholds = {10, 50, 100, 250, 500, 1000, 2500, 5000, 10000};

        for (int threshold : thresholds) {
            if (amount == threshold) {
                player.sendMessage("§6✦ Достижение в коллекции " + type + "! (" + threshold + ")");
                player.playSound(player.getLocation(),
                        org.bukkit.Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.8f, 1.2f);
            }
        }
    }

    private boolean isSpamming(Player player) {
        UUID uuid = player.getUniqueId();
        long currentTime = System.currentTimeMillis();

        if (lastCollectionTime.containsKey(uuid)) {
            long lastTime = lastCollectionTime.get(uuid);
            if (currentTime - lastTime < 50) {
                return true;
            }
        }

        lastCollectionTime.put(uuid, currentTime);
        return false;
    }

    public boolean hasMiningCollection(Material material) {
        return material.name().contains("ORE") ||
                material == Material.COAL ||
                material == Material.RAW_IRON ||
                material == Material.RAW_GOLD ||
                material == Material.RAW_COPPER ||
                material == Material.IRON_INGOT ||
                material == Material.GOLD_INGOT ||
                material == Material.COPPER_INGOT ||
                material == Material.DIAMOND ||
                material == Material.EMERALD ||
                material == Material.LAPIS_LAZULI ||
                material == Material.REDSTONE ||
                material == Material.QUARTZ;
    }

    public boolean hasFishingCollection(Material material) {
        return material == Material.COD ||
                material == Material.SALMON ||
                material == Material.TROPICAL_FISH ||
                material == Material.PUFFERFISH ||
                material == Material.NAME_TAG ||
                material == Material.SADDLE ||
                material == Material.NAUTILUS_SHELL;
    }

    public boolean hasFarmingCollection(Material material) {
        return material == Material.WHEAT ||
                material == Material.CARROT ||
                material == Material.POTATO ||
                material == Material.BEETROOT ||
                material == Material.MELON_SLICE ||
                material == Material.PUMPKIN ||
                material == Material.SUGAR_CANE ||
                material == Material.BAMBOO;
    }

    public boolean hasWoodcuttingCollection(Material material) {
        return material.name().contains("LOG") ||
                material.name().contains("STEM") ||
                material.name().contains("WOOD") ||
                material == Material.OAK_PLANKS ||
                material == Material.SPRUCE_PLANKS ||
                material == Material.BIRCH_PLANKS ||
                material == Material.JUNGLE_PLANKS;
    }

    public boolean hasHuntingCollection(Material material) {
        return material == Material.ROTTEN_FLESH ||
                material == Material.BONE ||
                material == Material.STRING ||
                material == Material.SPIDER_EYE ||
                material == Material.GUNPOWDER ||
                material == Material.ENDER_PEARL ||
                material == Material.BLAZE_ROD ||
                material == Material.GHAST_TEAR;
    }

    public void shutdown() {
        lastCollectionTime.clear();
    }
}