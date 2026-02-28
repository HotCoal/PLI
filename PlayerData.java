package com.example.integrated.data;

import org.bukkit.Material;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerData {
    private final UUID uuid;
    private String playerName;
    private long firstJoin;
    private long lastJoin;
    private int playTime;

    // Коллекции
    private final Map<Material, Integer> miningCollection;
    private final Map<Material, Integer> fishingCollection;
    private final Map<Material, Integer> farmingCollection;
    private final Map<Material, Integer> woodcuttingCollection;
    private final Map<Material, Integer> huntingCollection;

    // Уровни коллекций
    private final Map<String, Integer> collectionLevels;

    // Навыки
    private PlayerSkills skills;

    public PlayerData(UUID uuid) {
        this.uuid = uuid;
        this.playerName = "";
        this.firstJoin = System.currentTimeMillis();
        this.lastJoin = System.currentTimeMillis();
        this.playTime = 0;

        this.miningCollection = new HashMap<>();
        this.fishingCollection = new HashMap<>();
        this.farmingCollection = new HashMap<>();
        this.woodcuttingCollection = new HashMap<>();
        this.huntingCollection = new HashMap<>();

        this.collectionLevels = new HashMap<>();
        this.skills = new PlayerSkills();
    }

    // ========== ОСНОВНЫЕ ДАННЫЕ ==========

    public UUID getUuid() { return uuid; }

    public String getPlayerName() { return playerName; }
    public void setPlayerName(String playerName) { this.playerName = playerName; }

    public long getFirstJoin() { return firstJoin; }
    public void setFirstJoin(long firstJoin) { this.firstJoin = firstJoin; }

    public long getLastJoin() { return lastJoin; }
    public void setLastJoin(long lastJoin) { this.lastJoin = lastJoin; }

    public int getPlayTime() { return playTime; }
    public void setPlayTime(int playTime) { this.playTime = playTime; }
    public void addPlayTime(int minutes) { this.playTime += minutes; }

    // ========== КОЛЛЕКЦИИ ==========

    // Mining
    public int getMiningCollectionAmount(Material material) {
        return miningCollection.getOrDefault(material, 0);
    }
    public void addMiningCollectionAmount(Material material, int amount) {
        miningCollection.merge(material, amount, Integer::sum);
    }
    public Map<Material, Integer> getMiningCollectionData() {
        return new HashMap<>(miningCollection);
    }
    public void setMiningCollectionData(Map<Material, Integer> data) {
        miningCollection.clear();
        miningCollection.putAll(data);
    }

    // Fishing
    public int getFishingCollectionAmount(Material material) {
        return fishingCollection.getOrDefault(material, 0);
    }
    public void addFishingCollectionAmount(Material material, int amount) {
        fishingCollection.merge(material, amount, Integer::sum);
    }
    public Map<Material, Integer> getFishingCollectionData() {
        return new HashMap<>(fishingCollection);
    }
    public void setFishingCollectionData(Map<Material, Integer> data) {
        fishingCollection.clear();
        fishingCollection.putAll(data);
    }

    // Farming
    public int getFarmingCollectionAmount(Material material) {
        return farmingCollection.getOrDefault(material, 0);
    }
    public void addFarmingCollectionAmount(Material material, int amount) {
        farmingCollection.merge(material, amount, Integer::sum);
    }
    public Map<Material, Integer> getFarmingCollectionData() {
        return new HashMap<>(farmingCollection);
    }
    public void setFarmingCollectionData(Map<Material, Integer> data) {
        farmingCollection.clear();
        farmingCollection.putAll(data);
    }

    // Woodcutting
    public int getWoodcuttingCollectionAmount(Material material) {
        return woodcuttingCollection.getOrDefault(material, 0);
    }
    public void addWoodcuttingCollectionAmount(Material material, int amount) {
        woodcuttingCollection.merge(material, amount, Integer::sum);
    }
    public Map<Material, Integer> getWoodcuttingCollectionData() {
        return new HashMap<>(woodcuttingCollection);
    }
    public void setWoodcuttingCollectionData(Map<Material, Integer> data) {
        woodcuttingCollection.clear();
        woodcuttingCollection.putAll(data);
    }

    // Hunting
    public int getHuntingCollectionAmount(Material material) {
        return huntingCollection.getOrDefault(material, 0);
    }
    public void addHuntingCollectionAmount(Material material, int amount) {
        huntingCollection.merge(material, amount, Integer::sum);
    }
    public Map<Material, Integer> getHuntingCollectionData() {
        return new HashMap<>(huntingCollection);
    }
    public void setHuntingCollectionData(Map<Material, Integer> data) {
        huntingCollection.clear();
        huntingCollection.putAll(data);
    }

    // Общие методы для коллекций
    public Map<Material, Integer> getCollectionData(String type) {
        switch (type.toLowerCase()) {
            case "mining": return getMiningCollectionData();
            case "fishing": return getFishingCollectionData();
            case "farming": return getFarmingCollectionData();
            case "woodcutting": return getWoodcuttingCollectionData();
            case "hunting": return getHuntingCollectionData();
            default: return new HashMap<>();
        }
    }

    public void addToCollection(String type, Material material, int amount) {
        switch (type.toLowerCase()) {
            case "mining": addMiningCollectionAmount(material, amount); break;
            case "fishing": addFishingCollectionAmount(material, amount); break;
            case "farming": addFarmingCollectionAmount(material, amount); break;
            case "woodcutting": addWoodcuttingCollectionAmount(material, amount); break;
            case "hunting": addHuntingCollectionAmount(material, amount); break;
        }
    }

    public int getTotalCollectionAmount(String type) {
        return getCollectionData(type).values().stream().mapToInt(Integer::intValue).sum();
    }

    public int getCollectionLevel(String type) {
        return collectionLevels.getOrDefault(type, 1);
    }
    public void setCollectionLevel(String type, int level) {
        collectionLevels.put(type, level);
    }

    // ========== НАВЫКИ ==========

    public PlayerSkills getSkills() { return skills; }
    public void setSkills(PlayerSkills skills) { this.skills = skills; }

    public int getSkillLevel(String type) {
        return skills.getSkillLevel(type);
    }

    public int getSkillXp(String type) {
        return skills.getSkillXp(type);
    }

    public void addSkillXp(String type, int amount) {
        skills.addExperience(type, amount, 100);
    }
}