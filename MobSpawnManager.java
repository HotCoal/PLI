package com.example.integrated.managers;

import com.example.integrated.IntegratedPlugin;
import com.example.integrated.entities.CustomEntityRegistry;
import com.example.integrated.entities.ELocator;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class MobSpawnManager {

    private final IntegratedPlugin plugin;
    private final Map<UUID, MobData> activeMobs = new ConcurrentHashMap<>();
    private final Map<String, Long> chunkSpawnCooldown = new HashMap<>();

    private BukkitTask naturalSpawnTask;
    private boolean naturalSpawnEnabled;
    private int maxMobsPerWorld;

    public MobSpawnManager(IntegratedPlugin plugin) {
        this.plugin = plugin;
        loadConfig();
        startSpawnTasks();
    }

    private void loadConfig() {
        this.maxMobsPerWorld = plugin.getConfig().getInt("mobs.spawn.max-per-world", 50);
        this.naturalSpawnEnabled = plugin.getConfig().getBoolean("mobs.spawn.natural-spawn", true);
    }

    private void startSpawnTasks() {
        if (naturalSpawnEnabled) {
            this.naturalSpawnTask = new BukkitRunnable() {
                @Override
                public void run() {
                    handleNaturalSpawn();
                }
            }.runTaskTimer(plugin, 200L, 200L);
        }
    }

    private void handleNaturalSpawn() {
        for (World world : plugin.getServer().getWorlds()) {
            if (!isSpawnAllowedInWorld(world)) continue;

            int mobsInWorld = getActiveMobCount(world);
            if (mobsInWorld >= maxMobsPerWorld) continue;

            for (Player player : world.getPlayers()) {
                if (Math.random() < 0.01) {
                    trySpawnMobNearPlayer(player);
                }
            }
        }
    }

    private void trySpawnMobNearPlayer(Player player) {
        String[] mobTypes = {"ghoul", "skinwalker"};
        String mobType = mobTypes[new Random().nextInt(mobTypes.length)];

        Location spawnLoc = ELocator.findSpawnLocation(player, mobType).getLocation();
        if (spawnLoc == null) return;

        String chunkKey = getChunkKey(spawnLoc);
        if (chunkSpawnCooldown.containsKey(chunkKey)) {
            long lastSpawn = chunkSpawnCooldown.get(chunkKey);
            if (System.currentTimeMillis() - lastSpawn < 60000) return;
        }

        int level = selectRandomLevel();
        boolean spawned = spawnMob(mobType, spawnLoc, level);

        if (spawned) {
            chunkSpawnCooldown.put(chunkKey, System.currentTimeMillis());
        }
    }

    public boolean spawnMob(String mobType, Location location, int level) {
        boolean spawned = CustomEntityRegistry.spawnCustomMob(mobType, location, level);

        if (spawned && CustomEntityRegistry.getActiveMobCount() > 0) {
            // Моб уже зарегистрирован в CustomEntityRegistry
        }

        return spawned;
    }

    public boolean spawnMob(String mobType, Location location) {
        return spawnMob(mobType, location, 1);
    }

    private int selectRandomLevel() {
        double random = Math.random();
        if (random < 0.6) return 1;
        if (random < 0.85) return 2;
        return 3;
    }

    private boolean isSpawnAllowedInWorld(World world) {
        List<String> allowedWorlds = plugin.getConfig().getStringList("mobs.spawn.worlds");
        return allowedWorlds.isEmpty() || allowedWorlds.contains(world.getName());
    }

    private String getChunkKey(Location location) {
        return location.getWorld().getName() + "_" +
                location.getChunk().getX() + "_" +
                location.getChunk().getZ();
    }

    public int getActiveMobCount() {
        return CustomEntityRegistry.getActiveMobCount();
    }

    public int getActiveMobCount(World world) {
        // Упрощенная реализация
        return 0;
    }

    public int getActiveMobCount(String mobType) {
        return CustomEntityRegistry.getActiveMobCount(mobType);
    }

    public boolean spawnMobCommand(Player player, String mobType, int level, int amount) {
        if (!player.hasPermission("integrated.mobs.spawn")) {
            player.sendMessage("§cУ вас нет прав для спавна мобов!");
            return false;
        }

        int spawned = 0;
        for (int i = 0; i < amount; i++) {
            Location spawnLoc = player.getLocation();
            if (spawnMob(mobType, spawnLoc, level)) {
                spawned++;
            }
        }

        player.sendMessage("§aЗаспавнено " + spawned + " мобов типа " + mobType);
        return spawned > 0;
    }

    public void showMobInfo(Player player) {
        player.sendMessage("§6=== Информация о мобах ===");
        player.sendMessage("§7- ghoul: Вурдалак");
        player.sendMessage("§7- skinwalker: Скинвокер");
    }

    public void removeAllMobs() {
        CustomEntityRegistry.removeAllCustomMobs();
    }

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("active_mobs", getActiveMobCount());
        return stats;
    }

    public void shutdown() {
        if (naturalSpawnTask != null) {
            naturalSpawnTask.cancel();
        }
        removeAllMobs();
        chunkSpawnCooldown.clear();
    }

    public void reload() {
        loadConfig();
    }

    private static class MobData {
        private final UUID uuid;
        private final String type;
        private final int level;

        MobData(UUID uuid, String type, int level) {
            this.uuid = uuid;
            this.type = type;
            this.level = level;
        }
    }
}