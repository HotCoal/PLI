package com.example.integrated;

import com.example.integrated.commands.CollectionCommand;
import com.example.integrated.commands.MenuCommand;
import com.example.integrated.commands.SpawnMenuCommand;
import com.example.integrated.commands.TestCommand;
import com.example.integrated.config.ConfigManager;
import com.example.integrated.entities.CustomEntityRegistry;
import com.example.integrated.listeners.*;
import com.example.integrated.managers.*;
import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Главный класс интегрированного плагина
 * Объединяет функционал коллекций, навыков и мобов
 */
public final class IntegratedPlugin extends JavaPlugin {

    private static IntegratedPlugin instance;

    // Менеджеры
    private CollectionManager collectionManager;
    private DatabaseManager databaseManager;
    private MenuManager menuManager;
    private RewardManager rewardManager;
    private SkillManager skillManager;
    private MobSpawnManager mobSpawnManager;
    private ConfigManager configManager;

    // Слушатели
    private CollectionListener collectionListener;
    private CompassListener compassListener;
    private EntityListeners entityListeners;
    private MenuListener menuListener;
    private SkillListener skillListener;
    private SpawnEggListener spawnEggListener;

    @Override
    public void onEnable() {
        long startTime = System.currentTimeMillis();
        instance = this;

        try {
            // ШАГ 1: Конфигурация
            getLogger().info("Загрузка конфигурации...");
            saveDefaultConfig();
            this.configManager = new ConfigManager(this);
            getLogger().info("✓ Конфигурация загружена");

            // ШАГ 2: Менеджеры
            getLogger().info("Инициализация менеджеров...");
            this.databaseManager = new DatabaseManager(this);
            this.collectionManager = new CollectionManager(this);
            this.skillManager = new SkillManager(this);
            this.rewardManager = new RewardManager(this);
            this.menuManager = new MenuManager(this);

            if (configManager.getConfig().getBoolean("mobs.enabled", true)) {
                this.mobSpawnManager = new MobSpawnManager(this);
            }
            getLogger().info("✓ Менеджеры инициализированы");

            // ШАГ 3: Сущности
            if (mobSpawnManager != null) {
                getLogger().info("Регистрация кастомных сущностей...");
                CustomEntityRegistry.registerEntities();
                getLogger().info("✓ Кастомные сущности зарегистрированы");
            }

            // ШАГ 4: Слушатели
            getLogger().info("Регистрация слушателей...");
            registerListeners();
            getLogger().info("✓ Слушатели зарегистрированы");

            // ШАГ 5: Команды
            getLogger().info("Регистрация команд...");
            registerCommands();
            getLogger().info("✓ Команды зарегистрированы");

            // ШАГ 6: Данные
            getLogger().info("Загрузка данных...");
            databaseManager.loadAllOnlinePlayers();
            getLogger().info("✓ Данные загружены");

            long loadTime = System.currentTimeMillis() - startTime;

            // ИСПРАВЛЕНО: используем конкатенацию вместо форматирования
            getLogger().info("==========================================");
            getLogger().info("Плагин успешно запущен! (" + loadTime + " ms)");
            getLogger().info("Версия: " + getDescription().getVersion());
            getLogger().info("==========================================");

        } catch (Exception e) {
            getLogger().severe("Критическая ошибка при запуске: " + e.getMessage());
            e.printStackTrace();
            Bukkit.getPluginManager().disablePlugin(this);
        }
    }

    @Override
    public void onDisable() {
        getLogger().info("Выключение плагина...");

        try {
            if (databaseManager != null) {
                databaseManager.saveAllData();
                databaseManager.shutdown();
            }
            if (skillManager != null) {
                skillManager.shutdown();
            }
            if (mobSpawnManager != null) {
                mobSpawnManager.shutdown();
            }
            getLogger().info("✓ Плагин успешно выключен");
        } catch (Exception e) {
            getLogger().severe("Ошибка при выключении: " + e.getMessage());
        }
    }

    private void registerListeners() {
        PluginManager pm = getServer().getPluginManager();

        collectionListener = new CollectionListener(this);
        compassListener = new CompassListener(this);
        entityListeners = new EntityListeners(this);
        menuListener = new MenuListener(this);
        skillListener = new SkillListener(this);
        spawnEggListener = new SpawnEggListener(this);

        pm.registerEvents(collectionListener, this);
        pm.registerEvents(compassListener, this);
        pm.registerEvents(entityListeners, this);
        pm.registerEvents(menuListener, this);
        pm.registerEvents(skillListener, this);
        pm.registerEvents(spawnEggListener, this);
    }

    private void registerCommands() {
        // Команда коллекций
        CollectionCommand collectionCommand = new CollectionCommand(this);
        if (getCommand("collection") != null) {
            getCommand("collection").setExecutor(collectionCommand);
            getCommand("collection").setTabCompleter(collectionCommand);
        } else {
            getLogger().warning("Команда 'collection' не найдена в plugin.yml!");
        }

        // Команда меню - ЭТО ВАЖНО!
        MenuCommand menuCommand = new MenuCommand(this);
        if (getCommand("menu") != null) {
            getCommand("menu").setExecutor(menuCommand);
            getCommand("menu").setTabCompleter(menuCommand);
        } else {
            getLogger().warning("Команда 'menu' не найдена в plugin.yml!");
        }

        // Команда спавна мобов
        if (mobSpawnManager != null) {
            SpawnMenuCommand spawnCommand = new SpawnMenuCommand(this);
            if (getCommand("spawnmob") != null) {
                getCommand("spawnmob").setExecutor(spawnCommand);
                getCommand("spawnmob").setTabCompleter(spawnCommand);
            }
        }

        // Тестовая команда
        TestCommand testCommand = new TestCommand(this);
        if (getCommand("test") != null) {
            getCommand("test").setExecutor(testCommand);
        }
    }

    public void reload() {
        getLogger().info("Перезагрузка плагина...");
        reloadConfig();
        if (configManager != null) {
            configManager.reloadConfig();
        }
        if (skillManager != null) {
            skillManager.reload();
        }
        if (mobSpawnManager != null) {
            mobSpawnManager.reload();
        }
        getLogger().info("✓ Плагин перезагружен");
    }

    // Геттеры
    public static IntegratedPlugin getInstance() { return instance; }
    public CollectionManager getCollectionManager() { return collectionManager; }
    public DatabaseManager getDatabaseManager() { return databaseManager; }
    public MenuManager getMenuManager() { return menuManager; }
    public RewardManager getRewardManager() { return rewardManager; }
    public SkillManager getSkillManager() { return skillManager; }
    public MobSpawnManager getMobSpawnManager() { return mobSpawnManager; }
    public ConfigManager getConfigManager() { return configManager; }
}