package com.example.integrated.config;

import java.util.HashMap;
import java.util.Map;

public class IntegrationSettings {

    private boolean collectionBonusEnabled = true;
    private Map<String, SkillBonus> skillBonuses = new HashMap<>();
    private boolean unlockMobsEnabled = true;
    private Map<String, MobUnlock> mobUnlocks = new HashMap<>();

    public static class SkillBonus {
        private final double perLevel;
        private final double maxMultiplier;

        public SkillBonus(double perLevel, double maxMultiplier) {
            this.perLevel = perLevel;
            this.maxMultiplier = maxMultiplier;
        }

        public double getPerLevel() { return perLevel; }
        public double getMaxMultiplier() { return maxMultiplier; }
    }

    public static class MobUnlock {
        private final String collection;
        private final int requiredLevel;

        public MobUnlock(String collection, int requiredLevel) {
            this.collection = collection;
            this.requiredLevel = requiredLevel;
        }

        public String getCollection() { return collection; }
        public int getRequiredLevel() { return requiredLevel; }
    }

    public boolean isCollectionBonusEnabled() { return collectionBonusEnabled; }
    public void setCollectionBonusEnabled(boolean enabled) { this.collectionBonusEnabled = enabled; }

    public Map<String, SkillBonus> getSkillBonuses() { return skillBonuses; }
    public void setSkillBonuses(Map<String, SkillBonus> bonuses) {
        this.skillBonuses = bonuses != null ? bonuses : new HashMap<>();
    }

    public boolean isUnlockMobsEnabled() { return unlockMobsEnabled; }
    public void setUnlockMobsEnabled(boolean enabled) { this.unlockMobsEnabled = enabled; }

    public Map<String, MobUnlock> getMobUnlocks() { return mobUnlocks; }
    public void setMobUnlocks(Map<String, MobUnlock> unlocks) {
        this.mobUnlocks = unlocks != null ? unlocks : new HashMap<>();
    }

    public int getMobUnlockLevel(String mobId) {
        MobUnlock unlock = mobUnlocks.get(mobId);
        return unlock != null ? unlock.getRequiredLevel() : 0;
    }

    public boolean isMobUnlocked(String mobId, int collectionLevel) {
        MobUnlock unlock = mobUnlocks.get(mobId);
        return unlock == null || collectionLevel >= unlock.getRequiredLevel();
    }
}