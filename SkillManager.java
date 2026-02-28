package com.example.integrated.managers;

import com.example.integrated.IntegratedPlugin;
import com.example.integrated.data.PlayerData;
import com.example.integrated.data.PlayerSkills;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SkillManager {

    private final IntegratedPlugin plugin;
    private final Map<UUID, PlayerSkills> playerSkillsCache;
    private final Map<UUID, Long> lastActionTime;
    private final Map<UUID, Map<String, Integer>> pendingXP;

    private File dataFile;
    private YamlConfiguration dataConfig;

    private int maxLevel;
    private int baseXP;
    private String xpFormula;

    public SkillManager(IntegratedPlugin plugin) {
        this.plugin = plugin;
        this.playerSkillsCache = new ConcurrentHashMap<>();
        this.lastActionTime = new HashMap<>();
        this.pendingXP = new HashMap<>();

        loadConfig();
        loadDataFile();
    }

    private void loadConfig() {
        this.maxLevel = plugin.getConfig().getInt("skills.max-level", 100);
        this.baseXP = plugin.getConfig().getInt("skills.base-xp", 100);
        this.xpFormula = plugin.getConfig().getString("skills.xp-formula", "linear");
    }

    private void loadDataFile() {
        this.dataFile = new File(plugin.getDataFolder(), "playerdata.yml");

        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Ошибка создания playerdata.yml: " + e.getMessage());
            }
        }

        this.dataConfig = YamlConfiguration.loadConfiguration(dataFile);
    }

    public PlayerSkills getPlayerSkills(Player player) {
        return getPlayerSkills(player.getUniqueId());
    }

    public PlayerSkills getPlayerSkills(UUID uuid) {
        return playerSkillsCache.computeIfAbsent(uuid, k -> {
            PlayerData data = plugin.getDatabaseManager().getPlayerData(uuid);
            if (data != null && data.getSkills() != null) {
                return data.getSkills();
            }
            return loadPlayerSkillsFromFile(uuid);
        });
    }

    private PlayerSkills loadPlayerSkillsFromFile(UUID uuid) {
        String path = uuid.toString();

        if (!dataConfig.contains(path)) {
            return new PlayerSkills();
        }

        PlayerSkills skills = new PlayerSkills();

        skills.setCombatLevel(dataConfig.getInt(path + ".combat", 1));
        skills.setCombatXP(dataConfig.getInt(path + ".combat-xp", 0));
        skills.setMiningLevel(dataConfig.getInt(path + ".mining", 1));
        skills.setMiningXP(dataConfig.getInt(path + ".mining-xp", 0));
        skills.setWoodcuttingLevel(dataConfig.getInt(path + ".woodcutting", 1));
        skills.setWoodcuttingXP(dataConfig.getInt(path + ".woodcutting-xp", 0));
        skills.setFarmingLevel(dataConfig.getInt(path + ".farming", 1));
        skills.setFarmingXP(dataConfig.getInt(path + ".farming-xp", 0));
        skills.setFishingLevel(dataConfig.getInt(path + ".fishing", 1));
        skills.setFishingXP(dataConfig.getInt(path + ".fishing-xp", 0));
        skills.setEnchantingLevel(dataConfig.getInt(path + ".enchanting", 1));
        skills.setEnchantingXP(dataConfig.getInt(path + ".enchanting-xp", 0));

        return skills;
    }

    public boolean addCombatXP(Player player, int amount) {
        if (amount <= 0) return false;

        PlayerSkills skills = getPlayerSkills(player);
        int currentXP = skills.getCombatXP();
        int currentLevel = skills.getCombatLevel();

        int newXP = currentXP + amount;
        int newLevel = calculateLevel(newXP);

        if (newLevel > maxLevel) {
            newLevel = maxLevel;
            newXP = getXPForLevel(maxLevel);
        }

        skills.setCombatLevel(newLevel);
        skills.setCombatXP(newXP);

        if (newLevel > currentLevel) {
            onLevelUp(player, "combat", newLevel);
            return true;
        }

        addToPending(player, "combat", amount);
        return false;
    }

    public boolean addMiningXP(Player player, int amount) {
        if (amount <= 0) return false;

        PlayerSkills skills = getPlayerSkills(player);
        int currentXP = skills.getMiningXP();
        int currentLevel = skills.getMiningLevel();

        int newXP = currentXP + amount;
        int newLevel = calculateLevel(newXP);

        if (newLevel > maxLevel) {
            newLevel = maxLevel;
            newXP = getXPForLevel(maxLevel);
        }

        skills.setMiningLevel(newLevel);
        skills.setMiningXP(newXP);

        if (newLevel > currentLevel) {
            onLevelUp(player, "mining", newLevel);
            return true;
        }

        addToPending(player, "mining", amount);
        return false;
    }

    public boolean addWoodcuttingXP(Player player, int amount) {
        if (amount <= 0) return false;

        PlayerSkills skills = getPlayerSkills(player);
        int currentXP = skills.getWoodcuttingXP();
        int currentLevel = skills.getWoodcuttingLevel();

        int newXP = currentXP + amount;
        int newLevel = calculateLevel(newXP);

        if (newLevel > maxLevel) {
            newLevel = maxLevel;
            newXP = getXPForLevel(maxLevel);
        }

        skills.setWoodcuttingLevel(newLevel);
        skills.setWoodcuttingXP(newXP);

        if (newLevel > currentLevel) {
            onLevelUp(player, "woodcutting", newLevel);
            return true;
        }

        addToPending(player, "woodcutting", amount);
        return false;
    }

    public boolean addFarmingXP(Player player, int amount) {
        if (amount <= 0) return false;

        PlayerSkills skills = getPlayerSkills(player);
        int currentXP = skills.getFarmingXP();
        int currentLevel = skills.getFarmingLevel();

        int newXP = currentXP + amount;
        int newLevel = calculateLevel(newXP);

        if (newLevel > maxLevel) {
            newLevel = maxLevel;
            newXP = getXPForLevel(maxLevel);
        }

        skills.setFarmingLevel(newLevel);
        skills.setFarmingXP(newXP);

        if (newLevel > currentLevel) {
            onLevelUp(player, "farming", newLevel);
            return true;
        }

        addToPending(player, "farming", amount);
        return false;
    }

    public boolean addFishingXP(Player player, int amount) {
        if (amount <= 0) return false;

        PlayerSkills skills = getPlayerSkills(player);
        int currentXP = skills.getFishingXP();
        int currentLevel = skills.getFishingLevel();

        int newXP = currentXP + amount;
        int newLevel = calculateLevel(newXP);

        if (newLevel > maxLevel) {
            newLevel = maxLevel;
            newXP = getXPForLevel(maxLevel);
        }

        skills.setFishingLevel(newLevel);
        skills.setFishingXP(newXP);

        if (newLevel > currentLevel) {
            onLevelUp(player, "fishing", newLevel);
            return true;
        }

        addToPending(player, "fishing", amount);
        return false;
    }

    public boolean addEnchantingXP(Player player, int amount) {
        if (amount <= 0) return false;

        PlayerSkills skills = getPlayerSkills(player);
        int currentXP = skills.getEnchantingXP();
        int currentLevel = skills.getEnchantingLevel();

        int newXP = currentXP + amount;
        int newLevel = calculateLevel(newXP);

        if (newLevel > maxLevel) {
            newLevel = maxLevel;
            newXP = getXPForLevel(maxLevel);
        }

        skills.setEnchantingLevel(newLevel);
        skills.setEnchantingXP(newXP);

        if (newLevel > currentLevel) {
            onLevelUp(player, "enchanting", newLevel);
            return true;
        }

        addToPending(player, "enchanting", amount);
        return false;
    }

    private void addToPending(Player player, String skillType, int amount) {
        UUID uuid = player.getUniqueId();
        pendingXP.computeIfAbsent(uuid, k -> new HashMap<>());
        Map<String, Integer> playerPending = pendingXP.get(uuid);
        playerPending.put(skillType, playerPending.getOrDefault(skillType, 0) + amount);
    }

    private int calculateLevel(int xp) {
        if ("linear".equals(xpFormula)) {
            return Math.min(xp / baseXP + 1, maxLevel);
        }
        return Math.min(xp / baseXP + 1, maxLevel);
    }

    public int getXPForNextLevel(int currentLevel) {
        if (currentLevel >= maxLevel) return -1;
        return currentLevel * baseXP;
    }

    public int getXPForLevel(int level) {
        if (level <= 1) return 0;
        return (level - 1) * baseXP;
    }

    private void onLevelUp(Player player, String skillType, int newLevel) {
        String displayName = getSkillDisplayName(skillType);

        player.sendMessage("§a⚡ Уровень " + displayName + " повышен! (Теперь " + newLevel + " уровень)");
        player.playSound(player.getLocation(),
                org.bukkit.Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.2f);
        player.spawnParticle(org.bukkit.Particle.TOTEM_OF_UNDYING,
                player.getLocation().add(0, 1, 0), 50, 0.5, 0.5, 0.5, 0.5);

        if (newLevel % 25 == 0) {
            Bukkit.broadcastMessage("§6✦ Игрок " + player.getName() +
                    " достиг " + newLevel + " уровня в навыке " + displayName + "!");
        }
    }

    public double getProgressToNextLevel(Player player, String skillType) {
        PlayerSkills skills = getPlayerSkills(player);
        int currentLevel = skills.getSkillLevel(skillType);
        int currentXP = skills.getSkillXp(skillType);

        if (currentLevel >= maxLevel) return 1.0;

        int xpForCurrentLevel = getXPForLevel(currentLevel);
        int xpForNextLevel = getXPForLevel(currentLevel + 1);

        return (double)(currentXP - xpForCurrentLevel) / (xpForNextLevel - xpForCurrentLevel);
    }

    public void savePlayerData() {
        for (UUID uuid : playerSkillsCache.keySet()) {
            PlayerData data = plugin.getDatabaseManager().getPlayerData(uuid);
            if (data != null) {
                data.setSkills(playerSkillsCache.get(uuid));
            }
        }

        saveToFile();
    }

    private void saveToFile() {
        for (Map.Entry<UUID, PlayerSkills> entry : playerSkillsCache.entrySet()) {
            String path = entry.getKey().toString();
            PlayerSkills skills = entry.getValue();

            dataConfig.set(path + ".combat", skills.getCombatLevel());
            dataConfig.set(path + ".combat-xp", skills.getCombatXP());
            dataConfig.set(path + ".mining", skills.getMiningLevel());
            dataConfig.set(path + ".mining-xp", skills.getMiningXP());
            dataConfig.set(path + ".woodcutting", skills.getWoodcuttingLevel());
            dataConfig.set(path + ".woodcutting-xp", skills.getWoodcuttingXP());
            dataConfig.set(path + ".farming", skills.getFarmingLevel());
            dataConfig.set(path + ".farming-xp", skills.getFarmingXP());
            dataConfig.set(path + ".fishing", skills.getFishingLevel());
            dataConfig.set(path + ".fishing-xp", skills.getFishingXP());
            dataConfig.set(path + ".enchanting", skills.getEnchantingLevel());
            dataConfig.set(path + ".enchanting-xp", skills.getEnchantingXP());
        }

        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Ошибка сохранения playerdata.yml: " + e.getMessage());
        }
    }

    public void loadAllPlayerData() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            getPlayerSkills(player);
        }
    }

    private String getSkillDisplayName(String skillType) {
        switch (skillType) {
            case "combat": return "Бой";
            case "mining": return "Шахтерство";
            case "woodcutting": return "Рубка";
            case "farming": return "Фермерство";
            case "fishing": return "Рыбалка";
            case "enchanting": return "Чародейство";
            default: return skillType;
        }
    }

    public void applyPendingXP() {
        for (UUID uuid : pendingXP.keySet()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player == null || !player.isOnline()) continue;

            Map<String, Integer> playerPending = pendingXP.get(uuid);
            for (Map.Entry<String, Integer> entry : playerPending.entrySet()) {
                int amount = entry.getValue();
                if (amount > 0) {
                    switch (entry.getKey()) {
                        case "combat": addCombatXP(player, amount); break;
                        case "mining": addMiningXP(player, amount); break;
                        case "woodcutting": addWoodcuttingXP(player, amount); break;
                        case "farming": addFarmingXP(player, amount); break;
                        case "fishing": addFishingXP(player, amount); break;
                        case "enchanting": addEnchantingXP(player, amount); break;
                    }
                }
            }
        }
        pendingXP.clear();
    }

    public void clearPlayerData(Player player) {
        UUID uuid = player.getUniqueId();
        playerSkillsCache.remove(uuid);
        lastActionTime.remove(uuid);
        pendingXP.remove(uuid);
    }

    public void shutdown() {
        applyPendingXP();
        savePlayerData();
        playerSkillsCache.clear();
        lastActionTime.clear();
        pendingXP.clear();
    }

    public void reload() {
        loadConfig();
    }

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("cached_players", playerSkillsCache.size());
        return stats;
    }
}