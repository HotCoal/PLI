package com.example.integrated.data;

import java.util.HashMap;
import java.util.Map;

public class PlayerSkills {
    private int combatLevel;
    private int combatXP;
    private int miningLevel;
    private int miningXP;
    private int woodcuttingLevel;
    private int woodcuttingXP;
    private int farmingLevel;
    private int farmingXP;
    private int fishingLevel;
    private int fishingXP;
    private int enchantingLevel;
    private int enchantingXP;

    public PlayerSkills() {
        this.combatLevel = 1;
        this.combatXP = 0;
        this.miningLevel = 1;
        this.miningXP = 0;
        this.woodcuttingLevel = 1;
        this.woodcuttingXP = 0;
        this.farmingLevel = 1;
        this.farmingXP = 0;
        this.fishingLevel = 1;
        this.fishingXP = 0;
        this.enchantingLevel = 1;
        this.enchantingXP = 0;
    }

    // Геттеры и сеттеры
    public int getCombatLevel() { return combatLevel; }
    public void setCombatLevel(int level) { this.combatLevel = Math.max(1, Math.min(level, 100)); }
    public int getCombatXP() { return combatXP; }
    public void setCombatXP(int xp) { this.combatXP = Math.max(0, xp); }

    public int getMiningLevel() { return miningLevel; }
    public void setMiningLevel(int level) { this.miningLevel = Math.max(1, Math.min(level, 100)); }
    public int getMiningXP() { return miningXP; }
    public void setMiningXP(int xp) { this.miningXP = Math.max(0, xp); }

    public int getWoodcuttingLevel() { return woodcuttingLevel; }
    public void setWoodcuttingLevel(int level) { this.woodcuttingLevel = Math.max(1, Math.min(level, 100)); }
    public int getWoodcuttingXP() { return woodcuttingXP; }
    public void setWoodcuttingXP(int xp) { this.woodcuttingXP = Math.max(0, xp); }

    public int getFarmingLevel() { return farmingLevel; }
    public void setFarmingLevel(int level) { this.farmingLevel = Math.max(1, Math.min(level, 100)); }
    public int getFarmingXP() { return farmingXP; }
    public void setFarmingXP(int xp) { this.farmingXP = Math.max(0, xp); }

    public int getFishingLevel() { return fishingLevel; }
    public void setFishingLevel(int level) { this.fishingLevel = Math.max(1, Math.min(level, 100)); }
    public int getFishingXP() { return fishingXP; }
    public void setFishingXP(int xp) { this.fishingXP = Math.max(0, xp); }

    public int getEnchantingLevel() { return enchantingLevel; }
    public void setEnchantingLevel(int level) { this.enchantingLevel = Math.max(1, Math.min(level, 100)); }
    public int getEnchantingXP() { return enchantingXP; }
    public void setEnchantingXP(int xp) { this.enchantingXP = Math.max(0, xp); }

    public int getSkillLevel(String type) {
        switch (type.toLowerCase()) {
            case "combat": return combatLevel;
            case "mining": return miningLevel;
            case "woodcutting": return woodcuttingLevel;
            case "farming": return farmingLevel;
            case "fishing": return fishingLevel;
            case "enchanting": return enchantingLevel;
            default: return 1;
        }
    }

    public int getSkillXp(String type) {
        switch (type.toLowerCase()) {
            case "combat": return combatXP;
            case "mining": return miningXP;
            case "woodcutting": return woodcuttingXP;
            case "farming": return farmingXP;
            case "fishing": return fishingXP;
            case "enchanting": return enchantingXP;
            default: return 0;
        }
    }

    public boolean addExperience(String type, int amount, int xpPerLevel) {
        switch (type.toLowerCase()) {
            case "combat": return addCombatExperience(amount, xpPerLevel);
            case "mining": return addMiningExperience(amount, xpPerLevel);
            case "woodcutting": return addWoodcuttingExperience(amount, xpPerLevel);
            case "farming": return addFarmingExperience(amount, xpPerLevel);
            case "fishing": return addFishingExperience(amount, xpPerLevel);
            case "enchanting": return addEnchantingExperience(amount, xpPerLevel);
            default: return false;
        }
    }

