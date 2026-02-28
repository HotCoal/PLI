package com.example.integrated.config;

import com.example.integrated.IntegratedPlugin;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.*;
import java.util.logging.Level;

public class ConfigManager {

    private final IntegratedPlugin plugin;
    private FileConfiguration config;

    private Map<String, MobSpawnSettings> mobSettings;
    private Map<String, CollectionSettings> collectionSettings;
    private Map<String, SkillSettings> skillSettings;
    private IntegrationSettings integrationSettings;
    private MessageSettings messageSettings;

    public ConfigManager(IntegratedPlugin plugin) {
        this.plugin = plugin;
        this.mobSettings = new HashMap<>();
        this.collectionSettings = new HashMap<>();
        this.skillSettings = new HashMap<>();

        loadConfig();
    }

    public void loadConfig() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        this.config = plugin.getConfig();

        loadMobSettings();
        loadCollectionSettings();
        loadSkillSettings();
        loadIntegrationSettings();
        loadMessageSettings();

        plugin.getLogger().info("✓ Конфигурация загружена");
    }

    public void reloadConfig() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();
        loadConfig();
    }

    public FileConfiguration getConfig() {
        return config;
    }

    private void loadMobSettings() {
        mobSettings.clear();

        ConfigurationSection mobsSection = config.getConfigurationSection("mobs.types");
        if (mobsSection == null) return;

        for (String mobId : mobsSection.getKeys(false)) {
            try {
                ConfigurationSection mobSection = mobsSection.getConfigurationSection(mobId);
                if (mobSection == null) continue;

                MobSpawnSettings settings = new MobSpawnSettings();
                settings.setId(mobId);
                settings.setName(mobSection.getString("name", mobId));
                settings.setEnabled(mobSection.getBoolean("enabled", true));
                settings.setHealth(mobSection.getDouble("health", 20.0));
                settings.setDamage(mobSection.getDouble("damage", 4.0));
                settings.setSpeed(mobSection.getDouble("speed", 0.25));
                settings.setSkillXp(mobSection.getInt("skill-xp", 10));

                mobSettings.put(mobId, settings);

            } catch (Exception e) {
                plugin.getLogger().log(Level.WARNING, "Ошибка загрузки настроек моба " + mobId, e);
            }
        }
    }

    private void loadCollectionSettings() {
        collectionSettings.clear();

        ConfigurationSection collectionsSection = config.getConfigurationSection("collections.types");
        if (collectionsSection == null) return;

        for (String collectionId : collectionsSection.getKeys(false)) {
            try {
                ConfigurationSection collectionSection = collectionsSection.getConfigurationSection(collectionId);
                if (collectionSection == null) continue;

                CollectionSettings settings = new CollectionSettings();
                settings.setId(collectionId);
                settings.setName(collectionSection.getString("name", collectionId));
                settings.setEnabled(collectionSection.getBoolean("enabled", true));

                String iconName = collectionSection.getString("icon", "STONE");
                try {
                    settings.setIcon(Material.valueOf(iconName));
                } catch (IllegalArgumentException e) {
                    settings.setIcon(Material.STONE);
                }

                settings.setSlot(collectionSection.getInt("slot", 0));

                collectionSettings.put(collectionId, settings);

            } catch (Exception e) {
                plugin.getLogger().log(Level.WARNING, "Ошибка загрузки настроек коллекции " + collectionId, e);
            }
        }
    }

    private void loadSkillSettings() {
        skillSettings.clear();

        ConfigurationSection skillsSection = config.getConfigurationSection("skills.types");
        if (skillsSection == null) return;

        for (String skillId : skillsSection.getKeys(false)) {
            try {
                ConfigurationSection skillSection = skillsSection.getConfigurationSection(skillId);
                if (skillSection == null) continue;

                SkillSettings settings = new SkillSettings();
                settings.setId(skillId);
                settings.setName(skillSection.getString("name", skillId));
                settings.setColor(skillSection.getString("color", "§7"));
                settings.setEnabled(skillSection.getBoolean("enabled", true));

                String iconName = skillSection.getString("icon", "STONE");
                try {
                    settings.setIcon(Material.valueOf(iconName));
                } catch (IllegalArgumentException e) {
                    settings.setIcon(Material.STONE);
                }

                settings.setSlot(skillSection.getInt("slot", 0));

                skillSettings.put(skillId, settings);

            } catch (Exception e) {
                plugin.getLogger().log(Level.WARNING, "Ошибка загрузки настроек навыка " + skillId, e);
            }
        }
    }

    private void loadIntegrationSettings() {
        integrationSettings = new IntegrationSettings();
    }

    private void loadMessageSettings() {
        messageSettings = new MessageSettings();

        ConfigurationSection messagesSection = config.getConfigurationSection("messages");
        if (messagesSection == null) return;

        messageSettings.setPrefix(messagesSection.getString("prefix", "§8[§6Интегрировано§8] §7"));
        messageSettings.setNoPermission(messagesSection.getString("no-permission", "§c❌ У вас нет прав!"));
        messageSettings.setOnlyPlayers(messagesSection.getString("only-players", "§c❌ Эта команда только для игроков!"));
    }

    // Геттеры
    public MobSpawnSettings getMobSettings(String mobId) {
        return mobSettings.get(mobId);
    }

    public Map<String, MobSpawnSettings> getAllMobSettings() {
        return Collections.unmodifiableMap(mobSettings);
    }

    public CollectionSettings getCollectionSettings(String collectionId) {
        return collectionSettings.get(collectionId);
    }

    public Map<String, CollectionSettings> getAllCollectionSettings() {
        return Collections.unmodifiableMap(collectionSettings);
    }

    public SkillSettings getSkillSettings(String skillId) {
        return skillSettings.get(skillId);
    }

    public Map<String, SkillSettings> getAllSkillSettings() {
        return Collections.unmodifiableMap(skillSettings);
    }

    public IntegrationSettings getIntegrationSettings() {
        return integrationSettings;
    }

    public MessageSettings getMessageSettings() {
        return messageSettings;
    }
}