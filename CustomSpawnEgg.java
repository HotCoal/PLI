package com.example.integrated.entities;

import com.example.integrated.IntegratedPlugin;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public class CustomSpawnEgg {

    private static final IntegratedPlugin plugin = IntegratedPlugin.getInstance();

    private static final NamespacedKey MOB_TYPE_KEY = new NamespacedKey(plugin, "mob_type");
    private static final NamespacedKey MOB_LEVEL_KEY = new NamespacedKey(plugin, "mob_level");
    private static final NamespacedKey IS_CUSTOM_EGG_KEY = new NamespacedKey(plugin, "is_custom_egg");

    public enum MobType {
        GHOUL("ghoul", "§cВурдалак", Material.ROTTEN_FLESH),
        SKINWALKER("skinwalker", "§5Скинвокер", Material.BONE);

        private final String id;
        private final String displayName;
        private final Material icon;

        MobType(String id, String displayName, Material icon) {
            this.id = id;
            this.displayName = displayName;
            this.icon = icon;
        }

        public String getId() { return id; }
        public String getDisplayName() { return displayName; }
        public Material getIcon() { return icon; }

        public static MobType fromId(String id) {
            for (MobType type : values()) {
                if (type.id.equalsIgnoreCase(id)) {
                    return type;
                }
            }
            return null;
        }
    }

    public static ItemStack createSpawnEgg(MobType mobType, int level, int amount) {
        ItemStack egg = new ItemStack(Material.EGG, amount);
        ItemMeta meta = egg.getItemMeta();

        if (meta != null) {
            meta.setDisplayName("§6§lЯйцо призыва: §r" + mobType.getDisplayName());

            List<String> lore = new ArrayList<>();
            lore.add("§7➥ Тип: " + mobType.getDisplayName());
            lore.add("§7➥ Уровень: §e" + level);
            lore.add("");
            lore.add("§eПКМ §7- призвать моба");

            meta.setLore(lore);

            meta.getPersistentDataContainer().set(IS_CUSTOM_EGG_KEY, PersistentDataType.BOOLEAN, true);
            meta.getPersistentDataContainer().set(MOB_TYPE_KEY, PersistentDataType.STRING, mobType.getId());
            meta.getPersistentDataContainer().set(MOB_LEVEL_KEY, PersistentDataType.INTEGER, level);

            meta.setEnchantmentGlintOverride(true);
            egg.setItemMeta(meta);
        }

        return egg;
    }

    public static ItemStack createSpawnEgg(MobType mobType, int amount) {
        return createSpawnEgg(mobType, 1, amount);
    }

    public static ItemStack createSpawnEgg(MobType mobType) {
        return createSpawnEgg(mobType, 1, 1);
    }

    public static boolean isCustomSpawnEgg(ItemStack item) {
        if (item == null || item.getType() != Material.EGG || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(IS_CUSTOM_EGG_KEY, PersistentDataType.BOOLEAN);
    }

    public static MobType getMobTypeFromEgg(ItemStack item) {
        if (!isCustomSpawnEgg(item)) return null;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;
        String mobId = meta.getPersistentDataContainer().get(MOB_TYPE_KEY, PersistentDataType.STRING);
        return MobType.fromId(mobId);
    }

    public static int getMobLevelFromEgg(ItemStack item) {
        if (!isCustomSpawnEgg(item)) return 1;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return 1;
        Integer level = meta.getPersistentDataContainer().get(MOB_LEVEL_KEY, PersistentDataType.INTEGER);
        return level != null ? level : 1;
    }

    public static boolean spawnMobFromEgg(ItemStack item, Location location) {
        if (!isCustomSpawnEgg(item)) return false;

        MobType mobType = getMobTypeFromEgg(item);
        int level = getMobLevelFromEgg(item);

        if (mobType == null) return false;

        boolean spawned = CustomEntityRegistry.spawnCustomMob(mobType.getId(), location, level);

        if (spawned) {
            item.setAmount(item.getAmount() - 1);
        }

        return spawned;
    }

    public static MobType[] getAvailableMobTypes() {
        return MobType.values();
    }

    public static Inventory createSpawnEggGUI(Player player) {
        Inventory gui = org.bukkit.Bukkit.createInventory(null, 27, "§8Выберите яйцо призыва");

        int slot = 10;
        for (MobType mobType : MobType.values()) {
            if (slot > 16) break;

            ItemStack displayItem = new ItemStack(mobType.getIcon());
            ItemMeta meta = displayItem.getItemMeta();

            if (meta != null) {
                meta.setDisplayName("§6" + mobType.getDisplayName());

                List<String> lore = new ArrayList<>();
                lore.add("§7➥ Нажмите чтобы получить яйцо");

                meta.setLore(lore);
                displayItem.setItemMeta(meta);
            }

            gui.setItem(slot, displayItem);
            slot++;
        }

        ItemStack info = new ItemStack(Material.BOOK);
        ItemMeta infoMeta = info.getItemMeta();
        if (infoMeta != null) {
            infoMeta.setDisplayName("§eИнформация");
            infoMeta.setLore(List.of(
                    "§7Нажмите на моба чтобы",
                    "§7получить яйцо призыва"
            ));
            info.setItemMeta(infoMeta);
        }
        gui.setItem(22, info);

        return gui;
    }

    public static void handleGUIClick(org.bukkit.event.inventory.InventoryClickEvent event) {
        if (!event.getView().getTitle().equals("§8Выберите яйцо призыва")) return;

        event.setCancelled(true);

        if (event.getCurrentItem() == null) return;

        Player player = (Player) event.getWhoClicked();
        ItemStack clicked = event.getCurrentItem();

        for (MobType mobType : MobType.values()) {
            if (clicked.getType() == mobType.getIcon()) {
                ItemStack egg = createSpawnEgg(mobType);
                player.getInventory().addItem(egg);
                player.sendMessage("§a✓ Вы получили яйцо призыва " + mobType.getDisplayName());
                player.closeInventory();
                return;
            }
        }
    }
}