    private boolean addCombatExperience(int amount, int xpPerLevel) {
        this.combatXP += amount;
        int newLevel = calculateLevel(this.combatXP, xpPerLevel);
        if (newLevel > this.combatLevel) {
            this.combatLevel = newLevel;
            return true;
        }
        return false;
    }

    private boolean addMiningExperience(int amount, int xpPerLevel) {
        this.miningXP += amount;
        int newLevel = calculateLevel(this.miningXP, xpPerLevel);
        if (newLevel > this.miningLevel) {
            this.miningLevel = newLevel;
            return true;
        }
        return false;
    }

    private boolean addWoodcuttingExperience(int amount, int xpPerLevel) {
        this.woodcuttingXP += amount;
        int newLevel = calculateLevel(this.woodcuttingXP, xpPerLevel);
        if (newLevel > this.woodcuttingLevel) {
            this.woodcuttingLevel = newLevel;
            return true;
        }
        return false;
    }

    private boolean addFarmingExperience(int amount, int xpPerLevel) {
        this.farmingXP += amount;
        int newLevel = calculateLevel(this.farmingXP, xpPerLevel);
        if (newLevel > this.farmingLevel) {
            this.farmingLevel = newLevel;
            return true;
        }
        return false;
    }

    private boolean addFishingExperience(int amount, int xpPerLevel) {
        this.fishingXP += amount;
        int newLevel = calculateLevel(this.fishingXP, xpPerLevel);
        if (newLevel > this.fishingLevel) {
            this.fishingLevel = newLevel;
            return true;
        }
        return false;
    }

    private boolean addEnchantingExperience(int amount, int xpPerLevel) {
        this.enchantingXP += amount;
        int newLevel = calculateLevel(this.enchantingXP, xpPerLevel);
        if (newLevel > this.enchantingLevel) {
            this.enchantingLevel = newLevel;
            return true;
        }
        return false;
    }

    private int calculateLevel(int xp, int xpPerLevel) {
        return Math.min(xp / xpPerLevel + 1, 100);
    }

    public int getTotalLevel() {
        return combatLevel + miningLevel + woodcuttingLevel + farmingLevel + fishingLevel + enchantingLevel;
    }

    public int getTotalXP() {
        return combatXP + miningXP + woodcuttingXP + farmingXP + fishingXP + enchantingXP;
    }

    public Map<String, Object> serialize() {
        Map<String, Object> data = new HashMap<>();
        data.put("combat.level", combatLevel);
        data.put("combat.xp", combatXP);
        data.put("mining.level", miningLevel);
        data.put("mining.xp", miningXP);
        data.put("woodcutting.level", woodcuttingLevel);
        data.put("woodcutting.xp", woodcuttingXP);
        data.put("farming.level", farmingLevel);
        data.put("farming.xp", farmingXP);
        data.put("fishing.level", fishingLevel);
        data.put("fishing.xp", fishingXP);
        data.put("enchanting.level", enchantingLevel);
        data.put("enchanting.xp", enchantingXP);
        return data;
    }

    public static PlayerSkills deserialize(Map<String, Object> data) {
        PlayerSkills skills = new PlayerSkills();
        if (data == null) return skills;

        skills.combatLevel = (int) data.getOrDefault("combat.level", 1);
        skills.combatXP = (int) data.getOrDefault("combat.xp", 0);
        skills.miningLevel = (int) data.getOrDefault("mining.level", 1);
        skills.miningXP = (int) data.getOrDefault("mining.xp", 0);
        skills.woodcuttingLevel = (int) data.getOrDefault("woodcutting.level", 1);
        skills.woodcuttingXP = (int) data.getOrDefault("woodcutting.xp", 0);
        skills.farmingLevel = (int) data.getOrDefault("farming.level", 1);
        skills.farmingXP = (int) data.getOrDefault("farming.xp", 0);
        skills.fishingLevel = (int) data.getOrDefault("fishing.level", 1);
        skills.fishingXP = (int) data.getOrDefault("fishing.xp", 0);
        skills.enchantingLevel = (int) data.getOrDefault("enchanting.level", 1);
        skills.enchantingXP = (int) data.getOrDefault("enchanting.xp", 0);

        return skills;
    }
}