package com.example.integrated.entities;

import com.example.integrated.IntegratedPlugin;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CustomEntityRegistry {

    private static final IntegratedPlugin plugin = IntegratedPlugin.getInstance();
    private static final Map<UUID, GhoulEntity> ghouls = new HashMap<>();
    private static final Map<UUID, Skinwalker> skinwalkers = new HashMap<>();

    public static final NamespacedKey GHOUL_KEY = new NamespacedKey(plugin, "ghoul");
    public static final NamespacedKey SKINWALKER_KEY = new NamespacedKey(plugin, "skinwalker");

    public static void registerEntities() {
        plugin.getLogger().info("✓ Кастомные сущности готовы к использованию");
    }

    public static boolean spawnGhoul(Location location, int level) {
        try {
            GhoulEntity ghoul = GhoulEntity.spawn(location, level);
            if (ghoul != null) {
                ghouls.put(ghoul.getMobUUID(), ghoul);
                return true;
            }
            return false;
        } catch (Exception e) {
            plugin.getLogger().severe("Ошибка при спавне Ghoul: " + e.getMessage());
            return false;
        }
    }

    public static boolean spawnGhoul(Location location) {
        return spawnGhoul(location, 1);
    }

    public static boolean spawnSkinwalker(Location location, int level) {
        try {
            Skinwalker skinwalker = Skinwalker.spawn(location, level);
            if (skinwalker != null) {
                skinwalkers.put(skinwalker.getMobUUID(), skinwalker);
                return true;
            }
            return false;
        } catch (Exception e) {
            plugin.getLogger().severe("Ошибка при спавне Skinwalker: " + e.getMessage());
            return false;
        }
    }

    public static boolean spawnSkinwalker(Location location) {
        return spawnSkinwalker(location, 1);
    }

    public static boolean spawnCustomMob(String mobName, Location location, int level) {
        switch (mobName.toLowerCase()) {
            case "ghoul": return spawnGhoul(location, level);
            case "skinwalker": return spawnSkinwalker(location, level);
            default: return false;
        }
    }

    public static boolean spawnCustomMob(String mobName, Location location) {
        return spawnCustomMob(mobName, location, 1);
    }

    public static boolean isCustomMob(org.bukkit.entity.Entity entity) {
        return entity.hasMetadata("custom_mob");
    }

    public static String getCustomMobType(org.bukkit.entity.Entity entity) {
        if (entity.hasMetadata("custom_mob")) {
            return entity.getMetadata("custom_mob").get(0).asString();
        }
        return null;
    }

    public static int getCustomMobLevel(org.bukkit.entity.Entity entity) {
        if (entity.hasMetadata("mob_level")) {
            return entity.getMetadata("mob_level").get(0).asInt();
        }
        return 1;
    }

    public static void removeAllCustomMobs() {
        for (GhoulEntity ghoul : ghouls.values()) {
            ghoul.remove();
        }
        for (Skinwalker skinwalker : skinwalkers.values()) {
            skinwalker.remove();
        }
        ghouls.clear();
        skinwalkers.clear();
        plugin.getLogger().info("Удалены все кастомные мобы");
    }

    public static int getActiveMobCount() {
        return ghouls.size() + skinwalkers.size();
    }

    public static int getActiveMobCount(String mobType) {
        switch (mobType.toLowerCase()) {
            case "ghoul": return ghouls.size();
            case "skinwalker": return skinwalkers.size();
            default: return 0;
        }
    }
}