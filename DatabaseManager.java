package com.example.integrated.managers;

import com.example.integrated.IntegratedPlugin;
import com.example.integrated.data.PlayerData;
import com.example.integrated.data.PlayerSkills;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public class DatabaseManager {

    private final IntegratedPlugin plugin;
    private final Map<UUID, PlayerData> playerDataCache;
    private final File dataFolder;
    private int saveTaskId;

    public DatabaseManager(IntegratedPlugin plugin) {
        this.plugin = plugin;
        this.playerDataCache = new ConcurrentHashMap<>();
        this.dataFolder = new File(plugin.getDataFolder(), "player-data");

        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }

        startAutoSave();
    }

    public PlayerData getPlayerData(UUID uuid) {
        return playerDataCache.computeIfAbsent(uuid, k -> {
            PlayerData data = loadPlayerData(uuid);
            if (data == null) {
                data = new PlayerData(uuid);
                Player player = Bukkit.getPlayer(uuid);
                if (player != null) {
                    data.setPlayerName(player.getName());
                }
            }
            return data;
        });
    }

    public PlayerData getPlayerData(Player player) {
        PlayerData data = getPlayerData(player.getUniqueId());
        data.setPlayerName(player.getName());
        data.setLastJoin(System.currentTimeMillis());
        return data;
    }

    private PlayerData loadPlayerData(UUID uuid) {
        File playerFile = getPlayerFile(uuid);
        if (!playerFile.exists()) return null;

        try {
            YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);
            PlayerData data = new PlayerData(uuid);

            data.setPlayerName(config.getString("info.name", ""));
            data.setFirstJoin(config.getLong("info.first-join", System.currentTimeMillis()));
            data.setLastJoin(config.getLong("info.last-join", System.currentTimeMillis()));
            data.setPlayTime(config.getInt("info.play-time", 0));

            loadCollectionData(config, data, "mining");
            loadCollectionData(config, data, "fishing");
            loadCollectionData(config, data, "farming");
            loadCollectionData(config, data, "woodcutting");
            loadCollectionData(config, data, "hunting");

            if (config.contains("skills")) {
                Map<String, Object> skillsData = new HashMap<>();
                ConfigurationSection skillsSection = config.getConfigurationSection("skills");
                if (skillsSection != null) {
                    for (String key : skillsSection.getKeys(true)) {
                        skillsData.put(key, skillsSection.get(key));
                    }
                }
                data.setSkills(PlayerSkills.deserialize(skillsData));
            }

            return data;

        } catch (Exception e) {
            plugin.getLogger().severe("Ошибка загрузки данных игрока " + uuid + ": " + e.getMessage());
            return null;
        }
    }

    private void loadCollectionData(YamlConfiguration config, PlayerData data, String type) {
        String path = "collections." + type;
        if (!config.contains(path)) return;

        ConfigurationSection section = config.getConfigurationSection(path);
        if (section == null) return;

        Map<Material, Integer> collectionData = new HashMap<>();

        for (String key : section.getKeys(false)) {
            try {
                Material material = Material.valueOf(key);
                int amount = section.getInt(key);
                if (amount > 0) {
                    collectionData.put(material, amount);
                }
            } catch (IllegalArgumentException ignored) {}
        }

        switch (type) {
            case "mining": data.setMiningCollectionData(collectionData); break;
            case "fishing": data.setFishingCollectionData(collectionData); break;
            case "farming": data.setFarmingCollectionData(collectionData); break;
            case "woodcutting": data.setWoodcuttingCollectionData(collectionData); break;
            case "hunting": data.setHuntingCollectionData(collectionData); break;
        }
    }

    public void savePlayerData(UUID uuid) {
        PlayerData data = playerDataCache.get(uuid);
        if (data == null) return;

        CompletableFuture.runAsync(() -> {
            try {
                File playerFile = getPlayerFile(uuid);
                YamlConfiguration config = new YamlConfiguration();

                config.set("info.name", data.getPlayerName());
                config.set("info.first-join", data.getFirstJoin());
                config.set("info.last-join", data.getLastJoin());
                config.set("info.play-time", data.getPlayTime());

                saveCollectionData(config, "mining", data.getMiningCollectionData());
                saveCollectionData(config, "fishing", data.getFishingCollectionData());
                saveCollectionData(config, "farming", data.getFarmingCollectionData());
                saveCollectionData(config, "woodcutting", data.getWoodcuttingCollectionData());
                saveCollectionData(config, "hunting", data.getHuntingCollectionData());

                Map<String, Object> skillsData = data.getSkills().serialize();
                for (Map.Entry<String, Object> entry : skillsData.entrySet()) {
                    config.set("skills." + entry.getKey(), entry.getValue());
                }

                config.save(playerFile);

            } catch (IOException e) {
                plugin.getLogger().severe("Ошибка сохранения данных игрока " + uuid + ": " + e.getMessage());
            }
        });
    }

    private void saveCollectionData(YamlConfiguration config, String type, Map<Material, Integer> data) {
        String path = "collections." + type;
        for (Map.Entry<Material, Integer> entry : data.entrySet()) {
            if (entry.getValue() > 0) {
                config.set(path + "." + entry.getKey().name(), entry.getValue());
            }
        }
    }

    public void saveAllData() {
        for (UUID uuid : playerDataCache.keySet()) {
            savePlayerData(uuid);
        }
    }

    public void unloadPlayerData(UUID uuid) {
        PlayerData data = playerDataCache.remove(uuid);
        if (data != null) {
            savePlayerData(uuid);
        }
    }

    public void loadAllOnlinePlayers() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            getPlayerData(player);
        }
    }

    private File getPlayerFile(UUID uuid) {
        return new File(dataFolder, uuid.toString() + ".yml");
    }

    private void startAutoSave() {
        int interval = plugin.getConfig().getInt("settings.auto-save", 5) * 60 * 20;
        if (interval <= 0) return;

        this.saveTaskId = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, () -> {
            saveAllData();
        }, interval, interval).getTaskId();
    }

    public void shutdown() {
        if (saveTaskId != 0) {
            Bukkit.getScheduler().cancelTask(saveTaskId);
        }
        saveAllData();
        playerDataCache.clear();
    }

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("cache_size", playerDataCache.size());
        return stats;
    }
}